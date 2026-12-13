package com.sergio.prototipohabitos.ui.habitos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergio.prototipohabitos.data.Habito
import com.sergio.prototipohabitos.data.HabitosRepository
import com.sergio.prototipohabitos.domain.HabitoValidator
import com.sergio.prototipohabitos.util.Registro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val ESPERA_CARGA_MS = 10_000L
private const val ESPERA_ESCRITURA_MS = 5_000L
private const val SIN_CONEXION = "No se pudo conectar. Revisa tu internet."
private const val PENDIENTE = "Sin conexión: el cambio se enviará al volver la red si la app sigue abierta."

class HabitosViewModel(
    private val repositorio: HabitosRepository = HabitosRepository(),
) : ViewModel() {

    private val _estado = MutableStateFlow(HabitosUiState())
    val estado: StateFlow<HabitosUiState> = _estado.asStateFlow()

    private var uid: String? = null
    private var observacion: Job? = null

    init {
        conectar()
    }

    private fun conectar() {
        observacion?.cancel()
        _estado.update { it.copy(cargando = !it.datosCargados, error = null) }
        observacion = viewModelScope.launch {
            // Si no llega respuesta, se avisa; la escucha sigue activa por si vuelve la red.
            val limite = launch {
                delay(ESPERA_CARGA_MS)
                _estado.update {
                    if (it.cargando) it.copy(cargando = false, error = SIN_CONEXION) else it
                }
            }
            try {
                val usuario = repositorio.iniciarSesion().also { uid = it }
                repositorio.observarHabitos(usuario).collect { habitos ->
                    limite.cancel()
                    _estado.update {
                        it.copy(
                            cargando = false,
                            datosCargados = true,
                            habitos = habitos,
                            error = it.error.takeUnless { mensaje -> mensaje == SIN_CONEXION },
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                limite.cancel()
                Registro.error("cargar", e)
                _estado.update { it.copy(cargando = false, error = SIN_CONEXION) }
            }
        }
    }

    fun onNuevo() = abrirFormulario(Habito())

    fun onEditar(habito: Habito) = abrirFormulario(habito)

    private fun abrirFormulario(habito: Habito) {
        _estado.update {
            it.copy(habitoEnEdicion = habito, errorNombre = null, errorGuardado = null)
        }
    }

    fun onCambiarFormulario(habito: Habito) = abrirFormulario(habito)

    fun onCerrarFormulario() {
        _estado.update { it.copy(habitoEnEdicion = null) }
    }

    fun onGuardar() {
        val actual = _estado.value
        if (actual.guardando) return
        val habito = actual.habitoEnEdicion?.let { it.copy(nombre = it.nombre.trim()) } ?: return

        val invalido = HabitoValidator.validar(habito.nombre, habito.tipo, habito.categoria)
        if (invalido != null) {
            _estado.update { it.copy(errorNombre = invalido) }
            return
        }
        val usuario = uid
        if (usuario == null) {
            _estado.update { it.copy(errorGuardado = SIN_CONEXION) }
            return
        }

        _estado.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            try {
                escribir {
                    if (habito.id.isEmpty()) {
                        repositorio.agregar(habito.copy(uid = usuario))
                    } else {
                        repositorio.actualizar(habito)
                    }
                }
                _estado.update { it.copy(habitoEnEdicion = null, guardando = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Registro.error("guardar", e)
                _estado.update {
                    it.copy(guardando = false, errorGuardado = "No se pudo guardar. Inténtalo de nuevo.")
                }
            }
        }
    }

    fun onBorrar(habito: Habito) {
        _estado.update { it.copy(habitoPorBorrar = habito) }
    }

    fun onCancelarBorrado() {
        _estado.update { it.copy(habitoPorBorrar = null) }
    }

    fun onConfirmarBorrado() {
        val habito = _estado.value.habitoPorBorrar ?: return
        onCancelarBorrado()
        ejecutar("No se pudo borrar el hábito.") { repositorio.borrar(habito.id) }
    }

    fun onAlternarCompletado(habito: Habito) {
        ejecutar("No se pudo actualizar el hábito.") { repositorio.alternarCompletado(habito) }
    }

    fun onDescartarError() {
        _estado.update { it.copy(error = null) }
    }

    fun onReintentar() = conectar()

    private fun ejecutar(mensajeError: String, operacion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                escribir(operacion)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Registro.error("escribir", e)
                _estado.update { it.copy(error = mensajeError) }
            }
        }
    }

    /**
     * Firestore no confirma una escritura hasta que responde el servidor. Sin red, el cambio
     * ya se ve en la lista y queda en cola, así que no se bloquea la interfaz.
     */
    private suspend fun escribir(operacion: suspend () -> Unit) {
        val confirmado = withTimeoutOrNull(ESPERA_ESCRITURA_MS) {
            operacion()
            true
        }
        if (confirmado == null) _estado.update { it.copy(error = PENDIENTE) }
    }
}

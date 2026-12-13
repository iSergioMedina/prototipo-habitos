package com.sergio.prototipohabitos.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Caché solo en memoria: los hábitos no se guardan en el almacenamiento del teléfono.
private val baseDeDatos: FirebaseFirestore by lazy {
    FirebaseFirestore.getInstance().apply {
        firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
            .build()
    }
}

class HabitosRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = baseDeDatos,
) {
    private val coleccion get() = db.collection("habitos")

    /** Reutiliza la sesión existente o crea una anónima. Devuelve el uid. */
    suspend fun iniciarSesion(): String {
        val usuario = auth.currentUser ?: auth.signInAnonymously().await().user
        return checkNotNull(usuario) { "Sin usuario" }.uid
    }

    /** Hábitos del usuario en tiempo real, del más reciente al más antiguo. */
    fun observarHabitos(uid: String): Flow<List<Habito>> = callbackFlow {
        var haEmitido = false
        val registro = coleccion.whereEqualTo("uid", uid)
            .addSnapshotListener(MetadataChanges.INCLUDE) { consulta, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (consulta == null) return@addSnapshotListener
                // Una caché vacía antes de hablar con el servidor no significa "sin hábitos".
                if (!haEmitido && consulta.isEmpty && consulta.metadata.isFromCache) {
                    return@addSnapshotListener
                }
                haEmitido = true
                val habitos = consulta.documents.mapNotNull { documento ->
                    documento.toObject(
                        Habito::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                // Orden en memoria para no requerir un índice compuesto.
                trySend(habitos.sortedByDescending { it.creadoEn })
            }
        awaitClose { registro.remove() }
    }

    suspend fun agregar(habito: Habito) {
        coleccion.add(habito).await()
    }

    /** Actualiza solo lo que edita el formulario; no toca progreso ni fecha de creación. */
    suspend fun actualizar(habito: Habito) {
        coleccion.document(habito.id).update(
            mapOf(
                "nombre" to habito.nombre,
                "tipo" to habito.tipo,
                "icono" to habito.icono,
                "categoria" to habito.categoria,
                "actualizadoEn" to FieldValue.serverTimestamp(),
            ),
        ).await()
    }

    suspend fun borrar(id: String) {
        coleccion.document(id).delete().await()
    }

    suspend fun alternarCompletado(habito: Habito) {
        val completado = !habito.completadoHoy
        val racha = if (completado) habito.racha + 1 else (habito.racha - 1).coerceAtLeast(0)
        coleccion.document(habito.id).update(
            mapOf(
                "completadoHoy" to completado,
                "racha" to racha,
                "actualizadoEn" to FieldValue.serverTimestamp(),
            ),
        ).await()
    }
}

# Prototipo Hábitos

Prototipo funcional de una app Android para el seguimiento de hábitos. Proyecto integrador (etapa 3)
de la materia **Soluciones de Programación Móvil**, UVM.

## Funcionalidades

| Sección | Estado |
|---|---|
| **Hábitos** | Funcional: CRUD completo en Cloud Firestore, en tiempo real |
| Hoy | Maqueta con datos estáticos |
| Nutrición | Maqueta con datos estáticos |
| Entrenamiento | Maqueta con datos estáticos |
| Perfil | Maqueta con datos estáticos |

En Hábitos se puede **crear, consultar, editar y borrar** (con confirmación), marcar un hábito como
completado, ver la racha y el avance del día.

## Tecnologías

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · MVVM ·
Firebase Authentication (anónima) · Cloud Firestore

## Estructura

```
app/src/main/java/com/sergio/prototipohabitos
├── MainActivity.kt
├── data/            Habito, HabitosRepository (Firestore y Auth)
├── domain/          HabitoValidator (validación pura)
├── util/            Registro (logs solo en debug)
└── ui/
    ├── theme/       PrototipoTheme (tema oscuro)
    ├── navigation/  PrototipoApp (barra inferior y NavHost)
    ├── components/  Tarjetas, chips, anillo de progreso, fechas
    ├── habitos/     Pantalla, formulario, ViewModel y estado
    └── hoy/ nutricion/ entrenamiento/ perfil/   Maquetas
firestore.rules              Respaldo de las reglas publicadas
scripts/prueba_reglas.py     Prueba dinámica de las reglas
```

## Modelo de datos (colección `habitos`)

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | ID del documento | Generado por Firestore |
| `uid` | string | Dueño del hábito (Firebase Auth) |
| `nombre` | string | 1 a 40 caracteres |
| `tipo` | string | `Construir` o `Eliminar` |
| `icono` | string | Emoji |
| `categoria` | string | `Salud`, `Fitness`, `Mente`, `Trabajo` o `Social` |
| `completadoHoy` | bool | Marcado como completado |
| `racha` | número | Nunca negativa |
| `creadoEn`, `actualizadoEn` | timestamp | Hora del servidor |

## Reglas de seguridad de Firestore

El archivo [`firestore.rules`](firestore.rules) exige sesión iniciada, permite leer, modificar y
borrar solo los hábitos propios, y valida en el servidor nombre, tipo, categoría, progreso y racha.

## Medidas de seguridad

- R8 y reducción de recursos en release.
- Release no depurable.
- `allowBackup="false"` y exclusión de respaldo y transferencia entre dispositivos.
- Tráfico en texto plano prohibido (`network_security_config.xml`).
- Solo la activity de inicio está exportada.
- Firestore con caché en memoria: los hábitos no se guardan en el almacenamiento del teléfono.
  Firebase Auth sí guarda el token de la sesión anónima en el área privada de la app.
- Sin contraseñas ni llaves de firma en el código ni en el repositorio.
- Logs propios solo en debug.
- Validación en cliente (`HabitoValidator`) y en servidor (reglas).

## Cómo compilar

1. Requisitos: Android Studio con su JDK incluido y Android SDK 37.
2. Crea tu proyecto en Firebase, registra la app `com.sergio.prototipohabitos`, activa
   **Authentication → Anónimo** y **Firestore**, y publica `firestore.rules`.
3. Descarga tu `google-services.json` y colócalo en `app/` (no se incluye en el repositorio).
4. Compila y prueba:

```bash
./gradlew assembleDebug testDebugUnitTest lintRelease
```

5. Para firmar el release, crea un keystore con `keytool` y un archivo `keystore.properties` en la
   raíz (ignorado por git):

```properties
storeFile=/ruta/a/tu-keystore.jks
storePassword=...
keyAlias=...
keyPassword=...
```

```bash
./gradlew assembleRelease
```

Sin `keystore.properties`, el APK release se genera sin firma y no se puede instalar.

## Cómo instalar el APK

Con un teléfono (depuración USB activada) o un emulador conectado:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

También se puede copiar el APK al teléfono, abrirlo y permitir la instalación desde esa fuente.
Requiere Android 7.0 o superior.

## Pruebas

```bash
./gradlew testDebugUnitTest          # pruebas unitarias del validador
./gradlew lintRelease                # análisis estático
python3 scripts/prueba_reglas.py     # prueba dinámica de las reglas publicadas
```

## Limitaciones del prototipo

- `completadoHoy` y la racha no se reinician solos al cambiar de día.
- La sesión es anónima: al desinstalar la app se pierde el acceso a los hábitos creados.
- Sin conexión, los cambios pendientes solo se envían si la app sigue abierta.

## Capturas

### Hábitos (funcional)

| Sin hábitos | Formulario nuevo | Vista previa en vivo |
|---|---|---|
| <img src="docs/capturas/habitos-vacio.png" width="220" alt="Sin hábitos"> | <img src="docs/capturas/formulario-nuevo.png" width="220" alt="Formulario nuevo"> | <img src="docs/capturas/formulario-sugerencia.png" width="220" alt="Vista previa en vivo"> |

| Lista | Editar o borrar | Edición |
|---|---|---|
| <img src="docs/capturas/habitos-lista.png" width="220" alt="Lista"> | <img src="docs/capturas/menu-editar-borrar.png" width="220" alt="Editar o borrar"> | <img src="docs/capturas/formulario-editar.png" width="220" alt="Edición"> |

| Confirmación de borrado | Lista después de editar | Victoria del día |
|---|---|---|
| <img src="docs/capturas/borrar-confirmacion.png" width="220" alt="Confirmación de borrado"> | <img src="docs/capturas/habitos-editado.png" width="220" alt="Lista después de editar"> | <img src="docs/capturas/victoria-del-dia.png" width="220" alt="Victoria del día"> |

### Maquetas

| Hoy | Nutrición |
|---|---|
| <img src="docs/capturas/hoy.png" width="220" alt="Hoy"> | <img src="docs/capturas/nutricion.png" width="220" alt="Nutrición"> |

| Entrenamiento | Perfil |
|---|---|
| <img src="docs/capturas/entrenamiento.png" width="220" alt="Entrenamiento"> | <img src="docs/capturas/perfil.png" width="220" alt="Perfil"> |

### Implementación

**Estructura de paquetes**

<img src="docs/capturas/estructura-paquetes.png" width="360" alt="Estructura de paquetes">

**Repositorio: sesión anónima y consulta**

<img src="docs/capturas/repositorio-1.png" width="700" alt="Repositorio: sesión anónima y consulta">

**Repositorio: escucha en tiempo real**

<img src="docs/capturas/repositorio-2.png" width="700" alt="Repositorio: escucha en tiempo real">

**Repositorio: actualizar, borrar y completar**

<img src="docs/capturas/repositorio-3.png" width="700" alt="Repositorio: actualizar, borrar y completar">

### Firebase

**Documentos en Cloud Firestore**

<img src="docs/capturas/firebase-firestore.png" width="700" alt="Documentos en Cloud Firestore">

**Usuarios anónimos en Authentication**

<img src="docs/capturas/firebase-auth.png" width="700" alt="Usuarios anónimos en Authentication">

**Documento actualizado desde la app**

<img src="docs/capturas/firebase-firestore-actualizado.png" width="700" alt="Documento actualizado desde la app">

**Reglas de seguridad publicadas**

<img src="docs/capturas/firebase-reglas.png" width="700" alt="Reglas de seguridad publicadas">

## Autor

Sergio Romo Medina

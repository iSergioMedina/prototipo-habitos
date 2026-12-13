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

| Hábitos (lista) | Formulario | Confirmación de borrado |
|---|---|---|
| _pendiente: docs/capturas/lista.png_ | _pendiente: docs/capturas/formulario.png_ | _pendiente: docs/capturas/borrar.png_ |

| Hoy | Nutrición | Entrenamiento | Perfil |
|---|---|---|---|
| _pendiente_ | _pendiente_ | _pendiente_ | _pendiente_ |

## Autor

Sergio Romo Medina

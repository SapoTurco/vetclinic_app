# VetClinic

Aplicación Android para que los clientes de una clínica veterinaria puedan gestionar sus mascotas, citas, historial médico, facturas y calificaciones.

El proyecto usa Kotlin, Jetpack Compose, MVVM, Hilt, Retrofit, Coroutines y Flow. La información se consume desde la API REST configurada en `BuildConfig.API_BASE_URL`.

## Organización del proyecto

El código está separado por capas dentro de `co.edu.iub.vetclinic`:

| Carpeta | Responsabilidad |
|---|---|
| `data` | Llamadas a la API, DTO, mapeadores, sesión local y repositorios concretos. |
| `domain` | Modelos, contratos de repositorio y casos de uso. No conoce Android ni Retrofit. |
| `di` | Módulos de Hilt que unen interfaces con implementaciones. |
| `navigation` | Rutas y navegación entre pantallas. |
| `ui` | Pantallas Compose, estados de UI, ViewModels, componentes y tema. |
| `util` | Formato de fechas, valores y transformaciones visuales. |

La regla principal es que la pantalla no llama directamente a la API. El flujo siempre es:

```text
Pantalla Compose -> ViewModel -> Caso de uso -> Repositorio -> API
```

El ViewModel expone un `UiState` de solo lectura. La pantalla solo dibuja ese estado y envía eventos al ViewModel. Android y Retrofit quedan limitados a `data` y a la capa de presentación.

## Módulos

### Autenticación

Permite iniciar sesión y registrarse. El token se guarda en DataStore mediante `SessionManager`. `AppViewModel` observa la sesión y la navegación redirige al login o al inicio según corresponda.

Desde el login se puede solicitar la recuperación de contraseña. La app envía el correo con `SolicitarRecuperacionUseCase` y permite pegar el código o el enlace recibido para crear una nueva contraseña con `RestablecerPasswordUseCase`. Con la sesión activa, el perfil permite cambiar la contraseña con `CambiarPasswordUseCase`.

#### Deep links de recuperación

El correo conserva el enlace web (`https://vetclinicbaq.vercel.app/reset-password?token=...`) y agrega un botón con el esquema `vetclinic://reset-password?token=...`.

- La app declara un App Link verificado para el host `vetclinicbaq.vercel.app` y el prefijo `/reset-password`. Si la app está instalada, el enlace web abre la app; si no, la web sigue funcionando normalmente.
- La verificación usa `public/.well-known/assetlinks.json` del frontend, que contiene el paquete `co.edu.iub.vetclinic` y la huella SHA-256 del certificado de firma.
- Si cambia el certificado de firma (por ejemplo, una build release con otro keystore), actualiza la huella en `assetlinks.json`.
- `MainActivity` extrae el token con `tokenRecuperacionDesde` y la navegación abre `RestablecerPasswordScreen` con el código precargado.

### Inicio

Muestra el resumen del cliente: próxima cita, cantidad de mascotas, citas activas y saldo pendiente.

### Mascotas

Lista las mascotas del cliente, permite crear y editar. Cada tarjeta abre el historial médico de esa mascota; el botón de lápiz abre el formulario de edición. El backend limita cada cliente a 5 mascotas activas y la app valida ese límite antes de guardar.

### Citas

Lista las citas, permite filtrarlas por estado, agendar una nueva, ver el detalle y cancelar las citas pendientes o confirmadas.

Al agendar se elige primero el tipo de servicio y luego uno de los servicios activos de ese tipo. Después se seleccionan fecha y hora y se escribe el motivo; el formulario valida cada campo y muestra el error debajo del control correspondiente. Solo se listan mascotas y servicios activos.

### Horarios y disponibilidad

La jornada se calcula en `HorarioClinica` usando la zona `America/Bogota`, igual que el backend y el frontend:

- Lunes a sábado: 7:00 a 18:00.
- Domingos y festivos colombianos: 7:00 a 13:00.

Los festivos incluyen los fijos, los trasladados al lunes y los de Semana Santa. La pantalla de agendamiento muestra el horario del día seleccionado y ofrece horarios separados por la duración del servicio: 30 minutos para consulta, 60 para estética y 120 para otro servicio. Cada horario debe terminar dentro de la jornada, y una cita ocupa su duración completa; no se ofrecen horarios de citas canceladas o ya atendidas.

### Historial médico

Es un módulo de solo lectura.

- Se entra desde una mascota o desde el detalle de una cita atendida con la opción **Ver todo**.
- `HistorialScreen` muestra las atenciones de la mascota, ordenadas de la más reciente a la más antigua.
- Al tocar una atención se abre `HistorialDetalleScreen`, que muestra el tipo de atención, la fecha, la mascota, la cita asociada y la descripción completa.
- Los datos se obtienen con `GetHistorialUseCase`, que consulta `HistorialRepository`.

### Calificaciones

- Desde una cita atendida se abre `CalificarCitaScreen`. Allí se elige una puntuación de 1 a 5 estrellas y se puede escribir un comentario opcional.
- Si la cita ya tiene una calificación, la pantalla muestra la calificación existente en lugar del formulario.
- Desde el perfil se entra a **Mis calificaciones**, donde `CalificacionesScreen` muestra el promedio, el total y la lista de opiniones enviadas.
- Los datos se obtienen con `GetCalificacionesUseCase` y se guardan con `RegistrarCalificacionUseCase`.

### Facturas y pagos

Lista las facturas, muestra el detalle y permite pagar con Wompi en una pantalla con WebView. Al terminar, verifica el estado del pago.

### Perfil

Muestra los datos del cliente y de la cuenta. El lápiz junto a **Datos personales** permite actualizar el celular y el correo de contacto mediante `ActualizarContactoUseCase`; el correo de acceso a la cuenta no se modifica. Desde aquí también se accede a las calificaciones, al cambio de contraseña y al cierre de sesión.

## Navegación

Las rutas están centralizadas en `Routes.kt`. La barra inferior solo aparece en las pantallas principales:

```text
Inicio - Citas - Mascotas - Pagos - Perfil
```

Las pantallas de detalle, formularios, historial y calificaciones se abren como destinos adicionales. Al cerrar sesión se limpia la pila y se vuelve al login.

## Splash

`SplashScreen` anima la entrada del logo y del texto durante 1.2 segundos. La navegación espera un tiempo mínimo antes de cambiar de pantalla para que la transición no se vea cortada.

## Compilación y verificación

Desde la raíz del proyecto:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

En Windows:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/`.

## Nota sobre la API

La URL base está en `app/build.gradle.kts`, en el campo `API_BASE_URL`. Si el backend cambia de dirección, solo se modifica ese valor. Los endpoints se declaran en las interfaces de `data/remote`.

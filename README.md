# AppCorpaliv — Plataforma Móvil de Impacto Social y Vinculación
Aplicación móvil Android (MVP) que centraliza la propuesta de valor de CORPALIV y su Red Sociolaboral Alba Lab, desarrollada con Kotlin, Jetpack Compose y arquitectura MVVM.

**Colaboradores de Proyecto:** Kevin Pincheira - Ghislaine Carrasco
Proyecto de la asignatura DSY1105 · Desarrollo de Aplicaciones Móviles (Duoc UC · CITT) · Grupo 3.

---

## ¿Qué es AppCorpaliv?
AppCorpaliv es una aplicación móvil para dar a conocer el trabajo de CORPALIV (Corporación de Padres y Amigos por el Limitado Visual) y de Alba Lab, su red de inclusión social y laboral de personas con discapacidad múltiple. Permite a potenciales donantes, empresas y colaboradores conocer los programas, ver el catálogo de productos y servicios con impacto social, y manifestar su interés en colaborar. El equipo de vinculación recibe y gestiona esos registros.
La app está construida con una interfaz en Jetpack Compose y Material Design 3, con navegación centralizada mediante ViewModels y diseño adaptable a distintos tamaños de pantalla.

## ¿Para qué sirve y qué problemas resuelve?
Hoy la información sobre cómo colaborar con CORPALIV está dispersa en reuniones, presentaciones, redes sociales y contacto directo, por lo que el interés inicial de una empresa o donante rara vez se concreta. AppCorpaliv centraliza ese proceso.

**Problemas que resuelve:**
- Los interesados no encuentran en un solo lugar qué hace la organización ni cómo pueden colaborar.
- Es difícil comprender el impacto social y el destino de los aportes.
- No hay un canal claro para pasar del interés a una acción concreta (donación, alianza, voluntariado, compra de productos o capacitación).
- El equipo de vinculación no cuenta con un registro ordenado de los interesados.

## Funcionalidades
- Información institucional y propósito de CORPALIV y Alba Lab.
- Programas de inclusión laboral explicados de forma simple.
- Catálogo de productos y servicios con impacto social.
- Casos de éxito e indicadores de impacto, anonimizados.
- Formulario de contacto para registrar interés en cada modalidad de colaboración, con validación de campos.
- Envío del formulario al microservicio de registros mediante Retrofit.
- Pantalla de resumen que confirma el envío y vuelve al inicio automáticamente a los 15 segundos.
- Pantalla **Registros** con CRUD completo conectado al microservicio: listar registros, editar, cambiar el estado (nuevo → contactado → concretado) y eliminar.
- Adjuntar una foto con la cámara, solicitando el permiso en tiempo de ejecución.
- Vibración del dispositivo cuando la validación del formulario falla.
- Pantalla de login para el equipo de vinculación, validada contra el microservicio de usuarios. Según la sesión iniciada, el menú muestra u oculta opciones.
- Gestión de usuarios (CRUD) conectada al microservicio de usuarios: listar, crear, editar y eliminar.
- Modo accesible, con preferencia guardada en el dispositivo mediante DataStore.
- Navegación con barra inferior (Catálogo, Programas e Inicio) y menú lateral (Contacto, Registros, Modo Accesible, Impacto e Inicio, Logo + Login), con diseño adaptable a pantallas compactas, medianas y expandidas.


## Stack Tecnológico
| Componente | Tecnología | Versión                 |
| ---------- | ---------- |-------------------------|
| Lenguaje | Kotlin | 2.2.10                  |
| Interfaz de usuario | Jetpack Compose (Compose BOM) | 2026.02.01              |
| Sistema de diseño | Material Design 3 | —                       |
| Navegación | Navigation Compose | 2.7.7                   |
| Arquitectura | MVVM (ViewModel + StateFlow / SharedFlow) | —                       |
| ViewModel en Compose | Lifecycle ViewModel Compose | 2.8.0                   |
| Persistencia local | DataStore Preferences | 1.1.1                   |
| Diseño adaptable | Material3 Window Size Class | —                       |
| Asincronía | Kotlin Coroutines | 1.8.0                   |
| Consumo de API REST | Retrofit + convertidor Gson | 2.11.0                  |
| Cliente HTTP | OkHttp | 4.12.0                  |
| Pruebas unitarias | Kotest / MockK / Coroutines Test | 5.9.1 / 1.13.12 / 1.8.1 |
| Cobertura de pruebas | JaCoCo (integrado en Android Gradle Plugin) | —                       |
| Backend | Spring Boot + MySQL | —                       |
| Compilación | Android Gradle Plugin / Gradle | 9.4.1 / 9.6.0           |
| Versiones de Android | minSdk / targetSdk | 24 / 36                 |
| Control de versiones | Git / GitHub | —                       |

## Pantallas

| Pantalla  | Responsabilidad                                                                     |
|-----------|-------------------------------------------------------------------------------------|
| Inicio    | Presentación institucional y propósito de CORPALIV y Alba Lab.                      |
| Programas | Programas de inclusión laboral.                                                     |
| Catálogo  | Productos y servicios con impacto social.                                           |
| Impacto   | Casos de éxito e indicadores (datos ficticios o anonimizados).                      |
| Contacto  | Formulario para registrar interés en colaborar.                                     |
| Resumen   | Confirmación del envío y retorno automático al inicio.                              |
| Registros | Listado de registros recibidos, con edición, cambio de estado y eliminación.        |
| Estado    | Modo accesible, con preferencia guardada con DataStore.                             |
| Login     | Acceso para el equipo de vinculación, validado contra el microservicio de usuarios. |
| Usuarios  | Gestión de usuarios: listado, creación, edición y eliminación.                      |

## Arquitectura
La app sigue el patrón MVVM y se comunica con los microservicios por HTTP/JSON:

```
App (Compose + ViewModel) -> Repository -> Retrofit -> HTTP/JSON -> Microservicio registros (8082, Spring Boot) -> MySQL
App (Compose + ViewModel) -> Repository -> Retrofit -> HTTP/JSON -> Microservicio usuarios (8081, Spring Boot) -> MySQL
```

- `model`: clases `Registro`, `Usuario` y `LoginRequest`.
- `data/remote`: interfaces `RegistroApiService` y `UsuarioApiService`, `ApiResult` e instancias de Retrofit (una por microservicio).
- `repository`: `RegistroRepository` y `UsuarioRepository`, que entregan los resultados de la API.
- `viewmodel`: `ContactoViewModel` (formulario y envío), `RegistrosViewModel` (listado y CRUD de registros), `LoginViewModel` (login y sesión) y `UsuariosViewModel` (CRUD de usuarios).
- `ui/screens`: pantallas en Jetpack Compose.

## Endpoints

### Microservicio de registros (puerto 8082)
Repositorio: https://github.com/ghislaine386/corpaliv-microservicios

| Método | Ruta | Descripción |
| ------ | ---- | ----------- |
| POST | `/registros` | Crea un registro. |
| GET | `/registros` | Lista todos los registros. |
| GET | `/registros/{id}` | Obtiene un registro por id. |
| PUT | `/registros/{id}` | Actualiza un registro. |
| PATCH | `/registros/{id}/estado` | Cambia el estado del registro. |
| DELETE | `/registros/{id}` | Elimina un registro. |

Ejemplo de cuerpo para crear un registro:

```json
{
  "nombre": "Ghislaine",
  "correo": "ghislaine@correo.cl",
  "tipoColaboracion": "Voluntariado",
  "mensaje": "Quiero colaborar con Alba Lab"
}
```

El mensaje debe tener hasta 255 caracteres. Los estados posibles son `nuevo`, `contactado` y `concretado`.

### Microservicio de usuarios (puerto 8081)
| Método | Ruta | Descripción |
| ------ | ---- | ----------- |
| POST | `/usuarios` | Crea un usuario. |
| POST | `/usuarios/login` | Inicia sesión con correo y contraseña. |
| GET | `/usuarios` | Lista todos los usuarios. |
| GET | `/usuarios/{id}` | Obtiene un usuario por id. |
| PUT | `/usuarios/{id}` | Actualiza un usuario. |
| DELETE | `/usuarios/{id}` | Elimina un usuario. |

Ejemplo de cuerpo para crear un usuario:

```json
{
  "nombre": "Usuario Prueba",
  "correo": "prueba@correo.cl",
  "contrasena": "Prueba123",
  "rol": "usuario"
}
```

Ejemplo de cuerpo para iniciar sesión (`POST /usuarios/login`):

```json
{
  "correo": "prueba@correo.cl",
  "contrasena": "Prueba123"
}
```

## Requisitos previos

- Android Studio reciente, con soporte para Jetpack Compose.
- JDK 11 o superior (incluido con Android Studio).
- Emulador Android o celular con Android 7.0 (API 24) o superior.
- Laragon (o cualquier servidor MySQL) para la base de datos de los microservicios.

## Cómo ejecutar el proyecto

1. Inicia MySQL desde Laragon. Debe estar corriendo **antes** de levantar los microservicios.
2. Clona y ejecuta los microservicios desde el repositorio https://github.com/ghislaine386/corpaliv-microservicios (registros en el puerto 8082 y usuarios en el puerto 8081).
3. Clona este repositorio y ábrelo en Android Studio. Espera a que termine la sincronización de Gradle.
4. Ejecuta la app en un emulador con el botón **Run**. En el emulador, la app llega al microservicio de registros mediante `http://10.0.2.2:8082/`, y al microservicio de usuarios mediante `http://10.0.2.2:8081/`.
5. Comprueba que el microservicio responde abriendo `http://localhost:8082/registros` en el navegador.
6. Para iniciar sesión, la base de usuarios parte vacía: crea primero un usuario de prueba con POST: http://localhost:8081/usuarios (por ejemplo con Postman), usando el cuerpo de ejemplo de más arriba, luego inicia sesión en la app con ese correo y contraseña.

## Pruebas unitarias

Las pruebas cubren los ViewModel y el Repository con Kotest y MockK.

- Ejecutar las pruebas: `.\gradlew.bat testDebugUnitTest`
- Generar el reporte de cobertura: `.\gradlew.bat createDebugUnitTestCoverageReport`

El reporte queda en `app/build/reports/coverage/test/debug/index.html`. La cobertura de la lógica (ViewModel y Repository) supera el 80 %.

## APK firmado

Para generar el APK firmado de release:

```
.\gradlew.bat assembleRelease
```

El archivo queda en `app/build/outputs/apk/release/app-release.apk` y se firma con el keystore `app/corpaliv.jks`.

Una copia del APK firmado está en `apk/app-release.apk`.

APK firmado generado:

![APK firmado](docs/apk-firmado.png)

Keystore utilizado para la firma:

![Keystore](docs/keystore.png)
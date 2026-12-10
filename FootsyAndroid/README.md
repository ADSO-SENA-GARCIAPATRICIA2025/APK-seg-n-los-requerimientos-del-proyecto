# Footsy Android

Evidencia GA8-220501096-AA2-EV02. Aplicación móvil en Kotlin.

## Alcance del proyecto

Desarrollé los módulos de registro, inicio de sesión, catálogo y perfil. Las cuentas y la sesión se guardan en el almacenamiento privado de la aplicación. El catálogo contiene cuatro productos de prueba y permite buscar por nombre o categoría. El perfil permite actualizar el nombre y el teléfono y cerrar la sesión.

Esta entrega utiliza datos locales. La conexión con Railway, las compras, los pagos y los pedidos quedan fuera del alcance implementado. La aplicación no solicita acceso a Internet.

## Requerimientos implementados

| Código | Requerimiento | Comprobación |
| --- | --- | --- |
| RF-01 | Registrar nombre, correo y contraseña con confirmación y aceptación | Registro válido y validaciones de los campos |
| RF-02 | Evitar cuentas repetidas y contraseñas incorrectas | Pruebas de duplicados y autenticación |
| RF-03 | Iniciar y cerrar sesión | Acceso al catálogo y regreso al formulario |
| RF-04 | Conservar una sesión entre aperturas | Sesión guardada en almacenamiento privado |
| RF-05 | Consultar y buscar productos | Búsqueda por nombre y categoría |
| RF-06 | Consultar y actualizar el perfil | Guardado del nombre y teléfono |

## Organización del código

- `domain`: modelos, contrato `UserStore`, reglas `AuthService` y derivación de contraseñas `PasswordHasher`.
- `data`: implementación `LocalUserStore` y catálogo `CatalogRepository`.
- `ui`: componentes compartidos en `BaseActivity`.
- Activities: presentación y acciones de inicio, registro, catálogo y perfil.
- `res`: layouts, textos traducibles, colores, tema e identificadores.
- `src/test`: pruebas unitarias de las reglas de los módulos.

Las Activities utilizan el servicio de dominio; el servicio depende de la interfaz de almacenamiento. Esto permite probar las reglas con un almacenamiento en memoria, separado de Android. Los campos, botones y mensajes comparten componentes de presentación. La derivación de contraseña se ejecuta fuera del hilo principal durante el acceso y registro.

## Navegación

Al abrir: si existe sesión, catálogo; de lo contrario, inicio de sesión.

Inicio de sesión → registro → catálogo → perfil → catálogo.

Cerrar sesión → inicio de sesión, limpiando la pila de pantallas privadas.

## Entorno de desarrollo

- Android Studio y SDK de Android instalados en Windows.
- Android Gradle Plugin 9.2.1; Gradle Wrapper 9.4.1.
- JDK 21 para ejecutar Gradle; compatibilidad del código JVM 11.
- SDK de compilación 36.1; target SDK 36; mínimo SDK 24.
- AndroidX AppCompat, Core KTX, Activity KTX, ConstraintLayout y Material Components.
- JUnit 4.13.2 para pruebas unitarias.

El proyecto utiliza Kotlin integrado en Android Gradle Plugin 9. `local.properties` contiene la ruta del SDK de cada equipo y no se incluye en Git. No se debe cambiar la versión del plugin o del Wrapper sin comprobar su compatibilidad.

## Abrir, compilar y probar

1. Abrir esta carpeta con **Open** en Android Studio.
2. Seleccionar el JDK 21 y la instalación local del SDK si el IDE los solicita.
3. Esperar la sincronización de Gradle.
4. Ejecutar el módulo `app` en un dispositivo o emulador Android con API 24 o superior.
5. Crear una cuenta de prueba con una contraseña de ocho caracteres o más.

Desde la terminal del proyecto en Windows:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

El APK de desarrollo se genera en `app/build/outputs/apk/debug/app-debug.apk`. Los resultados de pruebas se generan en `app/build/reports/tests/testDebugUnitTest/index.html`. El análisis estático se genera en `app/build/reports/lint-results-debug.html`.

## Manejo de los datos

La aplicación guarda un hash derivado con PBKDF2 y una sal aleatoria por cuenta; no guarda la contraseña escrita por el usuario. Los datos se conservan al cerrar y abrir la aplicación. Al borrar sus datos o desinstalarla se eliminan las cuentas locales. Se deshabilitaron las copias automáticas de datos de Android para esta demostración.

## Control de versiones

El repositorio Git conserva primero el código recibido y después la implementación y sus pruebas. Los cambios se pueden consultar con `git log --oneline` y `git show`. No se incluyeron carpetas de compilación, rutas privadas del SDK ni datos locales del IDE.

## Fuentes

- Android Developers. Arquitectura: https://developer.android.com/topic/architecture
- Android Developers. Pruebas locales: https://developer.android.com/training/testing/local-tests


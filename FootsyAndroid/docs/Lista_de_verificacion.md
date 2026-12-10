# Verificación de la evidencia GA8-220501096-AA2-EV02

## Codificación de módulos según los requerimientos

La implementación contiene acceso, registro, catálogo, búsqueda y perfil, con los requerimientos RF-01 a RF-06 definidos en README. La versión trabaja con datos locales de prueba. Se debe demostrar la ejecución real del APK con el recorrido de registro, consulta y edición.

## Buenas prácticas de codificación

Las reglas de validación están separadas de las pantallas. Los paquetes identifican dominio, datos y presentación. Los componentes compartidos evitan repetir la construcción de campos y botones. Los textos se encuentran en recursos. Las pruebas verifican entradas inválidas, sesión, perfil, búsquedas y manejo de contraseñas.

## Manejo del IDE

La compilación por terminal comprueba el proyecto, pero la captura del manejo del IDE debe hacerse en Android Studio. Deben conservarse capturas propias de:

1. Proyecto abierto y paquetes visibles.
2. Archivo de una Activity o del servicio de dominio.
3. Compilación correcta del módulo app.
4. Ejecución de las pruebas unitarias.
5. Aplicación ejecutándose en el emulador o teléfono.

## Control de versiones

Se utiliza Git. El historial conserva una primera versión del proyecto recibido y una versión posterior con la implementación. Para la captura se puede mostrar la ventana Git Log del IDE o `git log --oneline` en su terminal.

## Prueba manual del APK

1. Abrir la aplicación: debe mostrar el formulario de acceso.
2. Crear una cuenta de prueba. Un correo inválido o contraseñas diferentes deben impedir el registro.
3. Al completar los datos válidos debe abrirse el catálogo.
4. Buscar Runner: debe aparecer únicamente Runner Flex.
5. Abrir Mi perfil, cambiar el nombre y teléfono, guardar y volver a entrar al perfil.
6. Cerrar sesión y comprobar que el botón Atrás no vuelve a una pantalla privada.
7. Probar una contraseña incorrecta y después la correcta.
8. Cerrar y abrir la aplicación para comprobar la sesión y los datos guardados.

Las capturas y los resultados de esta lista se completan únicamente después de ejecutar cada comprobación. La existencia de un archivo APK por sí sola no acredita estas pruebas.

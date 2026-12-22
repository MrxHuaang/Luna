# Luna para Y12 Pro

App personal para Android 12 o posterior. Incluye el saludo paisa 2.3 de Juan en WAV mono a 44,1 kHz. No necesita internet ni acceso al micrófono. Los ajustes se guardan en el celular.

## Primer uso

1. En Luna, pulsa Activar Luna. Acepta Dispositivos cercanos y Notificaciones.
2. En los ajustes de la app en Xiaomi, habilita el inicio automático y elige Sin restricciones para la batería si el sistema cierra Luna. Evita forzar el cierre.
3. Con la moto detenida, conecta el Y12 Pro por Bluetooth y activa Audio multimedia. Mantén el nombre original del dispositivo. Desconecta otros auriculares durante la prueba.
4. Espera cuatro segundos. Si se cruzan los avisos, aumenta la espera. La voz interna en inglés o chino sigue funcionando. La prueba manual usa la salida actual, que puede ser el altavoz.
5. Pon música y compara el ecualizador encendido y apagado. El ajuste inicial es de +2 dB para graves, +1 dB para medios y −2 dB para agudos. Es un punto de partida elegido sin mediciones del casco. Los cambios se aplican al soltar el control.

## Funcionamiento

El monitor en primer plano usa una notificación de baja prioridad. Al detectar una única salida Bluetooth A2DP correspondiente al Y12 Pro intenta habilitar el ecualizador y programa un saludo. El saludo automático comprueba la ruta y omite la reproducción durante llamadas o con volumen multimedia en cero. Pausar Luna detiene el monitor, libera los efectos y desactiva el arranque tras reiniciar.

Android puede restringir el ecualizador global de sesión 0. Si falla, Luna intenta aplicar el efecto en sesiones de reproductores que anuncian la apertura de su sesión de efectos. Si aparece Sin efecto compatible, prueba a cerrar y volver a abrir el reproductor con Luna activa. Que Android admita el efecto no garantiza que todas las rutas de audio lo usen. No controla el audio interno del intercom ni las conversaciones entre pilotos.

## Compilación

Windows con PowerShell 7, JDK 21, Android SDK Platform 35 y Build Tools 36.0.0. Ejecuta ./build.ps1 desde la carpeta extraída. El script utiliza ANDROID_HOME o la ruta habitual de Android Studio. Genera build/Luna.apk y una clave local de desarrollo en la carpeta superior si no existe. La clave original queda localmente en el PC y no se distribuye. Para actualizar la instalación actual se necesita esa misma clave. El APK está pensado para uso personal.

## Accesos rápidos

La notificación de Luna permite pausar el servicio. Al tocar la notificación en pausa, Luna vuelve a activarse. Si se descartó, usa el botón Luna del centro de control. Se puede añadir desde Ajustes dentro de Luna en Android 13 y posteriores, o desde la edición del panel. Luna no enciende el Bluetooth por su cuenta. Si se pausa con el Y12 Pro conectado y se reactiva, se programa otro saludo.


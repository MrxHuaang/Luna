# Luna

[Descargar Luna.apk](https://github.com/MrxHuaang/Luna/releases/latest/download/Luna.apk)

Aplicación personal para el intercomunicador Y12 Pro en Android 12 o posterior. Reproduce un saludo local al conectar el casco y permite ajustar tres bandas de ecualización. La curva muestra los ajustes elegidos para graves, medios y agudos. Funciona sin internet.

<img src="preview.png" width="300" alt="Pantalla de Luna con controles de sonido">

## Perfiles de sonido

| Perfil | Graves | Medios | Agudos |
| --- | ---: | ---: | ---: |
| Ruta | +2 | +1 | −2 |
| Plano | 0 | 0 | 0 |
| Bajos | +4 | 0 | −1 |
| Voz | −1 | +3 | +1 |

Valores en dB. Son puntos de partida ajustables. En **Saludo** puedes probar la voz y elegir la espera. En **Ajustes** puedes añadir el botón del panel rápido. La notificación permite pausar y reactivar Luna.

## Instalación y desarrollo

Descarga el APK de Releases o consulta [la guía de compilación y uso](LEEME.md). La contraseña de la clave de desarrollo se pide durante la compilación o se toma de la variable de entorno LUNA_SIGN_PASS. Conserva la clave local para futuras actualizaciones.

El audio personalizado es para uso personal. Las fuentes incluyen sus licencias en res/raw. No se distribuyen claves de firma. El efecto depende de la compatibilidad de Android y del reproductor. No modifica el firmware ni silencia los avisos del casco.


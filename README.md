# Cardeck (Android)

Aplicación Android (Kotlin + Jetpack Compose + Material 3) para digitalizar, organizar y consultar tarjetas de presentación en una vista 3D interactiva (cascada o carrusel horizontal).

## Características principales

- **Cascada 3D y Carrusel horizontal:** Vista tipo mazo/billetera en cascada o carrusel horizontal con perspectiva 3D ajustable y desplazamiento fluido.
- **Carpetas con íconos y organización:** Organiza tus tarjetas en carpetas personalizables (ícono y color con contraste WCAG), reordénalas, deselecciona la carpeta activa para ver todas tus tarjetas o usa `Sin carpeta` automática al eliminar una carpeta.
- **Captura y recorte automático (anverso y reverso):**
  - Escáner inteligente con **Google ML Kit Document Scanner** (detección automática de bordes y perspectiva para anverso y reverso, con soporte de cámara y galería).
  - Relación de aspecto adaptable y recambio rápido de foto desde la misma tarjeta.
- **Modo Foco y giro 3D:** Toca una tarjeta para enfocarla y girarla en 3D (180°) entre anverso y reverso.
- **OCR y detección de QR:** Reconocimiento de texto con **ML Kit Text Recognition** y lectura/reconstrucción de códigos QR con **ZXing**.
- **Panel inferior de contacto y edición en línea:** Acciones rápidas (llamar, WhatsApp, correo, web, copiar, guardar en Contactos de Android) y edición directa de todos los campos.
- **Actualizaciones vía GitHub Releases:** Detección automática de nuevas versiones publicadas en GitHub (`Frankie-Development/Cardeck`), con descarga e instalación del APK correspondiente al ABI del dispositivo.
- **Respaldo `.zip`:** Exportación e importación local de carpetas, tarjetas, códigos QR e imágenes.

## Requisitos de compilación

- **JDK 21**
- **Android SDK** (`compileSdk 35`, `minSdk 26`)
- **Gradle Wrapper** (incluido en el proyecto)

## Compilación

```powershell
# Compilar APK Debug
.\gradlew.bat assembleDebug

# Compilar APK Release (splits ABI + universal)
.\gradlew.bat assembleRelease
```

## Releases y firma

- Este repositorio está excluido del hook global (`core.hooksPath = .githooks`).
- El versionado SemVer, los tags `vX.Y.Z`, la compilación de APKs y la publicación de GitHub Releases se gestionan automáticamente mediante `.github/workflows/release.yml` al hacer merge o squash-merge en `main`.
- La firma fija de Release lee `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` y `ANDROID_KEY_PASSWORD` en GitHub Secrets (o `keystore.properties` en local).

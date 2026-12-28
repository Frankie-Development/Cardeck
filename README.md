# Tarjetero Digital (Android)

Aplicación Android (Kotlin + Jetpack Compose + Material 3) para digitalizar, organizar y consultar tarjetas de presentación en una cascada interactiva en 3D.

## Características principales

- **Cascada 3D interactiva:** Vista tipo billetera en cascada con perspectiva 3D, profundidad y desplazamiento fluido.
- **Grupos con iconos y swipe horizontal:** Organiza tus tarjetas en grupos personalizables (icono y color) y navega entre ellos deslizando horizontalmente.
- **Captura y recorte automático (ambas caras):**
  - Escáner inteligente con **Google ML Kit Document Scanner** (detección automática de bordes y perspectiva para frente y reverso, con soporte de cámara y galería).
  - Carga directa desde galería con recorte automático de bordes (`CardAutoCropper`).
- **Modo Foco y giro 3D:** Al tocar una tarjeta, esta pasa a foco mientras las demás desaparecen; puedes girarla en 3D (180°) para ver frente y reverso.
- **Reconocimiento de texto tipo Google Lens (ML Kit Text Recognition):** Extrae automáticamente texto de ambas caras y clasifica nombre, cargo, empresa, teléfonos, correos, sitios web, redes sociales y dirección.
- **Panel inferior de contacto:** Hoja deslizable desde la parte inferior que agrupa toda la información en texto plano y acciones rápidas (llamar, WhatsApp, correo, web, copiar, guardar en Contactos de Android y editar).

## Requisitos de compilación

- **JDK 17**
- **Android SDK** (compileSdk 35, minSdk 26)
- **Gradle 8.10.2** (incluido vía wrapper)

## Compilación

```powershell
# Compilar APK Debug
.\gradlew.bat assembleDebug

# Compilar APK Release
.\gradlew.bat assembleRelease
```

## Convenciones del repositorio

Este repositorio sigue los estándares de `REPO_STANDARDS.md`:
- Ramas: `main` (estable) y `develop` (desarrollo diario).
- Auto-versionado automático mediante `version.properties` y hook global `E:/Github/git-hooks`.

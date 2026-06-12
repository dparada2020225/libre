# Libre — Guía paso a paso (Android Studio → APK)

App de rachas para dejar vicios/hábitos: hábitos ilimitados, contador en vivo, hitos, historial de recaídas y frase del día.

## 1. Instalar Android Studio

1. Descarga Android Studio desde https://developer.android.com/studio
2. Instala con las opciones por defecto (incluye el SDK de Android).
3. Ábrelo y deja que termine de descargar componentes la primera vez.

## 2. Crear el proyecto

1. **New Project** → plantilla **Empty Activity** (la que tiene el logo de Compose).
2. Configura EXACTAMENTE así (importante para que el código funcione):
   - **Name:** `Libre`
   - **Package name:** `com.denil.libre`
   - **Minimum SDK:** API 24
   - **Build configuration language:** Kotlin DSL (default)
3. **Finish** y espera a que termine el "Gradle sync" (barra inferior).

## 3. Copiar el código de la app

En esta carpeta (`Libre`) está todo el código en `app/src/main/java/com/denil/libre/`.

1. Cierra Android Studio (o solo asegúrate de que no esté sincronizando).
2. Abre el explorador de archivos en la carpeta de tu proyecto (normalmente `C:\Users\parad\AndroidStudioProjects\Libre`).
3. Copia la carpeta `app\src\main\java\com\denil\libre` de AQUÍ y pégala sobre la misma ruta del proyecto. Cuando pregunte, elige **Reemplazar todos los archivos**.
4. Abre Android Studio de nuevo → **File → Sync Project with Gradle Files**.

No necesitas tocar nada más: no usa librerías extra, todo viene con la plantilla.

## 4. Probarla

- **Emulador:** Device Manager → crea un dispositivo (ej. Pixel 8) → botón ▶ Run.
- **Tu teléfono:** activa *Opciones de desarrollador* (toca 7 veces "Número de compilación" en Ajustes → Acerca del teléfono), activa *Depuración USB*, conecta por USB y dale ▶ Run.

## 5. Generar el APK

1. Menú **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
2. Al terminar sale una notificación → clic en **locate**.
3. El archivo está en: `app\build\outputs\apk\debug\app-debug.apk`

## 6. Instalarlo en tu teléfono

1. Pasa el `app-debug.apk` al teléfono (USB, Drive, WhatsApp a ti mismo, etc.).
2. Ábrelo y permite "Instalar apps desconocidas" cuando lo pida.
3. Listo, ya tienes Libre instalada.

> Nota: el APK *debug* sirve perfecto para uso personal. Si algún día quieres publicarla en Play Store, se genera un APK/AAB firmado con **Build → Generate Signed App Bundle / APK**.

## Estructura del código

| Archivo | Qué hace |
|---|---|
| `MainActivity.kt` | Punto de entrada y navegación |
| `data/HabitRepository.kt` | Guarda/carga hábitos (SharedPreferences, sin internet) |
| `ui/screens/HomeScreen.kt` | Lista de hábitos, frase del día, agregar hábito |
| `ui/screens/DetailScreen.kt` | Contador en vivo, hitos, botón de recaída, historial |
| `util/Util.kt` | Frases, hitos, formato de tiempo |
| `ui/theme/` | Tema claro/oscuro automático |

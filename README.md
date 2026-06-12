# Libre

Aplicación Android para dejar vicios y malos hábitos. Permite registrar tantos hábitos como se quiera y llevar la racha de cada uno por separado, con contador en tiempo real, hitos de progreso y registro de recaídas.

## Funcionalidades

- **Hábitos ilimitados**: registra todos los vicios o hábitos que quieras dejar, cada uno con su propio nombre e ícono.
- **Racha en tiempo real**: contador en vivo con días, horas, minutos y segundos desde la última vez.
- **Fecha de inicio personalizada**: al crear un hábito puedes elegir desde un calendario el día en que lo dejaste, para no perder el progreso que ya llevabas.
- **Hitos**: metas progresivas (1 día, 3 días, 1 semana, 2 semanas, 1, 2, 3 y 6 meses, 1 año) con barra de progreso hacia el siguiente hito.
- **Registro de recaídas**: al recaer, la racha se reinicia y se guarda la fecha, una nota opcional y la duración exacta de la racha que terminó.
- **Frase del día**: mensaje motivacional que cambia diariamente en la pantalla principal.
- **Tema claro y oscuro**: se adapta automáticamente al tema del sistema.
- **100 % offline**: todos los datos se guardan en el dispositivo. No requiere internet, cuentas ni permisos.

## Descarga

Descarga el APK más reciente desde la sección de [Releases](https://github.com/dparada2020225/libre/releases).

> Al instalarlo deberás permitir la instalación de aplicaciones de orígenes desconocidos.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Persistencia | SharedPreferences (JSON, sin dependencias externas) |
| Build | Gradle (Kotlin DSL), AGP 8.7 |
| SDK mínimo | API 26 (Android 8.0) |
| SDK objetivo | API 35 |

## Estructura del proyecto

```
app/src/main/java/com/denil/libre/
├── MainActivity.kt              # Punto de entrada y navegación
├── data/
│   └── HabitRepository.kt       # Modelo de datos y persistencia local
├── ui/
│   ├── screens/
│   │   ├── HomeScreen.kt        # Lista de hábitos, frase del día, alta de hábitos
│   │   └── DetailScreen.kt      # Contador, hitos, recaídas e historial
│   └── theme/                   # Tema claro/oscuro (Material 3)
└── util/
    └── Util.kt                  # Hitos, frases y utilidades de formato
```

## Compilar desde el código

1. Clona el repositorio y ábrelo con Android Studio (Ladybug o superior).
2. Espera la sincronización de Gradle.
3. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
4. El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Privacidad

La aplicación no recopila ni transmite ningún dato. Toda la información se almacena exclusivamente en el dispositivo del usuario.

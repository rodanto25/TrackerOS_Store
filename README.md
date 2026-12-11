# TrackerOS Store

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose** como parte del ecosistema **TrackerOS**. Permite explorar el catálogo de hardware y módulos de telemetría para motocicletas, gestionar pedidos de usuario y sincronizar información en tiempo real con la nube.

## Características Principales

- **Catálogo de Productos TrackerOS:** Visualización detallada de módulos de detección de accidentes, sensores y accesorios compatibles.
- **Gestión de Usuarios y Pedidos:** Flujo de compra y registro de órdenes vinculado a historias de usuario y criterios de aceptación definidos.
- **Sincronización en Tiempo Real:** Persistencia y consulta dinámica de productos e inventario mediante **Firebase Realtime Database**.
- **Interfaz Moderna (Material Design 3):** Construida de forma declarativa con **Jetpack Compose** y soporte de temas adaptativos.

## Tecnologías Utilizadas

- **Lenguaje:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Backend / Base de Datos:** Firebase Realtime Database
- **Build System:** Gradle (Kotlin DSL & Version Catalogs `libs.versions.toml`)
- **IDE:** Android Studio

## Estructura del Proyecto

```text
TrackerOS_Store/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/trackeros_store/   # Lógica de negocio, modelos y vistas Compose
│           └── res/                                # Recursos gráficos, temas y configuraciones XML
├── gradle/                                         # Wrapper y catálogo de dependencias
└── build.gradle.kts                                # Configuración de compilación

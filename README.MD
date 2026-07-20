# Cotizaciones App - LeaderLed

![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-purple.svg)
![Compose](https://img.shields.io/badge/Jetpack_Compose-1.7-green.svg)
![Platform](https://img.shields.io/badge/Platform-Android-blue.svg)

**Cotizaciones App** es una herramienta interna desarrollada para **LeaderLed** diseñada para agilizar el proceso de creación, gestión y seguimiento de cotizaciones comerciales. La aplicación permite administrar un catálogo de productos, base de datos de clientes y visualizar tendencias de precios de manera intuitiva.

## 🚀 Características

- **Dashboard Inteligente:** Resumen de cotizaciones mensuales, estadísticas de clientes y productos.
- **Gestión de Cotizaciones:** Creación y visualización de presupuestos de forma rápida.
- **Catálogo de Productos:** Control de inventario con historial de precios mediante gráficas dinámicas.
- **Directorio de Clientes:** Seguimiento de los clientes más activos y su volumen de compra.
- **Interfaz Moderna:** Construida totalmente en Jetpack Compose siguiendo las guías de Material Design 3.

## 🛠️ Stack Tecnológico

- **Lenguaje:** [Kotlin](https://kotlinlang.org/)
- **UI:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Arquitectura:** MVVM (Model-View-ViewModel) con Clean Architecture.
- **Inyección de Dependencias:** Hilt (Dagger).
- **Navegación:** Compose Navigation.
- **Carga de Imágenes:** Coil.
- **Gráficas:** Custom Canvas API para el historial de precios.

## 📦 Instalación y Configuración

1. Clona este repositorio:
   ```bash
   git clone https://github.com/LeaderLed/cotizaciones-app.git
   ```
2. Abre el proyecto en **Android Studio (Ladybug o superior)**.
3. Sincroniza el proyecto con los archivos de Gradle.
4. Ejecuta la aplicación en un emulador o dispositivo físico con Android 8.0 (API 26) o superior.

## 📁 Estructura del Proyecto

- `domain`: Modelos de datos y lógica de negocio pura.
- `infrastructure`: Implementaciones de servicios, repositorios y persistencia.
- `presentation`: Componentes de la interfaz de usuario (Screens, Components, Navigation).

---

Desarrollado por el equipo de **LeaderLed**.
# Metamapa - Observatorio de Eventos Geoespaciales

Este proyecto fue desarrollado para la materia **Diseño de Sistemas de Información** en la UTN FRBA. Consiste en una aplicación robusta diseñada para funcionar como un **repositorio de hechos**, permitiendo el registro y categorización de sucesos naturales, tecnológicos y sociales.

## 🎯 Objetivo del Sistema
El sistema permite centralizar información de diversos eventos y organizarlos en **colecciones dinámicas** basadas en criterios configurables. El valor diferencial radica en su **mapa interactivo**, donde los usuarios pueden visualizar la distribución geográfica de los hechos según los filtros aplicados.

## 🛠️ Tecnologías y Herramientas
* **Lenguaje:** Java 17
* **Framework:** Spring Boot
* **Motor de Plantillas:** Thymeleaf
* **Persistencia:** Spring Data JPA / Hibernate
* **Base de Datos:** MySQL
* **Arquitectura:** Microservicios

## 🏗️ Características Principales
* **Arquitectura de Microservicios:** Implementación orientada a servicios independientes para la gestión de hechos, usuarios y geolocalización.
* **Mapa Interactivo:** Integración de herramientas de mapeo para la visualización de datos geoespaciales en tiempo real.
* **Seguridad:** Implementación de **Spring Security** para el manejo de sesiones y roles de usuario.
* **Colecciones Configurables:** Motor de filtrado avanzado que permite agrupar hechos bajo criterios personalizados.
* **Interfaz Dinámica:** Vistas generadas con Thymeleaf que aseguran una experiencia de usuario fluida sin sacrificar el renderizado del lado del servidor.

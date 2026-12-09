# Documentación Técnica y Arquitectura del Proyecto: Flujo Planner

Este documento detalla la arquitectura de software implementada, la responsabilidad de cada componente del sistema, las tecnologías seleccionadas y el proceso completo de despliegue en producción realizado para la aplicación **Flujo Planner**.

---

## 1. Arquitectura General del Sistema

El sistema fue diseñado bajo una **arquitectura cliente-servidor desacoplada**, dividiendo las responsabilidades en tres capas independientes alojadas en la nube:

1. **Capa de Presentación (Frontend):**
   * **Tecnologías:** HTML5, CSS3 y JavaScript Vanilla (ES6+).
   * **Alojamiento:** Netlify (`https://flujo-planner.netlify.app`).
   * **Función:** Provee la interfaz de usuario interactiva, gestiona el estado de la sesión localmente mediante `localStorage` y se comunica de forma asíncrona con el servidor mediante la API `fetch`.

2. **Capa de Lógica y Servicios (Backend):**
   * **Tecnologías:** Java, Spring Boot, Spring Security, Spring Data JPA y Gradle.
   * **Alojamiento:** Railway (`https://flujo-backend-production.up.railway.app`).
   * **Función:** Expone una API RESTful estructurada en capas, aplica reglas de negocio, valida identidades mediante tokens JWT y controla el acceso de orígenes externos mediante políticas CORS.

3. **Capa de Persistencia (Base de Datos):**
   * **Tecnología:** MySQL.
   * **Alojamiento:** Instancia gestionada en Railway.
   * **Función:** Almacena de forma relacional y persistente los usuarios, credenciales encriptadas y registros operativos de la aplicación.

---

## 2. Estructura de Paquetes del Backend y Responsabilidades

El backend sigue el patrón de **Arquitectura en Capas**, lo que facilita el mantenimiento, las pruebas y la escalabilidad del código:

* **`controller` (Controladores REST):**
  * *Responsabilidad:* Actúa como puerta de entrada a la API. Recibe las peticiones HTTP (`GET`, `POST`, `PUT`, `DELETE`) bajo el prefijo `/api`, deserializa los cuerpos JSON y retorna las respuestas con los códigos de estado HTTP adecuados (`200 OK`, `201 Created`, `401 Unauthorized`, `403 Forbidden`).
* **`service` (Lógica de Negocio):**
  * *Responsabilidad:* Contiene las reglas del dominio. Coordina las validaciones antes de interactuar con la base de datos (por ejemplo, verificar que un correo no esté duplicado al registrarse, encriptar contraseñas con BCrypt o asegurar que un usuario solo modifique sus propios recursos).
* **`repository` (Acceso a Datos):**
  * *Responsabilidad:* Interfaces que extienden de `JpaRepository`. Traducen las operaciones de Java a consultas SQL optimizadas para MySQL sin necesidad de escribir código SQL repetitivo.
* **`model` / `entity` (Entidades de Dominio):**
  * *Responsabilidad:* Clases anotadas con `@Entity` que mapean directamente las tablas de la base de datos relacional (`User`, `Task`, etc.) y definen sus claves primarias y relaciones.
* **`dto` (Data Transfer Objects):**
  * *Responsabilidad:* Objetos planos diseñados exclusivamente para transportar información entre el cliente y el servidor (ej. `RegisterRequest`, `LoginRequest`, `AuthResponse`). Evitan exponer la estructura interna de la base de datos o datos sensibles como contraseñas encriptadas.
* **`security` / `config` (Seguridad y Configuración):**
  * *Responsabilidad:* Define la cadena de filtros de Spring Security, configura la política sin estado (*stateless*), intercepta cada petición para validar la firma del token JWT y establece las reglas de **CORS** para autorizar únicamente peticiones provenientes del dominio del frontend.

---

## 3. Tecnologías y Herramientas Utilizadas 

| Tecnología / Herramienta | ¿Por qué se eligió? | ¿Qué se hizo con ella en el proyecto? |
| :--- | :--- | :--- |
| **Spring Boot** | Acelera el desarrollo de APIs REST mediante autoconfiguración y un servidor Tomcat embebido listo para producción. | Se construyó toda la columna vertebral del backend, configurando perfiles dinámicos mediante variables de entorno (`${PORT}`, `${DB_URL}`). |
| **Lombok** | Reduce drásticamente el código repetitivo (*boilerplate*) en Java, manteniendo las clases limpias y legibles. | Se aplicaron anotaciones como `@Data`, `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` y `@Builder` en entidades y DTOs para autogenerar constructores y métodos de acceso en tiempo de compilación. |
| **Spring Security + JWT** | Permite implementar autenticación segura y escalable sin saturar la memoria del servidor con sesiones tradicionales. | Se crearon filtros personalizados para generar y verificar tokens JWT en cada petición privada mediante el encabezado `Authorization: Bearer <token>`, dejando públicas únicamente las rutas `/api/auth/**`. |
| **Spring Data JPA / Hibernate** | Abstrae la comunicación con MySQL mediante mapeo objeto-relacional (ORM). | Se gestionó la creación y actualización automática del esquema de tablas en producción y se ejecutaron operaciones CRUD de forma declarativa. |
| **Gradle** | Automatiza la descarga de dependencias y el empaquetado del proyecto. | Se configuró el archivo `build.gradle` (deshabilitando la generación del archivo `-plain.jar`) para compilar un único archivo `.jar` ejecutable para Railway. |
| **Railway** | Ofrece despliegue continuo desde GitHub y aprovisionamiento integrado de bases de datos MySQL en la nube. | Se desplegó el contenedor del backend, se enlazó la base de datos MySQL mediante variables internas y se expuso el servicio por HTTPS en el puerto `8080`. |
| **Netlify** | Optimizado para servir aplicaciones web estáticas con certificados SSL automáticos y despliegue continuo. | Se publicó el frontend, se personalizó el dominio a `flujo-planner.netlify.app` y se conectó con la API en producción. |

Frontend
Este backend está desacoplado del frontend  y se comunica con una API REST independiente.

Repositorio del frontend [https://github.com/yulianaquinterob/planificador-tareas.git]

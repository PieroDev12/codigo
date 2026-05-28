# CoworkLima S.A.C. - Sistema de Reservas de Sala

Este proyecto es la solución al examen integrador de **Spring Boot Core & Arquitectura Backend** para la empresa **CoworkLima S.A.C.**

---

## Datos del Estudiante
- **Alumno**: Pedro Piero Lopez Mego
- **Curso**: Bootcamp Java Full Stack
- **Módulo**: M3 - Spring Boot
- **Repositorio GitHub**: [https://github.com/PieroDev12/codigo.git](https://github.com/PieroDev12/codigo.git)

---

## Cómo Ejecutar el Proyecto
Para arrancar el servidor en el puerto configurado (`9090`), ejecute el siguiente comando desde la raíz del proyecto (`cowork-api`):

```bash
./mvnw spring-boot:run
```

Si se encuentra en Windows (PowerShell/CMD):
```powershell
.\mvnw.cmd spring-boot:run
```

El servidor iniciará en: `http://localhost:9090`

---

## Listado de Endpoints

###  Información de la API
- **GET** `/api/info` - Obtiene información de la aplicación (nombre, versión, autor).

### Gestión de Salas (`/api/salas`)
- **GET** `/api/salas` - Obtiene la lista completa de todas las salas (Status `200 OK`).
- **GET** `/api/salas/{id}` - Obtiene la información detallada de una sala por su ID (Status `200 OK`).
- **POST** `/api/salas` - Crea una nueva sala. Si el campo `activa` no se envía, se establece en `true` por defecto (Status `201 Created`).
- **PUT** `/api/salas/{id}` - Actualiza los datos de una sala existente (Status `200 OK`).
- **DELETE** `/api/salas/{id}` - Elimina una sala por su ID y realiza un **borrado en cascada** de todas sus reservas asociadas en memoria (Status `204 No Content`).

### Gestión de Reservas (`/api/reservas`)
- **POST** `/api/reservas` - Crea una nueva reserva. El estado inicial siempre se fuerza a `"PENDIENTE"`. Valida que la sala asociada exista y esté activa (Status `201 Created`).
- **GET** `/api/reservas/{id}` - Obtiene los detalles de una reserva por su ID (Status `200 OK`).
- **GET** `/api/reservas` - Lista reservas aplicando intersección (combinación) de filtros opcionales por query params: `estado`, `fecha` (yyyy-MM-dd) y `salaId` (Status `200 OK`).
- **GET** `/api/reservas/sala/{salaId}` - Lista todas las reservas asociadas a una sala específica (Status `200 OK`).
- **PUT** `/api/reservas/{id}/estado` - Cambia el estado de una reserva mediante el parámetro `nuevoEstado`. Solo acepta `PENDIENTE`, `CONFIRMADA` o `CANCELADA`. De lo contrario, lanza `RuntimeException` (Status `200 OK`).
- **DELETE** `/api/reservas/{id}` - Elimina una reserva del sistema por su ID (Status `204 No Content`).
- **POST** `/api/reservas/{id}/comprobante` - Recibe un archivo PDF (`MultipartFile` con nombre de parámetro `file`) y el header `X-Cliente-Id`, retornando un JSON con el nombre y tamaño del archivo (Status `200 OK`).

---

## Responsabilidad de las Capas (Arquitectura de Software)

1. **`controller/` (Capa de Presentación)**: Recibe los requests HTTP, extrae parámetros de consulta, cuerpos JSON, cabeceras, multipart files, y delega de manera directa toda la ejecución a la capa Service. Retorna respuestas HTTP apropiadas (e.g. `200 OK`, `210 Created`, `204 No Content`).
2. **`service/` (Capa de Negocio)**: Implementa la lógica de dominio del sistema, validaciones y reglas obligatorias (por ejemplo, validar que una sala exista/esté activa antes de reservar, forzar el estado `"PENDIENTE"` al crear, aplicar filtros avanzados usando la API Stream, realizar transiciones de estado permitidas, y ejecutar el borrado en cascada).
3. **`repository/` (Capa de Persistencia)**: Almacena y administra las colecciones de datos en memoria de forma segura utilizando colecciones concurrentes (`CopyOnWriteArrayList`) y realiza la auto-generación secuencial de IDs mediante contadores atómicos (`AtomicLong`).
4. **`model/` (Capa de Dominio)**: Contiene los modelos u objetos de negocio (`Sala` y `Reserva`) que representan el estado interno de la memoria persistente del sistema.
5. **`dto/` (Capa de Transferencia de Datos)**: Define estructuras inmutables de datos mediante `record` de Java 17 para el intercambio limpio con el cliente, permitiendo aislar la información sensible (como `passwordInterno`) y dando formato con anotaciones Jackson (`@JsonFormat`).
6. **`mapper/` (Capa de Mapeo)**: Contiene las funciones de conversión manuales y puras (`static`) entre entidades de dominio (`model`) y objetos de transferencia (`dto`), encargándose de procesar campos derivados (como `descripcionCorta`).

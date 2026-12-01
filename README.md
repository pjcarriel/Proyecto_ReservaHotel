# Hotel Reservas

Sistema de reservas de un hotel: usuarios con roles, tipos de habitación, habitaciones, huéspedes y reservas con cálculo de IVA y control de disponibilidad por fechas.

| Parte | Tecnología | Carpeta |
| --- | --- | --- |
| Backend | Spring Boot 4.1, Java 21, Spring Security + JWT, JPA, MySQL | [Backend_ReservasHotel](Backend_ReservasHotel) |
| Frontend | Angular 22 | [frontend-reserva-hotel](frontend-reserva-hotel) |
| Pruebas de API | Colecciones de Postman | [docs/postman](docs/postman) |

El backend sigue la arquitectura hexagonal del proyecto de referencia: `domain` (modelos y reglas), `application` (puertos y servicios) e `infrastructure` (controladores, entidades, repositorios, adaptadores y seguridad). Todas las respuestas usan el formato `ActionResponse { message, result }`.

## Requisitos

- **Java 21** (el proyecto trae Maven Wrapper, no hace falta instalar Maven)
- **MySQL 8**
- **Node.js 22 o superior** con npm

## 1. Configurar la base de datos

Cada integrante tiene MySQL con su propio puerto y contraseña, así que la configuración personal va en un archivo que **no se sube a git**:

1. En `Backend_ReservasHotel`, copia `application-local.properties.example` como `application-local.properties`.
2. Escribe tus datos:

   ```properties
   DB_PORT=3306
   DB_USERNAME=root
   DB_PASSWORD=tu_contraseña
   ```

La base `reservas_hotel_db` y sus tablas se crean solas al arrancar. También se pueden usar las variables de entorno `DB_PORT`, `DB_USERNAME`, `DB_PASSWORD` o `DB_URL`.

## 2. Levantar el backend

```powershell
cd Backend_ReservasHotel
.\mvnw spring-boot:run
```

Queda en `http://localhost:8080`. Para comprobarlo abre `http://localhost:8080/api/v1/health`.

## 3. Levantar el frontend

```powershell
cd frontend-reserva-hotel
npm install
npm start
```

Abre `http://localhost:4200`.

## Usuario administrador inicial

La primera vez que arranca el backend, si la tabla `usuario` está vacía, se crea:

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| `admin` | `Admin2026*` | ADMIN |

Desde la pantalla **Usuarios** el administrador puede crear las cuentas de recepción. Es recomendable cambiar esta contraseña después del primer ingreso.

## Roles y permisos

| Acción | ADMIN | RECEPCIONISTA |
| --- | :---: | :---: |
| Iniciar sesión, ver el inicio | ✅ | ✅ |
| Huéspedes y reservas (crear, consultar, editar, cancelar) | ✅ | ✅ |
| Tipos de habitación y habitaciones (crear, consultar, editar) | ✅ | ✅ |
| Eliminar tipos de habitación y habitaciones | ✅ | ❌ |
| Usuarios | ✅ | ❌ |

El backend aplica estos permisos con JWT (sin token responde 401 y sin permiso 403), y el frontend oculta del menú y de las pantallas lo que el rol no puede usar.

## Endpoints

Todos empiezan con `http://localhost:8080/api/v1`. Salvo el login y `health`, piden el encabezado `Authorization: Bearer <token>`.

| Recurso | Endpoints |
| --- | --- |
| Login | `POST /auth/login` |
| Usuarios | `GET /usuario`, `GET /usuario/{id}`, `POST /usuario`, `PUT /usuario/{id}`, `PATCH /usuario/{id}` (activar/desactivar), `DELETE /usuario/{id}` |
| Tipos de habitación | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` en `/tipo-habitacion` |
| Habitaciones | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` en `/habitacion` |
| Huéspedes | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` en `/huesped` |
| Reservas | `GET /reserva` (filtro opcional `?huespedId=`), `GET /reserva/{id}`, `POST /reserva`, `PATCH /reserva/{id}/cancelar` |
| Estado | `GET /health` |

## Reglas del negocio

- La reserva valida que la salida sea posterior a la entrada y que la entrada no esté en el pasado.
- Una habitación no se puede reservar si está en mantenimiento o si tiene otra reserva **confirmada** que se cruce con las fechas.
- Total de la reserva = noches × precio por noche de cada habitación + **IVA 15 %**.
- No se puede eliminar un huésped con reservas ni un tipo de habitación con habitaciones.
- Cédula, email, nombre del tipo, número de habitación y username no se repiten.

## Pruebas

```powershell
# Backend (las pruebas de contexto y persistencia necesitan MySQL)
cd Backend_ReservasHotel
.\mvnw test

# Frontend
cd frontend-reserva-hotel
npm test -- --watch=false
```

Las colecciones de Postman y la guía para ejecutarlas están en [docs/postman](docs/postman/README.md). La colección final recorre todos los endpoints con ambos roles.

## Equipo

| Integrante | Módulos |
| --- | --- |
| Pamela Carriel | Base del backend, usuarios, login con JWT, seguridad por roles, base de Angular, menú, usuarios y dashboard |
| Stalin Roche | Tipos de habitación, habitaciones, aspectos AOP, permisos por rol en sus pantallas y colección final de Postman |
| Jonathan Tambaco | Huéspedes, reservas (persistencia, disponibilidad, cancelación) y pantallas de huéspedes y reservas |

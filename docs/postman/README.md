# Colecciones de Postman — Reserva Hotel

La colección final `ReservaHotel_Final.postman_collection.json` corresponde a la
actividad #32 y cubre los **27 endpoints** implementados en el backend sincronizado
desde `main` (`b31f6cd`). Contiene 89 solicitudes ordenadas, con autenticación,
comprobaciones para ADMIN y RECEPCIONISTA, CRUD, validaciones y reservas.
Las respuestas siguen `ActionResponse { message, result }`.

También se mantienen las colecciones específicas de TipoHabitacion, Habitacion/AOP
y Usuario/Login. Se actualizaron para iniciar sesión como ADMIN y funcionar con
las restricciones de seguridad. Configuran el token durante la ejecución; no
incluyen contraseñas reales.

## Preparar el entorno

Requisitos: Java 21, MySQL y un usuario ADMIN en una base de pruebas. En una base
vacía se crea el administrador definido en `UsuarioInicial.java`.
Desde `Backend_ReservasHotel`, configura la conexión con las variables `DB_URL`,
`DB_PORT`, `DB_USERNAME`, `DB_PASSWORD` o el archivo ignorado
`application-local.properties`, siguiendo el ejemplo compartido.

```powershell
.\mvnw.cmd spring-boot:run
```

La colección crea datos ficticios con nombres únicos. Ejecuta las pruebas sobre
una base independiente de los datos habituales del hotel.

## Importar en Postman

1. Importa `ReservaHotel_Final.postman_collection.json`.
2. Importa `ReservaHotel_Local.postman_environment.example.json`.
3. Selecciona el entorno y completa localmente `adminUsername` y `adminPassword`.
   `baseUrl` es la dirección del servidor sin `/api/v1`, por ejemplo
   `http://localhost:8080`.
4. Ejecuta la colección completa con **Run collection**, respetando el orden.
   El login guarda los JWT y los ids como variables locales de esa ejecución.
5. Revisa los resultados de las pruebas. La colección crea su propio recepcionista
   y genera contraseñas de prueba; no necesitas conocer la contraseña de otro usuario.

El ejemplo de entorno se publica con las credenciales vacías. Conserva los valores
reales en Postman o en un archivo local ignorado. Las peticiones sueltas que usan
ids o tokens requieren preparar antes esos valores; la ejecución completa los
resuelve automáticamente.

## Ejecutar con Newman

Desde la raíz del repositorio, copia el entorno a una ubicación ignorada y completa
sus credenciales locales:

```powershell
New-Item -ItemType Directory -Force frontend-reserva-hotel/.angular | Out-Null
Copy-Item -LiteralPath docs/postman/ReservaHotel_Local.postman_environment.example.json -Destination frontend-reserva-hotel/.angular/ReservaHotel_Local.postman_environment.json
```

Luego ejecuta:

```powershell
npx.cmd --yes newman run docs/postman/ReservaHotel_Final.postman_collection.json -e frontend-reserva-hotel/.angular/ReservaHotel_Local.postman_environment.json
```

Para cambiar de servidor añade `--env-var baseUrl=http://localhost:8081`.
Las colecciones específicas usan el mismo entorno:

```powershell
npx.cmd --yes newman run docs/postman/ReservaHotel_TipoHabitacion.postman_collection.json -e frontend-reserva-hotel/.angular/ReservaHotel_Local.postman_environment.json
npx.cmd --yes newman run docs/postman/ReservaHotel_Habitacion_AOP.postman_collection.json -e frontend-reserva-hotel/.angular/ReservaHotel_Local.postman_environment.json
npx.cmd --yes newman run docs/postman/ReservaHotel_Usuario_Login.postman_collection.json -e frontend-reserva-hotel/.angular/ReservaHotel_Local.postman_environment.json
```

## Permisos comprobados — actividad #28

| Operación | ADMIN | RECEPCIONISTA |
| --- | --- | --- |
| Login y GET health | Público | Público |
| Consultar, crear y editar tipos | Sí | Sí |
| Eliminar tipos | Sí | No: 403 |
| Consultar, crear y editar habitaciones | Sí | Sí |
| Eliminar habitaciones | Sí | No: 403 |
| Usuarios: todas las operaciones | Sí | No: 403 |
| Huéspedes y reservas | Sí | Sí |

Las rutas del negocio requieren JWT. Sin token, con token inválido o expirado
devuelven 401. Las peticiones CORS previas de Angular funcionan sin token.
En Tipos y Habitaciones, “Eliminar” se muestra solo a ADMIN; el backend aplica
la restricción incluso si se envía DELETE directamente.

## Inventario de endpoints

Se contrastaron los controladores Java con la colección: 27 combinaciones de
método y ruta cubiertas. Los parámetros de búsqueda no crean endpoints adicionales.

| Método | Ruta | Resultado correcto |
| --- | --- | --- |
| GET | `/api/v1/health` | 200, estado público |
| POST | `/api/v1/auth/login` | 200, JWT y rol |
| GET | `/api/v1/usuario` | 200, listado sin passwords |
| GET | `/api/v1/usuario/{id}` | 200, usuario |
| POST | `/api/v1/usuario` | 201, creado |
| PUT | `/api/v1/usuario/{id}` | 200, actualizado |
| PATCH | `/api/v1/usuario/{id}` | 200, activar/desactivar |
| DELETE | `/api/v1/usuario/{id}` | 200, eliminado |
| GET | `/api/v1/tipo-habitacion` | 200, listado |
| GET | `/api/v1/tipo-habitacion/{id}` | 200, tipo |
| POST | `/api/v1/tipo-habitacion` | 201, creado |
| PUT | `/api/v1/tipo-habitacion/{id}` | 200, actualizado |
| DELETE | `/api/v1/tipo-habitacion/{id}` | 200, eliminado |
| GET | `/api/v1/habitacion` | 200, listado con tipo |
| GET | `/api/v1/habitacion/{id}` | 200, habitación |
| POST | `/api/v1/habitacion` | 201, creada |
| PUT | `/api/v1/habitacion/{id}` | 200, actualizada |
| DELETE | `/api/v1/habitacion/{id}` | 200, eliminada |
| GET | `/api/v1/huesped` | 200, listado |
| GET | `/api/v1/huesped/{id}` | 200, huésped |
| POST | `/api/v1/huesped` | 201, creado |
| PUT | `/api/v1/huesped/{id}` | 200, actualizado |
| DELETE | `/api/v1/huesped/{id}` | 200, eliminado |
| GET | `/api/v1/reserva` | 200, listado; admite `?huespedId={id}` |
| GET | `/api/v1/reserva/{id}` | 200, reserva con detalle |
| POST | `/api/v1/reserva` | 201, creada con totales |
| PATCH | `/api/v1/reserva/{id}/cancelar` | 200, cancelada |

Los datos inválidos devuelven 400; un recurso inexistente devuelve 404; los
duplicados y reglas de negocio devuelven 409. En las operaciones protegidas,
la autenticación y el rol se comprueban antes de procesar el recurso.

## Contratos de Tipos y Habitaciones

POST y PUT de tipos:

```json
{
  "nombre": "Doble",
  "descripcion": "Habitación confortable para dos personas",
  "capacidad": 2
}
```

Nombre obligatorio, hasta 60 caracteres y único sin distinguir mayúsculas.
Descripción entre 15 y 200 caracteres; capacidad mayor que cero.
No se elimina un tipo que tenga habitaciones.

POST y PUT de habitaciones; usa un id real en `tipoHabitacionId`:

```json
{
  "numero": "101",
  "piso": 0,
  "precioNoche": 45.50,
  "estado": "DISPONIBLE",
  "tipoHabitacionId": 1
}
```

Número obligatorio y único, de hasta 20 caracteres. Piso obligatorio no negativo:
0 es planta baja. Precio por noche de al menos 0.01, hasta 8 enteros y 2 decimales.
Estado `DISPONIBLE` o `MANTENIMIENTO`. El tipo debe existir.
La respuesta incluye nombre e id del tipo y fechas de auditoría.

El precio pertenece a cada habitación. “Disponible” es el estado operativo;
reservas verifica también que las fechas no se crucen.

## Reservas y datos de prueba

La colección genera fechas futuras. Comprueba tres noches a 60.50: subtotal
181.50, IVA del proyecto 27.23 y total 208.73. También verifica fechas contiguas,
rechazo de cruces y mantenimiento, cancelación y nueva reserva en fechas liberadas.

Al terminar elimina únicamente sus usuarios y registros sin historial. Las
reservas creadas quedan canceladas y conservan la habitación A, su tipo A y el
huésped A: no existe un endpoint DELETE de reservas y las claves foráneas protegen
ese historial. La última petición informa sus ids y el sufijo de la ejecución.
Las colecciones específicas de Tipos, Habitaciones y Usuario limpian sus propios
registros al finalizar.

## Aspectos AOP

`TimeAspect` registra la duración de los métodos públicos de `TipoHabitacionService`,
incluidas las operaciones que fallan. `AuditoriaAspect` registra crear, actualizar y
eliminar habitaciones, con usuario autenticado, operación, id y estado EXITO/ERROR.
La fecha la incorpora el log. El éxito se registra después de la transacción.

```text
Tiempo TipoHabitacionService.listar: 3 ms
Auditoria habitacion: usuario=admin operacion=crear habitacionId=7 estado=EXITO
```

## Errores registrados y correcciones

| Issue | Error reproducido | Corrección y regresión |
| --- | --- | --- |
| [#56](https://github.com/pjcarriel/Proyecto_ReservaHotel/issues/56) | Sin token se consultaba el negocio y RECEPCIONISTA eliminaba tipos/habitaciones | Reglas de SecurityConfig; respuestas 401/403 y CRUD permitido para ambos roles |
| [#57](https://github.com/pjcarriel/Proyecto_ReservaHotel/issues/57) | Las dos tablas ofrecían eliminar al recepcionista | Visibilidad y manejadores limitados a ADMIN; pruebas de componentes y Chrome |
| [#58](https://github.com/pjcarriel/Proyecto_ReservaHotel/issues/58) | Bearer vacío lanzaba IllegalArgumentException | Se trata como token inválido y responde 401; prueba HTTP con JWT |

## Verificación del 28 de noviembre de 2026

- Backend: `mvnw.cmd package`, 105 pruebas Java correctas, incluidas 32 de seguridad.
- Frontend: compilación de producción y 68 pruebas Angular correctas.
- Chrome: 14 comprobaciones con login real ADMIN/RECEPCIONISTA y 32 peticiones
  del navegador a Tipos/Habitaciones, sin errores JavaScript.
- Cobertura: los 27 endpoints de los controladores están incluidos en la colección final.

| Colección | Solicitudes | Comprobaciones | Fallos |
| --- | --- | --- | --- |
| Final | 89 | 195 | 0 |
| TipoHabitacion | 27 | 72 | 0 |
| Habitacion/AOP | 38 | 97 | 0 |
| Usuario/Login | 13 | 13 | 0 |
| Total | 167 | 377 | 0 |

Se utilizó una base MySQL temporal independiente y usuarios ficticios. La base
temporal y los servidores usados para comprobar las pantallas se retiraron al
terminar; la configuración personal de MySQL se conserva fuera de los commits.

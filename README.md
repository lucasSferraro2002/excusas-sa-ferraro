# Excusas S.A. – API REST (Parcial 2)

Spring Boot 4.1 · Java 17 · JPA · MySQL (aplicación) / H2 (tests)

## Ejecutar
```
mvn spring-boot:run                                  # MySQL (localhost:3306, schema "excusas" se crea solo)
mvn spring-boot:run -Dspring-boot.run.profiles=h2    # H2 en memoria, sin instalar nada (consola: /h2-console)
mvn test                                             # tests contra H2
```
MySQL se configura con las variables `DB_URL`, `DB_USER` y `DB_PASSWORD` (por defecto `root` sin clave).

`Main` (Swing) sigue siendo la versión de escritorio del Parcial 1.

## Endpoints
| Método | Ruta | Respuesta |
|---|---|---|
| GET | /empleados | 200 |
| POST | /empleados | 201 · 400 · 409 (legajo repetido) |
| POST | /excusas `{legajo, motivo, descripcion?}` | 201 · 400 (motivo inexistente) · 404 (legajo) |
| GET | /excusas?fechaDesde&fechaHasta&motivo&encargado | 200 · 400 |
| GET | /excusas/{legajo} | 200 · 404 |
| GET | /excusas/busqueda?legajo&fechaDesde&fechaHasta | 200 · 400 |
| GET | /excusas/rechazadas | 200 |
| DELETE | /excusas/eliminar?fechaLimite=yyyy-MM-dd | 200 `{excusasEliminadas}` · 400 (sin fecha o fecha futura) |
| GET | /prontuarios | 200 |
| GET | /encargados | 200 (orden, modo, motivos que atiende) |
| POST | /encargados `{nombre,email,legajo,cargo,motivos[],posicion?}` | 201 · 400 · 409 |
| PUT | /encargados/modo `{legajo, modo}` | 200 · 400 · 404 |

Fechas en formato ISO (`2026-11-28`). Errores: `{timestamp, status, error, mensaje, detalles[]}`.

## Decisiones
- `encargado` (filtro de GET /excusas) es el **legajo** del encargado que aceptó la excusa.
- `DELETE /excusas/eliminar` borra las excusas **anteriores** a `fechaLimite` (y sus prontuarios).
- Un encargado nuevo (POST) se inserta **antes del CEO** salvo que se indique `posicion` (1 = primero).
- Cambiar el modo fija la cantidad de excusas del encargado en el valor de la política (Productivo 0, Normal 5, Vago 11), así el modo no se pisa solo al procesar la próxima excusa.
- La línea de encargados vive en memoria (no se persiste); se persisten empleados, excusas y prontuarios.

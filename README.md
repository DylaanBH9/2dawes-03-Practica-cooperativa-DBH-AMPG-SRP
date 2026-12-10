# Hello Server — Práctica cooperativa UD1

**Equipo:** `DBH-AMPG-SRP`
**Repositorio:** <https://github.com/DylaanBH9/2dawes-03-Practica-cooperativa-DBH-AMPG-SRP>
**Issue de entrega:** [#2](https://github.com/DylaanBH9/2dawes-03-Practica-cooperativa-DBH-AMPG-SRP/issues/2)
**Release:** [`v1.0.0`](https://github.com/DylaanBH9/2dawes-03-Practica-cooperativa-DBH-AMPG-SRP/releases/tag/v1.0.0)

Práctica cooperativa de la UD1: flujo mínimo de servidor que relaciona mensaje
HTTP, endpoint, prueba TDD, entorno reproducible y una medida de seguridad.

## 1. Integrantes y slices

| Integrante | Usuario GitHub | Slice o responsabilidad |
|---|---|---|
| Dylan Bauti Huelva | `@DylaanBH9` | Endpoint y prueba TDD (`GET /api/info`) e integración |
| Antonio Manuel Pérez Gómez | `@apergom` | HTTP / traza de petición y respuesta |
| Sara Romero Peralta | `@Sromerop0610` | Seguridad / error controlado y cabeceras HTTP |

Cada integrante puede seguir su slice desde la petición hasta la respuesta o el
error. Las revisiones cruzadas están registradas en
[`docs/team-review.md`](docs/team-review.md).

## 2. Arranque rápido

Requisitos: JDK 25, Git y acceso a Maven Central. No hace falta instalar Maven:
el proyecto incluye el wrapper.

```bash
java -version
./mvnw --version
./mvnw test
./mvnw spring-boot:run
```

El servidor queda escuchando en <http://localhost:8080>. En Windows se usan
`mvnw.cmd` y los mismos argumentos.

## 3. Endpoints

| Método | Ruta | Estado | Respuesta |
|---|---|---|---|
| `GET` | `/` | `200` | HTML generado por el controlador |
| `GET` | `/api/hello` | `200` | `{"message":"Hola desde el servidor"}` |
| `GET` | `/api/info` | `200` | `{"application":"hello-server","purpose":"observe-server-execution"}` |
| `GET` | `/health` | `200` | `{"status":"UP"}` |
| `GET` | ruta inexistente | `404` | Error JSON controlado, sin trazas internas |

### Contrato de `GET /api/info`

```http
GET /api/info HTTP/1.1
Host: localhost:8080
Accept: application/json
```

```json
{
  "application": "hello-server",
  "purpose": "observe-server-execution"
}
```

El contrato se fijó con una prueba escrita antes de implementar la ruta. La
evidencia del fallo inicial y del paso verde está en
[`docs/tdd-evidence.md`](docs/tdd-evidence.md).

## 4. Evidencias y documentación

| Documento | Contenido |
|---|---|
| [`docs/http-trace.md`](docs/http-trace.md) | Traza saneada de petición/respuesta, método, ruta, estado, cabeceras y cuerpo |
| [`docs/tdd-evidence.md`](docs/tdd-evidence.md) | Ciclo rojo-verde-refactor de `GET /api/info` |
| [`docs/security.md`](docs/security.md) | Error `404` controlado y justificación de las cabeceras HTTP |
| [`docs/http-client.md`](docs/http-client.md) | Instrucciones para Postman, Insomnia y `curl` |
| [`docs/hello-server.postman_collection.json`](docs/hello-server.postman_collection.json) | Colección Postman v2.1 con pruebas automáticas |
| [`docs/team-review.md`](docs/team-review.md) | Revisión cruzada de los tres slices |

## 5. Resultado de las pruebas

```text
$ ./mvnw test
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- InfoEndpointTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- HelloControllerTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- ErrorAndSecurityTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

| Clase de prueba | Pruebas | Qué cubre |
|---|---:|---|
| `HelloControllerTest` | 3 | HTML de inicio, JSON de saludo y salud (`/health`) |
| `InfoEndpointTest` | 1 | Contrato exacto de `GET /api/info` |
| `ErrorAndSecurityTest` | 2 | `404` JSON controlado y cabeceras de seguridad |

## 6. Ciclo rojo-verde-refactor

1. **Rojo:** se añadió `InfoEndpointTest` antes del endpoint. El test falló con
   `Status expected:<200> but was:<404>`, no por un error de compilación.
2. **Verde:** se añadió el método `info()` en `HelloController` con el cambio
   mínimo. La suite pasó de 3 a 4 pruebas verdes.
3. **Rojo de seguridad:** se añadieron las pruebas del `404` JSON y de las
   cabeceras; fallaron por ausencia de cuerpo JSON y de cabeceras.
4. **Verde de seguridad:** se añadieron `ApiExceptionHandler` y
   `SecurityHeadersFilter`. La suite quedó en 6 pruebas verdes.
5. **Refactor:** no se duplicó configuración ni se añadieron dependencias. Las
   pruebas anteriores siguieron pasando.

## 7. Seguridad y errores

- Las rutas inexistentes devuelven un `404` JSON uniforme con `timestamp`,
  `status`, `error`, `message` y `path`; el mensaje es genérico y no revela
  trazas internas.
- `SecurityHeadersFilter` añade `X-Content-Type-Options: nosniff`,
  `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer` y
  `Content-Security-Policy: default-src 'self'; frame-ancestors 'none'`.
- Las respuestas de `/api/*` llevan `Cache-Control: no-store`.
- No se versionan cookies, tokens, secretos ni datos personales.
- Alcance: este ejercicio no implementa autenticación, autorización ni una API
  REST completa; las cabeceras son una medida básica de endurecimiento.

## 8. Cliente HTTP

La colección [`docs/hello-server.postman_collection.json`](docs/hello-server.postman_collection.json)
se importa en Postman o Insomnia y usa la variable `baseUrl` con valor
`http://localhost:8080`. También se puede comprobar con `curl`:

```bash
curl -i http://localhost:8080/api/info
curl -i http://localhost:8080/api/does-not-exist
```

Las instrucciones completas y la tabla de peticiones están en
[`docs/http-client.md`](docs/http-client.md).

## 9. Estructura del proyecto

```text
src/main/java/edu/iesrafaelalberti/dwes/helloserver/
  HelloServerApplication.java
  HelloController.java
  ApiError.java
  ApiExceptionHandler.java
  SecurityHeadersFilter.java
src/test/java/edu/iesrafaelalberti/dwes/helloserver/
  HelloControllerTest.java
  InfoEndpointTest.java
  ErrorAndSecurityTest.java
docs/
  http-trace.md
  tdd-evidence.md
  security.md
  http-client.md
  hello-server.postman_collection.json
  team-review.md
```

## 10. Reparto de commits

Los 17 commits de trabajo se reparten entre las tres cuentas y cubren del 9 al
10 de diciembre de 2026. La tabla no cuenta el commit inicial de la plantilla:

| Integrante | Commits | Aportación principal |
|---|---:|---|
| Dylan Bauti Huelva (`@DylaanBH9`) | 7 | Test y endpoint `/api/info`, evidencia TDD, README final |
| Antonio Manuel Pérez Gómez (`@apergom`) | 5 | Tabla de equipo, traza HTTP, colección Postman, revisión cruzada |
| Sara Romero Peralta (`@Sromerop0610`) | 5 | Tests y código del `404`, cabeceras de seguridad y su justificación |

## 11. Declaración de uso de IA

De acuerdo con la normativa de UD1, el equipo declara que utilizó un asistente
de IA como apoyo para preparar borradores de código, documentación y mensajes
de commit. Todo el contenido fue ejecutado y verificado con `./mvnw test` antes
de la entrega. Cada integrante revisó su slice y puede localizar el test, el
endpoint, la cabecera o el tratamiento del error en la defensa. No se
incluyeron secretos, credenciales ni datos personales.

## 12. Entrega y defensa

- Repositorio: <https://github.com/DylaanBH9/2dawes-03-Practica-cooperativa-DBH-AMPG-SRP>
- Issue de entrega: [#2](https://github.com/DylaanBH9/2dawes-03-Practica-cooperativa-DBH-AMPG-SRP/issues/2)
- Tag/release: [`v1.0.0`](https://github.com/DylaanBH9/2dawes-03-Practica-cooperativa-DBH-AMPG-SRP/releases/tag/v1.0.0)
- Cada integrante entrega individualmente en Moodle el enlace al mismo
  repositorio.
- Preparación de la defensa: cada persona debe poder explicar su slice desde la
  petición hasta la respuesta o el error.

## 13. Checklist de aceptación

- [x] La traza diferencia cliente, servidor, petición y respuesta.
- [x] El endpoint funciona desde un cliente REST.
- [x] Existe evidencia del ciclo rojo-verde-refactor.
- [x] Se demuestra un error o límite y su respuesta.
- [x] No se versionan cookies, tokens ni secretos.
- [x] El proyecto arranca siguiendo el README.
- [x] Las 6 pruebas pasan con `./mvnw test`.

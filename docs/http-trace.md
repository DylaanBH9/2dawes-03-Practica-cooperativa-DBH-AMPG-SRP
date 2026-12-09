# Traza HTTP — petición y respuesta

Responsable: Antonio Manuel Pérez Gómez (`@apergom`).

## Participantes de la traza

| Elemento | Valor |
|---|---|
| Cliente | `curl 8.7.1` ejecutado en la terminal local |
| Servidor | Spring Boot 4.0.5 con Tomcat embebido |
| Destino | `localhost:8080` |
| Protocolo | HTTP/1.1 |

## 1. Petición y respuesta de `GET /api/info`

Comando reproducible (con el servidor arrancado en otra terminal):

```bash
./mvnw spring-boot:run
curl -v http://localhost:8080/api/info
```

Traza saneada:

```http
> GET /api/info HTTP/1.1
> Host: localhost:8080
> User-Agent: curl/8.7.1
> Accept: */*

< HTTP/1.1 200
< X-Content-Type-Options: nosniff
< X-Frame-Options: DENY
< Referrer-Policy: no-referrer
< Content-Security-Policy: default-src 'self'; frame-ancestors 'none'
< Cache-Control: no-store
< Content-Type: application/json
< Content-Length: 67
< Date: Thu, 10 Dec 2026 08:36:31 GMT

{"purpose":"observe-server-execution","application":"hello-server"}
```

### Lectura de la traza

- **Método:** `GET`. El cliente solicita una representación sin modificar el
  recurso.
- **Ruta:** `/api/info`. Es el endpoint acordado para observar la ejecución del
  servidor.
- **Versión:** `HTTP/1.1`.
- **Cabeceras de petición:** `Host` identifica el destino; `User-Agent` describe
  el cliente; `Accept: */*` indica que acepta cualquier tipo de respuesta.
- **Estado:** `200 OK`. La petición se ha procesado correctamente.
- **Cabeceras de respuesta:** `Content-Type: application/json` declara el
  formato; `Content-Length: 67` indica el tamaño; las cabeceras de seguridad y
  `Cache-Control: no-store` se explican en [`security.md`](security.md).
- **Cuerpo:** objeto JSON con `application` y `purpose`, las dos claves del
  contrato.

## 2. Respuesta de un recurso que no existe

```bash
curl -v http://localhost:8080/api/does-not-exist
```

```http
> GET /api/does-not-exist HTTP/1.1
> Host: localhost:8080
> User-Agent: curl/8.7.1
> Accept: */*

< HTTP/1.1 404
< Content-Type: application/json
< Cache-Control: no-store
< Date: Thu, 10 Dec 2026 08:36:31 GMT

{"timestamp":"2026-12-10T08:36:31.556745Z","status":404,"error":"Not Found","message":"La ruta solicitada no existe","path":"/api/does-not-exist"}
```

El `404 Not Found` indica que el servidor no tiene un recurso para esa ruta.
La respuesta es JSON controlado y no incluye trazas internas.

## 3. Otros endpoints observados

| Método y ruta | Estado | `Content-Type` | Cuerpo |
|---|---|---|---|
| `GET /` | `200` | `text/html` | HTML generado por el controlador |
| `GET /api/hello` | `200` | `application/json` | `{"message":"Hola desde el servidor"}` |
| `GET /api/info` | `200` | `application/json` | `{"application":"hello-server","purpose":"observe-server-execution"}` |
| `GET /health` | `200` | `application/json` | `{"status":"UP"}` |
| `GET /api/does-not-exist` | `404` | `application/json` | Error controlado |

## 4. Saneamiento

En esta traza no se han enviado cookies, tokens ni cabecera `Authorization`.
Si en una captura futura apareciera alguno, se sustituiría por `<REDACTED>`
antes de versionarlo. Tampoco se incluyen rutas personales ni datos de alumnado.

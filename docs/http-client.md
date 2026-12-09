# Cliente HTTP para comprobar el servidor

Responsable: Antonio Manuel Pérez Gómez (`@apergom`).

## Postman

1. Arranca el servidor:

   ```bash
   ./mvnw spring-boot:run
   ```

2. En Postman: **Import → File** y selecciona
   [`hello-server.postman_collection.json`](hello-server.postman_collection.json).
3. La colección define la variable `baseUrl` con valor
   `http://localhost:8080`. Cámbiala si el servidor usa otro puerto.
4. Ejecuta las peticiones en orden. La colección incluye pruebas automáticas de
   estado, contrato JSON y cabeceras de seguridad.

## Insomnia

Insomnia puede importar la misma colección de Postman (formato v2.1). Si se
prefiere crear las peticiones a mano:

| Nombre | Método | URL |
|---|---|---|
| HTML de inicio | `GET` | `http://localhost:8080/` |
| JSON de saludo | `GET` | `http://localhost:8080/api/hello` |
| Contrato de información | `GET` | `http://localhost:8080/api/info` |
| Salud | `GET` | `http://localhost:8080/health` |
| Error controlado | `GET` | `http://localhost:8080/api/does-not-exist` |

## curl

```bash
./mvnw spring-boot:run
# En otra terminal:
curl -i http://localhost:8080/
curl -i http://localhost:8080/api/hello
curl -i http://localhost:8080/api/info
curl -i http://localhost:8080/health
curl -i http://localhost:8080/api/does-not-exist
```

## Qué comprobar

- `GET /api/info` devuelve `200` y el JSON con `application` y `purpose`.
- `GET /api/does-not-exist` devuelve `404` con el error JSON controlado.
- Las respuestas incluyen `X-Content-Type-Options: nosniff`,
  `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer` y
  `Content-Security-Policy`.
- Las rutas `/api/*` incluyen `Cache-Control: no-store`.

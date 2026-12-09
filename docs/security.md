# Slice de seguridad y error controlado

Responsable: Sara Romero Peralta (`@Sromerop0610`).

## 1. Error controlado: ruta inexistente

Antes del cambio, una ruta desconocida devolvía un `404` sin cuerpo JSON
estable. La prueba `ErrorAndSecurityTest.returnsControlledJsonWhenRouteDoesNotExist`
se escribió primero y falló con `Content type not set`; después se añadió
`ApiExceptionHandler`, que traduce `NoResourceFoundException` a un contrato
uniforme.

Petición:

```bash
curl -i http://localhost:8080/api/does-not-exist
```

Respuesta observada:

```http
HTTP/1.1 404
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: no-referrer
Content-Security-Policy: default-src 'self'; frame-ancestors 'none'
Cache-Control: no-store
Content-Type: application/json

{"timestamp":"2026-12-10T08:36:08.527894Z","status":404,"error":"Not Found","message":"La ruta solicitada no existe","path":"/api/does-not-exist"}
```

El mensaje es genérico y no revela rutas internas, trazas de pila ni detalles
de implementación.

## 2. Cabeceras HTTP añadidas

`SecurityHeadersFilter` aplica estas cabeceras a todas las respuestas:

| Cabecera | Valor | Motivo |
|---|---|---|
| `X-Content-Type-Options` | `nosniff` | Evita que el navegador adivine un tipo MIME distinto del declarado. |
| `X-Frame-Options` | `DENY` | Impide incrustar la aplicación en un `iframe` ajeno (clickjacking). |
| `Content-Security-Policy` | `default-src 'self'; frame-ancestors 'none'` | Restringe recursos al propio origen y refuerza la prohibición de frames. |
| `Referrer-Policy` | `no-referrer` | Evita filtrar la URL solicitada al salir hacia otro origen. |
| `Cache-Control` | `no-store` | Solo en `/api/*`: impide almacenar respuestas de la API en cachés intermedias. |

La prueba `addsSecurityHeadersToApiResponses` comprueba las cinco cabeceras
sobre `GET /api/info`.

## 3. Evidencia rojo-verde

```text
# Rojo: la cabecera todavía no existe
[ERROR] ErrorAndSecurityTest.addsSecurityHeadersToApiResponses:37
Response header 'X-Content-Type-Options' expected:<nosniff> but was:<null>

# Verde: tras añadir el filtro
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- ErrorAndSecurityTest
[INFO] BUILD SUCCESS
```

## 4. Alcance y límites

Este slice no implementa autenticación, autorización ni una API REST completa.
Las cabeceras son una medida de endurecimiento básica y el `404` controlado
demuestra un límite observable del servidor. No se guardan cookies, tokens ni
secretos en el repositorio.

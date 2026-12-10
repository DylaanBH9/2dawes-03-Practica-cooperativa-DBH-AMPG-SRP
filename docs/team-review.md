# Revisión cruzada de slices

Cada slice ha sido revisado por otra persona del equipo antes de integrarlo en
`main`. Las revisiones se apoyan en los commits y en la ejecución de las pruebas.

| Revisor | Slice revisado | Responsable | Resultado |
|---|---|---|---|
| Antonio Manuel Pérez Gómez (`@apergom`) | Endpoint y TDD | Dylan Bauti Huelva (`@DylaanBH9`) | Aprobado |
| Sara Romero Peralta (`@Sromerop0610`) | HTTP / traza | Antonio Manuel Pérez Gómez (`@apergom`) | Aprobado con una mejora aplicada |
| Dylan Bauti Huelva (`@DylaanBH9`) | Seguridad / error | Sara Romero Peralta (`@Sromerop0610`) | Aprobado |

## Detalle

### Endpoint y TDD — revisado por Antonio

- Commits revisados: `40ab5f7`, `0584166`, `25c849b`, `c6439e0`.
- Se comprobó que `InfoEndpointTest` se añadió antes que el método `info()` y
  que el primer fallo fue `Status expected:<200> but was:<404>`, no un error de
  compilación.
- Se verificó que el JSON devuelve exactamente `application=hello-server` y
  `purpose=observe-server-execution`.
- Resultado: sin cambios solicitados.

### HTTP / traza — revisado por Sara

- Commits revisados: `d6af3bc`, `ea95981`.
- Se comprobó que la traza distingue cliente, servidor, petición y respuesta,
  y que explica método, ruta, estado, cabeceras y cuerpo.
- Se revisó que no hubiera cookies, tokens ni `Authorization`; la traza está
  saneada.
- Mejora aplicada: añadir la tabla de estados y la distinción explícita entre
  cliente y servidor.

### Seguridad / error — revisado por Dylan

- Commits revisados: `8df2989`, `a64cda7`, `dc2cc95`, `aca5c98`, `128ec75`.
- Se comprobó el `404` JSON controlado y que el mensaje no revela trazas
  internas.
- Se verificaron las cinco cabeceras sobre `GET /api/info` y el alcance
  limitado del filtro (`Cache-Control: no-store` solo en `/api/*`).
- Resultado: sin cambios solicitados.

## Acuerdos del equipo

- No se versionan cookies, tokens, secretos ni datos personales.
- Las pruebas se ejecutan con `./mvnw test` antes de integrar.
- Cada integrante puede localizar y explicar su test, endpoint, cabecera y
  tratamiento del error para la defensa.

# Evidencia del ciclo rojo-verde — `GET /api/info`

## Paso rojo: la prueba se escribe antes que la ruta

La prueba `InfoEndpointTest.servesInfoContractAsJson` se añadió antes de
modificar `HelloController`. Se ejecutó solo ese test:

```bash
./mvnw -Dtest=InfoEndpointTest test
```

El fallo es de comportamiento (la ruta devuelve `404`), no de compilación:

```text
[ERROR] InfoEndpointTest.servesInfoContractAsJson -- Time elapsed: 0.210 s <<< FAILURE!
java.lang.AssertionError: Status expected:<200> but was:<404>
    at org.springframework.test.web.servlet.result.StatusResultMatchers...
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[ERROR] BUILD FAILURE
```

Esto demuestra que el test describe el contrato pendiente y que la aplicación
compila; lo que falta es el endpoint.

## Paso verde: cambio mínimo y suite completa

Se añadió únicamente el método `info()` en `HelloController`, devolviendo las
dos claves del contrato. Después se ejecutó toda la suite:

```bash
./mvnw test
```

Resultado: `4` pruebas, `0` fallos.

```text
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- InfoEndpointTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- HelloControllerTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Refactor

El cambio se mantuvo en el controlador existente, sin duplicar configuración ni
introducir dependencias nuevas. Las pruebas de HTML, JSON y salud siguen
pasando, por lo que el contrato anterior no se ha roto.


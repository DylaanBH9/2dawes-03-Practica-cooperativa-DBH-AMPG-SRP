package edu.iesrafaelalberti.dwes.helloserver;

import java.time.Instant;

/**
 * Cuerpo de error uniforme para las respuestas de la API.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path) {
}

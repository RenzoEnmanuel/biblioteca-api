package pe.edu.idatrepository.biblioteca.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** Manejo centralizado de errores: todas las respuestas de error son JSON con el campo "error". */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** 404: recurso no encontrado. */
    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<Map<String, Object>> noEncontrado(NoSuchElementException e) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** 400: dato inválido. */
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, Object>> datoInvalido(IllegalArgumentException e) {
        return respuesta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** 409: conflicto con el estado actual (ISBN duplicado, sin ejemplares, préstamo ya devuelto...). */
    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<Map<String, Object>> conflicto(IllegalStateException e) {
        return respuesta(HttpStatus.CONFLICT, e.getMessage());
    }

    /** 400: fallan las validaciones (@Valid) del cuerpo de la solicitud. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException e) {
        List<String> detalles = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest().body(Map.of("error", "Datos inválidos", "detalles", detalles));
    }

    /** 400: el cuerpo de la solicitud no es un JSON válido. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException e) {
        return respuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es un JSON válido");
    }

    /** 401: credenciales incorrectas en el login. */
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<Map<String, Object>> noAutenticado(AuthenticationException e) {
        return respuesta(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
    }

    /** 403: el usuario está autenticado pero su rol no permite la operación. */
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Map<String, Object>> accesoDenegado(AccessDeniedException e) {
        return respuesta(HttpStatus.FORBIDDEN, "No tiene permisos para realizar esta operación");
    }

    private ResponseEntity<Map<String, Object>> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje == null ? estado.getReasonPhrase() : mensaje));
    }
}

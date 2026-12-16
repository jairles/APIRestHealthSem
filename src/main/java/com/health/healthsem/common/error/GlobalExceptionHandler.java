package com.health.healthsem.common.error;

import java.util.List;
import java.util.Map;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import jakarta.validation.ConstraintViolationException;

/**
 * Traduce las excepciones de negocio y de validacion al formato estandar
 * de error RFC 9457 (ProblemDetail), que es lo que esperan los clientes
 * que consumen el API.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Recurso no encontrado");
        return problem;
    }

    /** Errores de validacion del cuerpo de la peticion (@Valid @RequestBody). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleBodyValidation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "La peticion contiene campos invalidos");
        problem.setTitle("Validacion fallida");
        problem.setProperty("errors", errors);
        return problem;
    }

    /** Errores de validacion de parametros de la URL o query string. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleParameterValidation(HandlerMethodValidationException ex) {
        return validationProblem(ex.getAllErrors());
    }

    /** Errores de validacion lanzados fuera del ciclo de vida de un controlador. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "La peticion contiene parametros invalidos");
        problem.setTitle("Validacion fallida");
        problem.setProperty("errors", errors);
        return problem;
    }

    private ProblemDetail validationProblem(List<? extends MessageSourceResolvable> resolvables) {
        List<String> errors = resolvables.stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "La peticion contiene parametros invalidos");
        problem.setTitle("Validacion fallida");
        problem.setProperty("errors", errors);
        return problem;
    }

    private Map<String, String> toFieldError(FieldError fieldError) {
        return Map.of(
                "field", fieldError.getField(),
                "message", String.valueOf(fieldError.getDefaultMessage())
        );
    }
}

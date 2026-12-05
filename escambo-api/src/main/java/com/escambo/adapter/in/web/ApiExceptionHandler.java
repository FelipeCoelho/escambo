package com.escambo.adapter.in.web;

import com.escambo.domain.shared.AuthenticationFailedException;
import com.escambo.domain.shared.BusinessRuleException;
import com.escambo.domain.shared.ConflictException;
import com.escambo.domain.shared.DomainException;
import com.escambo.domain.shared.ForbiddenOperationException;
import com.escambo.domain.shared.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Traduz exceções em status HTTP; nunca expõe stack trace. */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DomainException.class)
    ResponseEntity<ApiError> handleDomain(DomainException exception) {
        var status = switch (exception) {
            case ResourceNotFoundException notFound -> HttpStatus.NOT_FOUND;
            case BusinessRuleException rule -> HttpStatus.UNPROCESSABLE_CONTENT;
            case ConflictException conflict -> HttpStatus.CONFLICT;
            case ForbiddenOperationException forbidden -> HttpStatus.FORBIDDEN;
            case AuthenticationFailedException authentication -> HttpStatus.UNAUTHORIZED;
            default -> HttpStatus.BAD_REQUEST;
        };
        return build(status, exception.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        var fields = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiError.FieldIssue(error.getField(), error.getDefaultMessage()))
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Dados inválidos", fields);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ApiError> handleUnreadable(Exception exception) {
        return build(HttpStatus.BAD_REQUEST, "Requisição malformada", List.of());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ApiError> handleConcurrentUpdate(OptimisticLockingFailureException exception) {
        return build(HttpStatus.CONFLICT, "A troca foi alterada por outra operação; tente novamente", List.of());
    }

    /** Exceções do próprio Spring MVC (404 de rota, 405, 415...) mantêm o status correto. */
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> handleUnexpected(Exception exception) {
        return Optional.of(exception)
                .filter(ErrorResponse.class::isInstance)
                .map(ErrorResponse.class::cast)
                .map(springError -> HttpStatus.valueOf(springError.getStatusCode().value()))
                .map(status -> build(status, status.getReasonPhrase(), List.<ApiError.FieldIssue>of()))
                .orElseGet(() -> {
                    log.error("Erro inesperado: {}", exception.getClass().getName(), exception);
                    return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", List.of());
                });
    }

    private static ResponseEntity<ApiError> build(HttpStatus status, String message, List<ApiError.FieldIssue> fields) {
        return ResponseEntity.status(status)
                .body(new ApiError(status.value(), status.getReasonPhrase(), message, Instant.now(), fields));
    }
}

package br.com.sisa.infrastructure.config.exceptions;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.com.sisa.domain.account.WeakPasswordException;
import br.com.sisa.domain.account.WrongPasswordException;
import br.com.sisa.domain.clinic.InvalidCnesException;
import br.com.sisa.domain.clinic.InvalidCnpjException;
import br.com.sisa.domain.exception.ConflictException;
import br.com.sisa.domain.exception.ResourceNotFoundException;
import br.com.sisa.domain.patient.InvalidCpfException;
import br.com.sisa.domain.reception.DuplicateCallCodeException;
import br.com.sisa.domain.reception.TicketLimitReachedException;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.of(HttpStatus.NOT_FOUND.value(), "Not found", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateCallCodeException.class)
    ResponseEntity<ApiErrorResponse> handleDuplicateCallCode(DuplicateCallCodeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.of(HttpStatus.CONFLICT.value(), "Conflict", ex.getMessage()));
    }

    @ExceptionHandler(TicketLimitReachedException.class)
    ResponseEntity<ApiErrorResponse> handleTicketLimitReached(TicketLimitReachedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.of(HttpStatus.CONFLICT.value(), "Conflict", ex.getMessage()));
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ApiErrorResponse> handleConflict(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.of(HttpStatus.CONFLICT.value(), "Conflict", ex.getMessage()));
    }

    @ExceptionHandler({WeakPasswordException.class, WrongPasswordException.class})
    ResponseEntity<ApiErrorResponse> handleInvalidPassword(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "Invalid data", ex.getMessage()));
    }

    @ExceptionHandler({InvalidCpfException.class, InvalidCnpjException.class, InvalidCnesException.class})
    ResponseEntity<ApiErrorResponse> handleInvalidDocument(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "Invalid data", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "Invalid data",
                        "One or more fields are invalid", details));
    }
}

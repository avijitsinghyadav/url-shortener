package com.paytm.url_shortener.exception;

import com.paytm.url_shortener.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

   @ExceptionHandler(AliasAlreadyExistsException.class)
public ResponseEntity<ErrorResponse> handleAliasAlreadyExists(
        AliasAlreadyExistsException ex) {

    return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage()));
}

   @ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ErrorResponse> handleResourceNotFound(
        ResourceNotFoundException ex) {

    return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage()));
}

    @ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<ErrorResponse> handleIllegalArgument(
        IllegalArgumentException ex) {

    return ResponseEntity.badRequest()
            .body(buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage()));
}

    @ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ErrorResponse> handleValidationException(
        MethodArgumentNotValidException ex) {

    String message = ex.getBindingResult()
            .getFieldError()
            .getDefaultMessage();

    return ResponseEntity.badRequest()
            .body(buildErrorResponse(HttpStatus.BAD_REQUEST, message));
}

   @ExceptionHandler(Exception.class)
public ResponseEntity<ErrorResponse> handleGenericException(
        Exception ex) {

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(buildErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Something went wrong. Please try again later."
            ));
}

    private ErrorResponse buildErrorResponse(HttpStatus status, String message) {
    return new ErrorResponse(
            LocalDateTime.now(),
            status.value(),
            status.getReasonPhrase(),
            message
    );
}
}
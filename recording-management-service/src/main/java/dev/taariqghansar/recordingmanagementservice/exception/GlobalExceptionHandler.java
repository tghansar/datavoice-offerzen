package dev.taariqghansar.recordingmanagementservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> generalExceptionHandler(Exception e, HttpServletRequest request) {

        ApiError apiError = ApiError.builder()
                .message(e.getMessage())
                .path(request.getRequestURI())
                .timestamp(OffsetDateTime.now())
                .build();

        log.error(e.getMessage(), e);
        return new ResponseEntity<>(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(RecordingNotFoundException.class)
    ResponseEntity<ApiError> productNotFoundExceptionHandler(
            RecordingNotFoundException e, HttpServletRequest request) {

        ApiError apiError = ApiError.builder()
                .message(e.getMessage())
                .path(request.getRequestURI())
                .timestamp(OffsetDateTime.now())
                .build();

        log.error(e.getMessage());
        return new ResponseEntity<>(apiError, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ApiError> responseStatusExceptionHandler(
            ResponseStatusException e, HttpServletRequest request) {
        ApiError apiError = ApiError.builder()
                .message(e.getReason())
                .path(request.getRequestURI())
                .timestamp(OffsetDateTime.now())
                .build();

        return new ResponseEntity<>(apiError, e.getStatusCode());
    }
}

package com.educonnect.campus.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * GESTIONNAIRE GLOBAL D'EXCEPTIONS
 *
 * Intercepte toutes les exceptions de l'application
 * et retourne des réponses JSON cohérentes.
 *
 * Format de réponse d'erreur:
 * {
 *   "timestamp": "2024-02-16T10:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Étudiant non trouvé avec l'ID: 123",
 *   "path": "/api/students/123"
 * }
 *
 * @author EduConnect Team
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Gère les erreurs de validation (@Valid, @NotBlank, etc.).
     * Retourne un map des champs en erreur.
     *
     * Exemple de réponse:
     * {
     *   "timestamp": "2024-02-16T10:30:00",
     *   "status": 400,
     *   "error": "Validation Failed",
     *   "errors": {
     *     "email": "L'email est obligatoire",
     *     "password": "Le mot de passe doit contenir au moins 8 caractères"
     *   }
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();

        // Parcourir toutes les erreurs de validation
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("errors", errors);

        log.warn("Erreur de validation: {}", errors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Gère les exceptions NotFoundException (404).
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFoundException(
            NotFoundException ex
    ) {
        Map<String, Object> response = buildErrorResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getMessage()
        );

        log.warn("Resource not found: {}", ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * Gère les exceptions BadRequestException (400).
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequestException(
            BadRequestException ex
    ) {
        Map<String, Object> response = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getMessage()
        );

        log.warn("Bad request: {}", ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Gère les exceptions ConflictException (409).
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> handleConflictException(
            ConflictException ex
    ) {
        Map<String, Object> response = buildErrorResponse(
                HttpStatus.CONFLICT,
                "Conflict",
                ex.getMessage()
        );

        log.warn("Conflict: {}", ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * Gère les exceptions d'authentification (401).
     */
    @ExceptionHandler({
            UnauthorizedException.class,
            BadCredentialsException.class,
            UsernameNotFoundException.class
    })
    public ResponseEntity<Map<String, Object>> handleUnauthorizedException(
            Exception ex
    ) {
        Map<String, Object> response = buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                "Identifiants invalides ou session expirée"
        );

        log.warn("Unauthorized access attempt: {}", ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Gère les exceptions ForbiddenException (403).
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, Object>> handleForbiddenException(
            ForbiddenException ex
    ) {
        Map<String, Object> response = buildErrorResponse(
                HttpStatus.FORBIDDEN,
                "Forbidden",
                ex.getMessage()
        );

        log.warn("Forbidden access: {}", ex.getMessage());

        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    /**
     * Gère toutes les autres exceptions non prévues (500).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex
    ) {
        Map<String, Object> response = buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Une erreur inattendue s'est produite"
        );

        // Log complet de l'erreur pour debug
        log.error("Unexpected error occurred", ex);

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Construit une réponse d'erreur standard.
     *
     * @param status  Code HTTP
     * @param error   Type d'erreur
     * @param message Message d'erreur
     * @return Map de la réponse
     */
    private Map<String, Object> buildErrorResponse(
            HttpStatus status,
            String error,
            String message
    ) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", error);
        response.put("message", message);
        return response;
    }
}
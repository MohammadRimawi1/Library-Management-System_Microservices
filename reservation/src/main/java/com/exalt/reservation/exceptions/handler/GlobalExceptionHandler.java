package com.exalt.reservation.exceptions.handler;

import com.exalt.reservation.exceptions.notfound.ItemNotFoundException;
import com.exalt.reservation.exceptions.unavailable.CatalogUnavailableException;
import com.exalt.reservation.exceptions.unavailable.ItemUnavailableException;
import com.exalt.reservation.exceptions.notfound.ReservationNotFoundException;
import com.exalt.reservation.util.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * a class representing the exception handling for common possible errors
 * @author Mohammad Rimawi
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * catches "not found" cases for reservations and catalog items
     * 404 status
     * @param e
     * @return
     */
    @ExceptionHandler({ReservationNotFoundException.class, ItemNotFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(RuntimeException e) {
        return ResponseEntity.status(404).body(ApiResponse.error(404, "Not Found", e.getMessage()));
    }

    /**
     * catches malformed input / invalid state cases
     * 400 status
     * @param e
     * @return
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(RuntimeException e) {
        return ResponseEntity.status(400).body(ApiResponse.error(400, "Bad Request", e.getMessage()));
    }

    /**
     * catches requests that are well-formed but conflict with the current state of a resource -
     * e.g. a copy that's already taken
     * 409 status
     * @param e
     * @return
     */
    @ExceptionHandler(ItemUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(ItemUnavailableException e) {
        return ResponseEntity.status(409).body(ApiResponse.error(409, "Conflict", e.getMessage()));
    }

    /**
     * catches a lost-update race on a Reservation document - two requests tried to modify
     * the same reservation at once, and this one lost
     * 409 status
     * @param e
     * @return
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> handleOptimisticLock(OptimisticLockingFailureException e) {
        return ResponseEntity.status(409).body(ApiResponse.error(409, "Conflict",
                "This reservation was just modified by someone else — please try again"));
    }

    /**
     * catches requests from an authenticated user who lacks permission for this action
     * 403 status
     * @param e
     * @return
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity.status(403).body(ApiResponse.error(403, "Forbidden", e.getMessage()));
    }

    /**
     * catches validation failures from @Valid on request DTOs
     * @param e
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(400).body(ApiResponse.error(400, "Bad Request", message));
    }

    /**
     * catches method argument fails type coercion
     * @param e
     * @return
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String message = "Invalid value '" + e.getValue() + "' for parameter '" + e.getName() + "'";
        return ResponseEntity.status(400).body(ApiResponse.error(400, "Bad Request", message));
    }

    /**
     * catches malformed/unparseable JSON request bodies
     * 400 status
     * @param e
     * @return
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleMalformedJson(HttpMessageNotReadableException e) {
        return ResponseEntity.status(400).body(ApiResponse.error(400, "Bad Request",
                "The request body is malformed or contains an invalid value"));
    }

    /**
     * catches a network-level failure reaching Catalog service (connection refused, timeout, DNS
     * failure, etc.) - this means an upstream dependency this service needs is unreachable,
     * which is a meaningfully different situation from a bug in this service's own code
     * 503 status
     * @param e
     * @return
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> handleCatalogUnreachable(ResourceAccessException e) {
        return ResponseEntity.status(503).body(ApiResponse.error(503, "Service Unavailable",
                "The catalog service is currently unreachable — please try again shortly"));
    }

    /**
     * catches an unexpected error response from Catalog service that this service doesn't
     * specifically handle elsewhere (anything other than 404, which CatalogClient already
     * converts to ItemNotFoundException) - this represents a bad response from an upstream
     * dependency, not a client error against this service
     * 502 status
     * @param e
     * @return
     */
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, Object>> handleCatalogError(RestClientResponseException e) {
        return ResponseEntity.status(502).body(ApiResponse.error(502, "Bad Gateway",
                "Received an unexpected response from the catalog service"));
    }

    /**
     * catches database-level integrity/schema violations. intentionally hides the raw MongoDB
     * error details from the client
     * 500 status
     * @param e
     * @return
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        return ResponseEntity.status(500).body(ApiResponse.error(500, "Internal Server Error",
                "A database error occurred while processing your request"));
    }

    /**
     * catch-all for anything unexpected
     * 500 status
     * @param e
     * @return
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception e) {
        return ResponseEntity.status(500).body(ApiResponse.error(500, "Internal Server Error", e.getMessage()));
    }

    /**
     * catches requests to a URL that doesn't match any known route at all
     * 404 status
     * @param e
     * @return
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResourceFound(NoResourceFoundException e) {
        return ResponseEntity.status(404).body(ApiResponse.error(404, "Not Found", "The requested resource does not exist"));
    }

    @ExceptionHandler(CatalogUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleCatalogUnavailable(CatalogUnavailableException e) {
        return ResponseEntity.status(503).body(ApiResponse.error(503, "Service Unavailable", e.getMessage()));
    }
}
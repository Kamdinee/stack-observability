package fr.iut_nc.service_gestion.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Gestionnaire global des exceptions REST pour le service de gestion des livres.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public record ApiError(
            LocalDateTime timestamp,
            int status,
            String error,
            String message,
            String path
    ) {
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ApiError> gererRessourceIntrouvable(
            RessourceIntrouvableException ex,
            HttpServletRequest request) {
        log.warn("Ressource introuvable : {}", ex.getMessage());
        return construireReponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(StockInsuffisantException.class)
    public ResponseEntity<ApiError> gererStockInsuffisant(
            StockInsuffisantException ex,
            HttpServletRequest request) {
        log.warn("Stock insuffisant : {}", ex.getMessage());
        return construireReponse(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DonneesInvalidesException.class)
    public ResponseEntity<ApiError> gererDonneesInvalides(
            DonneesInvalidesException ex,
            HttpServletRequest request) {
        return construireReponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> gererValidationBean(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return construireReponse(HttpStatus.BAD_REQUEST, message, request);
    }

    private static ResponseEntity<ApiError> construireReponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {
        ApiError body = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }
}

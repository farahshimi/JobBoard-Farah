package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            FeignException.NotFound e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Candidat ou offre introuvable"));
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<Map<String, String>> handleUnavailable(
            RetryableException e) {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Microservice indisponible"));
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, String>> handleDecode(
            DecodeException e) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("error", "Reponse du microservice invalide"));
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, String>> handleFeign(
            FeignException e) {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Erreur de communication"));
    }
}
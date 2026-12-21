package mr.fst.mesnotes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> champs = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            champs.put(err.getField(), err.getDefaultMessage());
        }
        ErreurReponse body = new ErreurReponse(
                "VALIDATION_ERROR",
                "Les données envoyées sont invalides.",
                champs
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurReponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        Map<String, String> champs = Map.of(ex.getName(), "Type invalide");
        ErreurReponse body = new ErreurReponse(
                "TYPE_MISMATCH",
                "Le paramètre '" + ex.getName() + "' a un type invalide.",
                champs
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErreurReponse> handleMissingParam(MissingServletRequestParameterException ex) {
        Map<String, String> champs = Map.of(ex.getParameterName(), "Paramètre obligatoire manquant");
        ErreurReponse body = new ErreurReponse(
                "MISSING_PARAMETER",
                "Le paramètre '" + ex.getParameterName() + "' est obligatoire.",
                champs
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurReponse> handleUnreadableJson(HttpMessageNotReadableException ex) {
        ErreurReponse body = new ErreurReponse(
                "MALFORMED_JSON",
                "Le corps de la requête JSON est mal formé ou illisible.",
                Map.of()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(DonneeInvalide.class)
    public ResponseEntity<ErreurReponse> handleDonneeInvalide(DonneeInvalide ex) {
        ErreurReponse body = new ErreurReponse(
                "DONNEE_INVALIDE",
                ex.getMessage(),
                Map.of()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErreurReponse> handleNotFound(NoSuchElementException ex) {
        ErreurReponse body = new ErreurReponse(
                "NOT_FOUND",
                "Ressource introuvable.",
                Map.of()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }
}

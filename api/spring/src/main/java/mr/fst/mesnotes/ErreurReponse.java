package mr.fst.mesnotes;

import java.util.Map;

public record ErreurReponse(
        String erreur,
        String message,
        Map<String, String> champs
) {
}

package mr.fst.mesnotes;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/decisions/*")
public class DecisionServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final DecisionDao dao = new DecisionDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo != null && !pathInfo.equals("/")) {
            erreur(resp, HttpServletResponse.SC_NOT_FOUND, "introuvable",
                    "Route introuvable.", Map.of());
            return;
        }

        try {
            reponseJson(resp, HttpServletResponse.SC_OK, dao.aTraiter());
        } catch (SQLException e) {
            erreurSql(resp);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/") ||
                !pathInfo.matches("/[0-9]+")) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Identifiant de réclamation invalide.",
                    Map.of("id", "Doit être un entier positif."));
            return;
        }

        int id;
        try {
            id = Integer.parseInt(pathInfo.substring(1));
            if (id < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Identifiant de réclamation invalide.",
                    Map.of("id", "Doit être un entier positif."));
            return;
        }

        JsonObject json;
        try {
            JsonElement element = JsonParser.parseReader(req.getReader());
            if (element == null || !element.isJsonObject()) {
                erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                        "Corps JSON invalide.", Map.of());
                return;
            }
            json = element.getAsJsonObject();
        } catch (JsonParseException | IllegalStateException | IOException e) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Corps JSON invalide.", Map.of());
            return;
        }

        Map<String, String> champs = new LinkedHashMap<>();
        String statut = texte(json, "statut", champs);
        String reponse = texte(json, "reponse", champs);
        Double nouvelleValeur = nombre(json, "nouvelleValeur", champs);

        if (statut != null &&
                !"acceptee".equals(statut) && !"refusee".equals(statut)) {
            champs.put("statut", "Doit être acceptee ou refusee.");
        }
        if (reponse != null &&
                (reponse.trim().isEmpty() || reponse.length() > 500)) {
            champs.put("reponse",
                    "Doit contenir entre 1 et 500 caractères.");
        }
        if (json.has("nouvelleValeur") && "refusee".equals(statut)) {
            champs.put("nouvelleValeur",
                    "Permise seulement pour une réclamation acceptée.");
        }

        if (!champs.isEmpty()) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Données de décision invalides.", champs);
            return;
        }

        try {
            dao.decider(id, statut, reponse, nouvelleValeur);
            Map<String, Object> resultat = new LinkedHashMap<>();
            resultat.put("id", id);
            resultat.put("statut", statut);
            reponseJson(resp, HttpServletResponse.SC_OK, resultat);
        } catch (DecisionDao.DecisionException e) {
            if (e.getCodeHttp() == HttpServletResponse.SC_CONFLICT) {
                erreur(resp, e.getCodeHttp(), "conflit",
                        e.getMessage(), Map.of());
            } else {
                erreur(resp, e.getCodeHttp(), "introuvable",
                        e.getMessage(), Map.of());
            }
        } catch (SQLException e) {
            erreurSql(resp);
        }
    }

    private String texte(JsonObject json, String champ,
                         Map<String, String> champs) {
        if (!json.has(champ) || !json.get(champ).isJsonPrimitive()) {
            champs.put(champ, "Doit être une chaîne.");
            return null;
        }

        JsonPrimitive primitive = json.getAsJsonPrimitive(champ);
        if (!primitive.isString()) {
            champs.put(champ, "Doit être une chaîne.");
            return null;
        }
        return primitive.getAsString();
    }

    private Double nombre(JsonObject json, String champ,
                          Map<String, String> champs) {
        if (!json.has(champ)) {
            return null;
        }
        if (!json.get(champ).isJsonPrimitive()) {
            champs.put(champ, "Doit être un nombre.");
            return null;
        }

        JsonPrimitive primitive = json.getAsJsonPrimitive(champ);
        if (!primitive.isNumber()) {
            champs.put(champ, "Doit être un nombre.");
            return null;
        }

        try {
            BigDecimal valeur = primitive.getAsBigDecimal();
            if (valeur.compareTo(BigDecimal.ZERO) < 0 ||
                    valeur.compareTo(new BigDecimal("20")) > 0 ||
                    valeur.stripTrailingZeros().scale() > 2) {
                champs.put(champ,
                        "Doit être entre 0 et 20 avec au plus 2 décimales.");
                return null;
            }
            return valeur.doubleValue();
        } catch (ArithmeticException | NumberFormatException e) {
            champs.put(champ, "Doit être un nombre.");
            return null;
        }
    }

    private void reponseJson(HttpServletResponse resp, int statut, Object corps)
            throws IOException {
        resp.setStatus(statut);
        resp.setContentType("application/json; charset=UTF-8");
        gson.toJson(corps, resp.getWriter());
    }

    private void erreur(HttpServletResponse resp, int statut, String erreur,
                        String message, Map<String, ?> champs) throws IOException {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("erreur", erreur);
        corps.put("message", message);
        corps.put("champs", champs);
        reponseJson(resp, statut, corps);
    }

    private void erreurSql(HttpServletResponse resp) throws IOException {
        erreur(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "serveur",
                "Erreur interne.", Map.of());
    }
}

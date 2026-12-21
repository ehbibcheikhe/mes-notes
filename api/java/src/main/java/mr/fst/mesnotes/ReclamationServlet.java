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
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/reclamations/*")
public class ReclamationServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final DepotDao dao = new DepotDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            lireListe(req, resp);
            return;
        }

        if (!pathInfo.matches("/[0-9]+")) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Identifiant de réclamation invalide.",
                    Map.of("id", "Doit être un entier positif."));
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            Map<String, Object> reclamation = dao.trouver(id);
            if (reclamation == null) {
                erreur(resp, HttpServletResponse.SC_NOT_FOUND, "introuvable",
                        "Réclamation introuvable.", Map.of());
                return;
            }
            reponseJson(resp, HttpServletResponse.SC_OK, reclamation);
        } catch (NumberFormatException e) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Identifiant de réclamation invalide.",
                    Map.of("id", "Doit être un entier positif."));
        } catch (SQLException e) {
            erreurSql(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (req.getPathInfo() != null && !req.getPathInfo().equals("/")) {
            erreur(resp, HttpServletResponse.SC_NOT_FOUND, "introuvable",
                    "Route introuvable.", Map.of());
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
        Integer etudiantId = entier(json, "etudiantId", champs);
        Integer noteId = entier(json, "noteId", champs);
        String motif = texte(json, "motif", champs);

        if (!champs.isEmpty()) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Données de réclamation invalides.", champs);
            return;
        }

        if (motif.length() < 10 || motif.length() > 500) {
            champs.put("motif", "Doit contenir entre 10 et 500 caractères.");
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Données de réclamation invalides.", champs);
            return;
        }

        try {
            int id = dao.deposer(etudiantId, noteId, motif);
            resp.setHeader("Location", req.getRequestURI() + "/" + id);
            reponseJson(resp, HttpServletResponse.SC_CREATED, Map.of("id", id));
        } catch (DepotDao.DepotException e) {
            if (e.getCodeHttp() == HttpServletResponse.SC_CONFLICT) {
                erreur(resp, e.getCodeHttp(), "conflit", e.getMessage(), Map.of());
            } else {
                erreur(resp, e.getCodeHttp(), "introuvable", e.getMessage(), Map.of());
            }
        } catch (SQLException e) {
            erreurSql(resp);
        }
    }

    private void lireListe(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String etudiant = req.getParameter("etudiant");
        Map<String, String> champs = new LinkedHashMap<>();
        Integer etudiantId = entier(etudiant, champs);

        if (!champs.isEmpty()) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, "validation",
                    "Paramètre étudiant invalide.", champs);
            return;
        }

        try {
            reponseJson(resp, HttpServletResponse.SC_OK,
                    dao.parEtudiant(etudiantId));
        } catch (SQLException e) {
            erreurSql(resp);
        }
    }

    private Integer entier(JsonObject json, String champ, Map<String, String> champs) {
        if (!json.has(champ) || !json.get(champ).isJsonPrimitive()) {
            champs.put(champ, "Doit être un entier.");
            return null;
        }

        JsonPrimitive primitive = json.getAsJsonPrimitive(champ);
        if (!primitive.isNumber()) {
            champs.put(champ, "Doit être un entier.");
            return null;
        }

        try {
            return primitive.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            champs.put(champ, "Doit être un entier.");
            return null;
        }
    }

    private Integer entier(String valeur, Map<String, String> champs) {
        if (valeur == null) {
            champs.put("etudiant", "Doit être un entier.");
            return null;
        }
        try {
            int entier = Integer.parseInt(valeur);
            if (entier < 1) {
                throw new NumberFormatException();
            }
            return entier;
        } catch (NumberFormatException e) {
            champs.put("etudiant", "Doit être un entier.");
            return null;
        }
    }

    private String texte(JsonObject json, String champ, Map<String, String> champs) {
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

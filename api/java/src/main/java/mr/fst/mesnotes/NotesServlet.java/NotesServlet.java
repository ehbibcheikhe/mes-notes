package mr.fst.mesnotes;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/api/notes")
public class NotesServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String etudiant = req.getParameter("etudiant");
        String sql = "SELECT id, etudiant_id, matiere_id, valeur, commentaire FROM note WHERE etudiant_id = " + etudiant;

        System.out.println("SQL exécuté : " + sql);
        List> liste = new ArrayList<>();

        try (Connection conn = Base.connexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> note = Map.of(
                        "id", rs.getInt("id"),
                        "etudiantId", rs.getInt("etudiant_id"),
                        "matiereId", rs.getInt("matiere_id"),
                        "valeur", rs.getDouble("valeur"),
                        "commentaire", rs.getString("commentaire")
                );
                liste.add(note);
            }

            resp.setContentType("application/json; charset=UTF-8");
            new Gson().toJson(liste, resp.getWriter());

        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.setContentType("application/json; charset=UTF-8");
            new Gson().toJson(Map.of("erreur", e.getMessage()), resp.getWriter());
        }
    }
}

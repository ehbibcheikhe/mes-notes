package mr.fst.mesnotes;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/api/matieres")
public class MatieresServlet extends HttpServlet {
    private int compteur = 0;

    @Override
    public void init() {
        System.out.println("[MatieresServlet] Initialisée");
    }

    @Override
    public void destroy() {
        System.out.println("[MatieresServlet] Détruite");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        compteur++;
        System.out.println("Compteur de requêtes : " + compteur);

        String sql = "SELECT id, intitule, coefficient FROM matiere ORDER BY id";
        List> liste = new ArrayList<>();

        try (Connection conn = Base.connexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> matiere = Map.of(
                        "id", rs.getInt("id"),
                        "intitule", rs.getString("intitule"),
                        "coefficient", rs.getInt("coefficient")
                );
                liste.add(matiere);
            }

            resp.setContentType("application/json; charset=UTF-8");
            new Gson().toJson(liste, resp.getWriter());

        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }
}

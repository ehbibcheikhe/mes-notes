package mr.fst.mesnotes;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/releve")
public class ReleveServlet extends HttpServlet {
    private final NoteDao dao = new NoteDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String etudiantParam = req.getParameter("etudiant");
        int etudiantId;
        
        try {
            etudiantId = Integer.parseInt(etudiantParam);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant étudiant invalide");
            return;
        }

        try {
            List> notes = dao.parEtudiant(etudiantId);
            req.setAttribute("etudiant", etudiantId);
            req.setAttribute("notes", notes);
            req.getRequestDispatcher("/WEB-INF/releve.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur interne");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        
        String etudiantParam = req.getParameter("etudiant");
        int etudiantId;
        try {
            etudiantId = Integer.parseInt(etudiantParam);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            int matiereId = Integer.parseInt(req.getParameter("matiereId"));
            double valeur = Double.parseDouble(req.getParameter("valeur"));
            String commentaire = req.getParameter("commentaire");

            // Validation simple des règles métiers
            if (matiereId < 1 || matiereId > 5 || valeur < 0 || valeur > 20 || commentaire == null || commentaire.length() > 500) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                req.setAttribute("erreur", "Valeurs invalides (Matière 1-5, Note 0-20, Commentaire max 500 caractères)");
                req.setAttribute("etudiant", etudiantId);
                req.setAttribute("notes", dao.parEtudiant(etudiantId));
                req.getRequestDispatcher("/WEB-INF/releve.jsp").forward(req, resp);
                return;
            }

            // Ajout via le DAO
            dao.ajouter(etudiantId, matiereId, valeur, commentaire);
            
            // Post/Redirect/Get pour éviter la double soumission
            resp.sendRedirect("releve?etudiant=" + etudiantId);

        } catch (NumberFormatException | SQLException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Données incorrectes");
        }
    }
}
```[cite: 6, 7]

Est-ce que le rôle de cette classe est plus clair maintenant ? N'hésite pas si tu as une question sur une ligne précise de ce code !

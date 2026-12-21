package mr.fst.mesnotes;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/mes-reclamations")
public class MesReclamationsServlet extends HttpServlet {
    private final NoteDao noteDao = new NoteDao();
    private final DepotDao depotDao = new DepotDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer etudiantId = entier(req.getParameter("etudiant"));
        if (etudiantId == null) {
            req.setAttribute("erreur", "Identifiant étudiant invalide.");
            req.setAttribute("notes", List.of());
            req.setAttribute("reclamations", List.of());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            afficher(req, resp);
            return;
        }

        try {
            preparer(req, etudiantId);
            afficher(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur interne.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Integer etudiantId = entier(req.getParameter("etudiant"));
        Integer noteId = entier(req.getParameter("noteId"));
        String motif = req.getParameter("motif");

        if (etudiantId == null || noteId == null
                || motif == null || motif.length() < 10 || motif.length() > 500) {
            req.setAttribute("erreur",
                    "Étudiant, note et motif doivent être valides.");
            req.setAttribute("motif", motif);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            if (etudiantId == null) {
                req.setAttribute("notes", List.of());
                req.setAttribute("reclamations", List.of());
            } else {
                try {
                    preparer(req, etudiantId);
                } catch (SQLException e) {
                    resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                            "Erreur interne.");
                    return;
                }
            }
            afficher(req, resp);
            return;
        }

        try {
            depotDao.deposer(etudiantId, noteId, motif);
            resp.sendRedirect(req.getContextPath()
                    + "/mes-reclamations?etudiant=" + etudiantId);
        } catch (DepotDao.DepotException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("motif", motif);
            resp.setStatus(e.getCodeHttp());
            try {
                preparer(req, etudiantId);
            } catch (SQLException sql) {
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Erreur interne.");
                return;
            }
            afficher(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur interne.");
        }
    }

    private void preparer(HttpServletRequest req, int etudiantId) throws SQLException {
        req.setAttribute("etudiant", etudiantId);
        req.setAttribute("notes", noteDao.parEtudiant(etudiantId));
        req.setAttribute("reclamations", depotDao.parEtudiant(etudiantId));
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/mes-reclamations.jsp")
                .forward(req, resp);
    }

    private Integer entier(String valeur) {
        if (valeur == null) {
            return null;
        }
        try {
            int entier = Integer.parseInt(valeur);
            return entier > 0 ? entier : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

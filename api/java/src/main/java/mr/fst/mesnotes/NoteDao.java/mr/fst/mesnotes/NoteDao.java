package mr.fst.mesnotes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NoteDao {

    public List> parEtudiant(int etudiantId) throws SQLException {
        String sql = "SELECT id, etudiant_id, matiere_id, valeur, commentaire FROM note WHERE etudiant_id = ?";
        List> liste = new ArrayList<>();

        try (Connection conn = Base.connexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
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
            }
        }
        return liste;
    }

    public void ajouter(int etudiantId, int matiereId, double valeur, String commentaire) throws SQLException {
        String sql = "INSERT INTO note (etudiant_id, matiere_id, valeur, commentaire) VALUES (?, ?, ?, ?)";
        try (Connection conn = Base.connexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            ps.setInt(2, matiereId);
            ps.setDouble(3, valeur);
            ps.setString(4, commentaire);
            ps.executeUpdate();
        }
    }
}

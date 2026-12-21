package mr.fst.mesnotes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DepotDao {

    public static class DepotException extends Exception {
        private final int codeHttp;

        public DepotException(int codeHttp, String message) {
            super(message);
            this.codeHttp = codeHttp;
        }

        public int getCodeHttp() {
            return codeHttp;
        }
    }

    public List<Map<String, Object>> parEtudiant(int etudiantId) throws SQLException {
        String sql = "SELECT id, note_id, etudiant_id, motif, statut, reponse, deposee_le " +
                "FROM reclamation WHERE etudiant_id = ? ORDER BY id";
        List<Map<String, Object>> reclamations = new ArrayList<>();

        try (Connection conn = Base.connexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reclamations.add(lire(rs));
                }
            }
        }
        return reclamations;
    }

    public Map<String, Object> trouver(int id) throws SQLException {
        String sql = "SELECT id, note_id, etudiant_id, motif, statut, reponse, deposee_le " +
                "FROM reclamation WHERE id = ?";

        try (Connection conn = Base.connexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? lire(rs) : null;
            }
        }
    }

    public int deposer(int etudiantId, int noteId, String motif)
            throws SQLException, DepotException {
        String noteSql = "SELECT id FROM note WHERE id = ? AND etudiant_id = ?";
        String insertSql = "INSERT INTO reclamation (note_id, etudiant_id, motif) VALUES (?, ?, ?)";

        try (Connection conn = Base.connexion();
             PreparedStatement notePs = conn.prepareStatement(noteSql);
             PreparedStatement insertPs = conn.prepareStatement(
                     insertSql, Statement.RETURN_GENERATED_KEYS)) {

            notePs.setInt(1, noteId);
            notePs.setInt(2, etudiantId);
            try (ResultSet rs = notePs.executeQuery()) {
                if (!rs.next()) {
                    throw new DepotException(404,
                            "La note n'existe pas ou ne vous appartient pas.");
                }
            }

            insertPs.setInt(1, noteId);
            insertPs.setInt(2, etudiantId);
            insertPs.setString(3, motif);

            try {
                insertPs.executeUpdate();
            } catch (SQLException e) {
                if ("23505".equals(e.getSQLState())) {
                    throw new DepotException(409,
                            "Une réclamation existe déjà pour cette note.");
                }
                throw e;
            }

            try (ResultSet keys = insertPs.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Identifiant de réclamation non généré.");
                }
                return keys.getInt(1);
            }
        }
    }

    private Map<String, Object> lire(ResultSet rs) throws SQLException {
        Timestamp deposeeLe = rs.getTimestamp("deposee_le");
        Map<String, Object> reclamation = new LinkedHashMap<>();
        reclamation.put("id", rs.getInt("id"));
        reclamation.put("noteId", rs.getInt("note_id"));
        reclamation.put("etudiantId", rs.getInt("etudiant_id"));
        reclamation.put("motif", rs.getString("motif"));
        reclamation.put("statut", rs.getString("statut"));
        reclamation.put("reponse", rs.getString("reponse"));
        reclamation.put("deposeeLe",
                deposeeLe == null ? null : deposeeLe.toInstant().toString());
        return reclamation;
    }
}

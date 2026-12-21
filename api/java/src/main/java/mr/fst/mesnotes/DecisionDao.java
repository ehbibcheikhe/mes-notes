package mr.fst.mesnotes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DecisionDao {

    public static class DecisionException extends Exception {
        private final int codeHttp;

        public DecisionException(int codeHttp, String message) {
            super(message);
            this.codeHttp = codeHttp;
        }

        public int getCodeHttp() {
            return codeHttp;
        }
    }

    public List<Map<String, Object>> aTraiter() throws SQLException {
        String sql = "SELECT r.id, r.note_id, r.etudiant_id, r.motif, " +
                "r.statut, r.reponse, r.deposee_le, n.valeur AS note_valeur, " +
                "n.matiere_id, m.intitule AS matiere_intitule " +
                "FROM reclamation r " +
                "JOIN note n ON n.id = r.note_id " +
                "JOIN matiere m ON m.id = n.matiere_id " +
                "WHERE r.statut = 'ouverte' ORDER BY r.id";
        List<Map<String, Object>> reclamations = new ArrayList<>();

        try (Connection conn = Base.connexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reclamations.add(lire(rs));
            }
        }
        return reclamations;
    }

    public void decider(int id, String statut, String reponse,
                        Double nouvelleValeur)
            throws SQLException, DecisionException {
        String selectSql = "SELECT statut FROM reclamation WHERE id = ? FOR UPDATE";
        String updateReclamationSql =
                "UPDATE reclamation SET statut = ?, reponse = ? WHERE id = ?";
        String updateNoteSql =
                "UPDATE note SET valeur = ? WHERE id = " +
                "(SELECT note_id FROM reclamation WHERE id = ?)";

        try (Connection conn = Base.connexion()) {
            try {
                conn.setAutoCommit(false);

                try (PreparedStatement selectPs =
                             conn.prepareStatement(selectSql)) {
                    selectPs.setInt(1, id);
                    try (ResultSet rs = selectPs.executeQuery()) {
                        if (!rs.next()) {
                            throw new DecisionException(404,
                                    "Réclamation introuvable.");
                        }
                        if (!"ouverte".equals(rs.getString("statut"))) {
                            throw new DecisionException(409,
                                    "Cette réclamation a déjà été traitée.");
                        }
                    }
                }

                try (PreparedStatement updatePs =
                             conn.prepareStatement(updateReclamationSql)) {
                    updatePs.setString(1, statut);
                    updatePs.setString(2, reponse);
                    updatePs.setInt(3, id);
                    if (updatePs.executeUpdate() != 1) {
                        throw new SQLException(
                                "Réclamation non mise à jour.");
                    }
                }

                if ("acceptee".equals(statut) && nouvelleValeur != null) {
                    try (PreparedStatement updatePs =
                                 conn.prepareStatement(updateNoteSql)) {
                        updatePs.setDouble(1, nouvelleValeur);
                        updatePs.setInt(2, id);
                        if (updatePs.executeUpdate() != 1) {
                            throw new SQLException("Note non mise à jour.");
                        }
                    }
                }

                conn.commit();
            } catch (DecisionException e) {
                rollback(conn, e);
                throw e;
            } catch (SQLException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    private void rollback(Connection conn, Exception erreur) {
        try {
            conn.rollback();
        } catch (SQLException rollback) {
            erreur.addSuppressed(rollback);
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
        reclamation.put("noteValeur", rs.getDouble("note_valeur"));
        reclamation.put("matiereId", rs.getInt("matiere_id"));
        reclamation.put("matiereIntitule",
                rs.getString("matiere_intitule"));
        return reclamation;
    }
}

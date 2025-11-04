package org.patrones.repository;

import org.patrones.creacionales.singleton.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;


public class SequenceRepository {

    public void save(Map<String, String> seq) throws SQLException {
        String identificador = seq.getOrDefault("id", null);
        String sequence = seq.getOrDefault("sequence", "");
        if (identificador == null) throw new IllegalArgumentException("La secuencia debe tener un id");

        System.out.println("[Repository] Guardando secuencia en BD: " + identificador + " (len=" + sequence.length() + ")");

        DBConnection db = DBConnection.getInstance();
        Connection conn = db.getConnection();
        String sqlInsert = "INSERT INTO secuenciasfasta (identificador_fasta, secuencia) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setString(1, identificador);
            ps.setString(2, sequence);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                String sqlUpdate = "UPDATE secuenciasfasta SET secuencia = ? WHERE identificador_fasta = ?";
                try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdate)) {
                    ps2.setString(1, sequence);
                    ps2.setString(2, identificador);
                    ps2.executeUpdate();
                }
            } else {
                throw e;
            }
        }
    }
}

package dao;

import model.Utente;
import util.DBConnection;

import java.sql.*;

public class UtenteDAO {

    /** Cerca per username, ritorna null se non esiste. */
    public Utente findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash FROM Utenti WHERE username=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utente(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash")
                    );
                }
            }
        }
        return null;
    }

    /** Registra un nuovo utente. Ritorna l'utente con id valorizzato. */
    public Utente insert(String username, String passwordHash) throws SQLException {
        String sql = "INSERT INTO Utenti (username, password_hash) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Utente(keys.getInt(1), username, passwordHash);
                }
            }
        }
        throw new SQLException("Inserimento utente fallito");
    }
}
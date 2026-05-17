package dao;

import model.Persona;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    public List<Persona> findByUtente(int utenteId) throws SQLException {
        String sql = "SELECT id, utente_id, nome, cognome, telefono, indirizzo, eta " +
                "FROM Persone WHERE utente_id=? ORDER BY cognome, nome";
        List<Persona> risultato = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, utenteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    risultato.add(new Persona(
                            rs.getInt("id"),
                            rs.getInt("utente_id"),
                            rs.getString("nome"),
                            rs.getString("cognome"),
                            rs.getString("telefono"),
                            rs.getString("indirizzo"),
                            rs.getInt("eta")
                    ));
                }
            }
        }
        return risultato;
    }

    public void insert(Persona p) throws SQLException {
        String sql = "INSERT INTO Persone (utente_id, nome, cognome, telefono, indirizzo, eta) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getUtenteId());
            ps.setString(2, p.getNome());
            ps.setString(3, p.getCognome());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getIndirizzo());
            ps.setInt(6, p.getEta());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getInt(1));
            }
        }
    }

    public void update(Persona p) throws SQLException {
        String sql = "UPDATE Persone SET nome=?, cognome=?, telefono=?, " +
                "indirizzo=?, eta=? WHERE id=? AND utente_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getCognome());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getIndirizzo());
            ps.setInt(5, p.getEta());
            ps.setInt(6, p.getId());
            ps.setInt(7, p.getUtenteId());
            ps.executeUpdate();
        }
    }

    public void delete(int id, int utente_id) throws SQLException {
        String sql = "DELETE FROM Persone WHERE id=? AND utente_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, utente_id);
            ps.executeUpdate();
        }
    }
}
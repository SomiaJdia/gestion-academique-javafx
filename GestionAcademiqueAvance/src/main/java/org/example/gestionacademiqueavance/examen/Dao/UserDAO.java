package org.example.gestionacademiqueavance.examen.Dao;

import org.example.gestionacademiqueavance.examen.model.User;
import org.example.gestionacademiqueavance.examen.util.DataBaseConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {
    private final Connection conn;

    public UserDAO() {
        this.conn = DataBaseConnection.getInstance().getConnection();
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setEmail(rs.getString("email"));
                    u.setUsername(rs.getString("username"));
                    String hash = rs.getString("password_hash");
                    if (hash != null) hash = hash.trim();
                    u.setPasswordHash(hash);
                    u.setRole(rs.getString("role"));
                    return u;
                }
            }
        }
        return null;
    }

    public void create(User user, String plainPassword) throws SQLException {
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
        String sql = "INSERT INTO users(email, username, password_hash, role) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getUsername());
            ps.setString(3, hash);
            ps.setString(4, user.getRole());
            ps.executeUpdate();
        }
    }

    public boolean verifyCredentials(String email, String plainPassword) throws SQLException {
        User u = findByEmail(email);
        if (u == null || u.getPasswordHash() == null) return false;
        return BCrypt.checkpw(plainPassword, u.getPasswordHash());
    }
}


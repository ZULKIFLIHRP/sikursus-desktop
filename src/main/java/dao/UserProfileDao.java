package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.UserProfile;
import util.PasswordUtil;

public class UserProfileDao {

    public UserProfile findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, nama_lengkap, email, no_hp, foto_profil, "
                   + "role, aktif, password_hash FROM users WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public UserProfile findByUsername(String username) throws SQLException {
        String sql = "SELECT id_user, username, nama_lengkap, email, no_hp, foto_profil, "
                   + "role, aktif, password_hash FROM users WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean updateProfil(UserProfile profile) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap = ?, email = ?, no_hp = ?, foto_profil = ? "
                   + "WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, profile.getNamaLengkap());
            ps.setString(2, profile.getEmail());
            ps.setString(3, profile.getNoHp());
            ps.setString(4, profile.getFotoProfil());
            ps.setInt(5, profile.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean gantiPassword(int idUser, char[] passwordLama, char[] passwordBaru) throws SQLException {
        UserProfile user = findById(idUser);
        if (user == null) {
            throw new SQLException("Data user tidak ditemukan.");
        }

        if (!PasswordUtil.verify(passwordLama, user.getPasswordHash())) {
            throw new IllegalArgumentException("Password lama salah.");
        }

        if (passwordBaru == null || passwordBaru.length == 0 || new String(passwordBaru).trim().isEmpty()) {
            throw new IllegalArgumentException("Password baru tidak boleh kosong.");
        }

        if (PasswordUtil.verify(passwordBaru, user.getPasswordHash())) {
            throw new IllegalArgumentException("Password baru tidak boleh sama dengan password lama.");
        }

        String newHash = PasswordUtil.hash(passwordBaru);
        String sql = "UPDATE users SET password_hash = ? WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, idUser);
            boolean updated = ps.executeUpdate() > 0;
            if (updated) {
                user.setPasswordHash(newHash);
            }
            return updated;
        }
    }

    private UserProfile mapRow(ResultSet rs) throws SQLException {
        UserProfile u = new UserProfile();
        u.setIdUser(rs.getInt("id_user"));
        u.setUsername(rs.getString("username"));
        u.setNamaLengkap(rs.getString("nama_lengkap"));
        u.setEmail(rs.getString("email"));
        u.setNoHp(rs.getString("no_hp"));
        u.setFotoProfil(rs.getString("foto_profil"));
        u.setRole(rs.getString("role"));
        u.setAktif(rs.getInt("aktif") == 1);
        u.setPasswordHash(rs.getString("password_hash"));
        return u;
    }
}
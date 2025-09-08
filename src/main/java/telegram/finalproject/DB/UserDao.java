package telegram.finalproject.DB;


import telegram.finalproject.User;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserDao {

    public static void insert(User u) throws SQLException {
        String sql = """
            INSERT INTO users (id, username, hashed_password, first_name, last_name, country,
                               country_phone_code, phone_number, profile_picture_path, status, bio, date_of_birth)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setObject(1, u.getUserId());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getHashedPassword());
            ps.setString(4, u.getFirstName());
            ps.setString(5, u.getLastName());
            ps.setString(6, u.getCountry());
            ps.setString(7, u.getCountryPhoneCode());
            ps.setString(8, u.getPhoneNumber());
            ps.setString(9, u.getProfilePicturePath());
            ps.setString(10, u.getStatus().name());
            ps.setString(11, u.getBio());
            ps.setDate(12, u.getDateOfBirth() != null ? Date.valueOf(u.getDateOfBirth()) : null);
            ps.executeUpdate();
        }
    }

    public static Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();

                User u = new User();
                u.setUserId((UUID) rs.getObject("id"));
                u.setUsername(rs.getString("username"));
                u.setHashedPassword(rs.getString("hashed_password"));
                u.setFirstName(rs.getString("first_name"));
                u.setLastName(rs.getString("last_name"));
                u.setCountry(rs.getString("country"));
                u.setCountryPhoneCode(rs.getString("country_phone_code"));
                u.setPhoneNumber(rs.getString("phone_number"));
                u.setBio(rs.getString("bio"));
                Date dob = rs.getDate("date_of_birth");
                if (dob != null) {
                    u.setDateOfBirth(dob.toLocalDate());
                }
                u.setProfilePicturePath(rs.getString("profile_picture_path"));
                u.setStatus(User.UserStatus.valueOf(rs.getString("status")));
                u.setCreatedAt(rs.getTimestamp("created_at").toInstant());
                return Optional.of(u);
            }
        }
    }

    public static void updateProfilePicture(UUID userId, String imagePath) throws SQLException {
        String sql = "UPDATE users SET profile_picture_path = ? WHERE id = ?";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setString(1, imagePath);
            ps.setObject(2, userId);
            ps.executeUpdate();
        }
    }

    public static void updateBioAndDOB(UUID userId, String bio, LocalDate dob) throws SQLException {
        String sql = "UPDATE users SET bio = ?, date_of_birth = ? WHERE id = ?";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setString(1, bio);
            ps.setDate(2, dob != null ? Date.valueOf(dob) : null);
            ps.setObject(3, userId);
            ps.executeUpdate();
        }
    }

    public static void updateName(UUID userId, String firstName, String lastName) throws SQLException {
        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";

        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {

            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setObject(3, userId);

            ps.executeUpdate();
        }
    }

    public static boolean isUsernameTaken(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public static void updateUsername(UUID userId, String username) throws SQLException {
        String sql = "UPDATE users SET username = ? WHERE id = ?";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setObject(2, userId);
            ps.executeUpdate();
        }
    }

    public static List<User> searchUsersByUsername(String query, UUID currentUserId) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE username LIKE ? AND id != ?";

        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            ps.setObject(2, currentUserId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setUserId((UUID) rs.getObject("id"));
                    u.setUsername(rs.getString("username"));
                    u.setFirstName(rs.getString("first_name"));
                    u.setLastName(rs.getString("last_name"));
                    u.setProfilePicturePath(rs.getString("profile_picture_path"));
                    u.setStatus(User.UserStatus.valueOf(rs.getString("status")));
                    users.add(u);
                }
            }
        }
        return users;
    }

    public static List<User> findAllUsersExcept(UUID currentUserId) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE id != ?";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setObject(1, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setUserId((UUID) rs.getObject("id"));
                    u.setUsername(rs.getString("username"));
                    u.setFirstName(rs.getString("first_name"));
                    u.setLastName(rs.getString("last_name"));
                    u.setProfilePicturePath(rs.getString("profile_picture_path"));
                    u.setStatus(User.UserStatus.valueOf(rs.getString("status")));
                    users.add(u);
                }
            }
        }
        return users;
    }

}
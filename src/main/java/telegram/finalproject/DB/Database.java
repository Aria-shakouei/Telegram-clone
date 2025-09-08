package telegram.finalproject.DB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:postgresql://localhost:5432/TelegramDB";
    private static final String USER = "postgres";
    private static final String PASSWORD = "8513"; // رمز عبور خود را وارد کنید

    private static Connection connection;

    public static Connection get() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            ensureSchema();
        }
        return connection;
    }

    private static void ensureSchema() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS users (
                id UUID PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                hashed_password VARCHAR(100) NOT NULL,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                country VARCHAR(100),
                country_phone_code VARCHAR(10),
                phone_number VARCHAR(30) not null, 
                Bio varchar(70),
                date_of_birth VARCHAR(30),
                profile_picture_path TEXT,
                status VARCHAR(20) NOT NULL,
                created_at TIMESTAMPTZ DEFAULT NOW()
            );
        """;
        try (Statement st = connection.createStatement()) {
            st.execute(sql);
        }
    }
}


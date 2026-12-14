
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/voluntrack";

    private static final String USER = "root";

    private static final String PASSWORD_ENV_VAR = "VOLUNTRACK_DB_PASSWORD";

    public static Connection getConnection() throws SQLException {
        String password = System.getenv(PASSWORD_ENV_VAR);
        if (password == null || password.trim().isEmpty()) {
            throw new SQLException("Database password is not configured. Please set the "
                    + PASSWORD_ENV_VAR + " environment variable.");
        }

        return DriverManager.getConnection(URL, USER, password);
    }

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println("Database connected successfully!");

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());
        }
    }
}

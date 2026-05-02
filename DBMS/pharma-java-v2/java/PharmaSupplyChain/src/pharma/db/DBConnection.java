package pharma.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBConnection {

    /** MySQL 8 + JDBC: avoids common auth handshake errors with caching_sha2_password */
    private static final String URL =
        "jdbc:mysql://localhost:3306/pharma_supply_chain?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";

    /** Order: JVM flag -Dpharma.db.password=… → env PHARMA_DB_PASSWORD → literal below */
    private static final String PASSWORD_FALLBACK = "tanusri"; // your MySQL root password if not using env/flag

    private static String password() {
        String p = System.getProperty("pharma.db.password");
        if (p != null && !p.isBlank()) return p;
        p = System.getenv("PHARMA_DB_PASSWORD");
        if (p != null && !p.isBlank()) return p;
        return PASSWORD_FALLBACK;
    }

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, password());
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "MySQL JDBC Driver not found!\nPlease add mysql-connector-j.jar to Libraries.",
                "Driver Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Database connection failed!\n\n" + e.getMessage() +
                "\n\nChecklist:\n1. MySQL is running\n2. Database 'pharma_supply_chain' exists (run pharma-sql-v2/sql/*.sql)\n"
                + "3. Set password: PHARMA_DB_PASSWORD env, -Dpharma.db.password=…, or PASSWORD_FALLBACK in DBConnection.java",
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        return connection;
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {}
    }
}

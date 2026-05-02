package pharma.ui;

import pharma.db.DBConnection;
import java.sql.Connection;

/**
 * Small helper to test DBConnection from the built classes.
 */
public class TestDBConn {
    public static void main(String[] args) {
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) {
                System.out.println("DBConnection.getConnection() returned null");
                System.exit(2);
            }
            System.out.println("Connection OK: " + c.getMetaData().getURL());
        } catch (Exception e) {
            System.out.println("Connection FAILED: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace(System.out);
            System.exit(1);
        }
    }
}

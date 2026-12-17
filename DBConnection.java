import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

public class DBConnection {

    public static Connection getConnection() throws Exception {

        String url = "jdbc:mysql://localhost:3306/electricity_db";
        String user = "root";
        String pass = "13072004";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new Exception("JDBC driver not found. Add lib/mysql-connector-j-9.7.0.jar to the classpath.", e);
        }

        try {
            System.out.println("DEBUG: Attempting to connect to " + url);
            Connection conn = DriverManager.getConnection(url, user, pass);
            System.out.println("DEBUG: Successfully connected to electricity_db");
            initializeTables(conn);
            return conn;
        } catch (Exception e) {
            System.out.println("DEBUG: Connection failed. Creating database...");
            String createDbUrl = "jdbc:mysql://localhost:3306";
            try {
                Connection conn = DriverManager.getConnection(createDbUrl, user, pass);
                try (java.sql.Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS electricity_db");
                    System.out.println("DEBUG: Database created");
                }
                conn.close();
                Connection dbConn = DriverManager.getConnection(url, user, pass);
                System.out.println("DEBUG: Connected to electricity_db");
                initializeTables(dbConn);
                return dbConn;
            } catch (Exception ex) {
                throw new Exception("MySQL connection failed. Ensure MySQL is running.\nError: " + ex.getMessage(), ex);
            }
        }
    }

    private static void initializeTables(Connection conn) throws Exception {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS customers (" +
                "customer_id INT PRIMARY KEY AUTO_INCREMENT," +
                "name VARCHAR(255)," +
                "address VARCHAR(500)," +
                "phone VARCHAR(50))");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS bills (" +
                "bill_id INT PRIMARY KEY AUTO_INCREMENT," +
                "customer_id INT," +
                "units INT," +
                "amount DOUBLE," +
                "billing_month VARCHAR(255)," +
                "status VARCHAR(50)," +
                "discount DOUBLE DEFAULT 0," +
                "late_fees DOUBLE DEFAULT 0," +
                "final_amount DOUBLE DEFAULT 0)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS notifications (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "customer_id INT," +
                "type VARCHAR(50)," +
                "message TEXT," +
                "sent_time VARCHAR(50))");
        }

        // Migrate existing bills table — add missing columns if not present
        DatabaseMetaData meta = conn.getMetaData();
        String[] extraCols = {"discount", "late_fees", "final_amount"};
        String[] colDefs  = {"DOUBLE DEFAULT 0", "DOUBLE DEFAULT 0", "DOUBLE DEFAULT 0"};
        for (int i = 0; i < extraCols.length; i++) {
            try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, "bills", extraCols[i])) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE bills ADD COLUMN " + extraCols[i] + " " + colDefs[i]);
                    }
                }
            }
        }
        // Backfill final_amount for rows where it is 0 and amount is set
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("UPDATE bills SET final_amount = amount WHERE final_amount = 0 AND amount > 0");
        }
        System.out.println("DEBUG: Tables initialized");
    }
}
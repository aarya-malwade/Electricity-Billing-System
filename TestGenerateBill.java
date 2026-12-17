import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestGenerateBill {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            // Ensure customers table exists and has at least one customer
            try (Statement st = con.createStatement()) {
                st.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS customers (customer_id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(255), address VARCHAR(500), phone VARCHAR(50))");
            }

            int customerId = -1;
            try (PreparedStatement ps = con.prepareStatement("SELECT customer_id FROM customers LIMIT 1")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        customerId = rs.getInt(1);
                    }
                }
            }

            if (customerId == -1) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO customers(name,address,phone) VALUES(?,?,?)",
                        PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "Test User");
                    ps.setString(2, "Test Address");
                    ps.setString(3, "1234567890");
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next())
                            customerId = keys.getInt(1);
                    }
                }
            }

            // Ensure bills table exists and has billing_month
            try (Statement st = con.createStatement()) {
                st.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS bills (bill_id INT PRIMARY KEY AUTO_INCREMENT, customer_id INT, units INT, amount DOUBLE, billing_month VARCHAR(255), status VARCHAR(50))");
            }

            // Insert a bill
            String month = "May 2026";
            int units = 120;
            double amount = units * 5.0;

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO bills(customer_id, units, amount, billing_month, status) VALUES(?,?,?,?,?)",
                    PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, customerId);
                ps.setInt(2, units);
                ps.setDouble(3, amount);
                ps.setString(4, month);
                ps.setString(5, "Unpaid");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int billId = keys.getInt(1);
                        System.out.println("Inserted bill id=" + billId + " customer_id=" + customerId + " month="
                                + month + " amount=" + amount);
                    } else {
                        System.out.println("Inserted bill but couldn't read generated key.");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

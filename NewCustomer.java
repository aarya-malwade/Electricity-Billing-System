import javax.swing.*;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class NewCustomer extends JFrame {

    JTextField name, address, phone;

    NewCustomer() {

        setTitle("New Customer");
        setSize(380, 340);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel l1 = new JLabel("Name");
        l1.setBounds(30, 30, 100, 25);
        add(l1);

        name = new JTextField();
        name.setBounds(140, 30, 180, 25);
        add(name);

        JLabel l2 = new JLabel("Address");
        l2.setBounds(30, 80, 100, 25);
        add(l2);

        address = new JTextField();
        address.setBounds(140, 80, 180, 25);
        add(address);

        JLabel l3 = new JLabel("Phone");
        l3.setBounds(30, 130, 100, 25);
        add(l3);

        phone = new JTextField();
        phone.setBounds(140, 130, 180, 25);
        add(phone);

        JButton save = new JButton("Save");
        save.setBounds(140, 190, 100, 30);
        add(save);

        save.addActionListener(e -> saveCustomer());

        setVisible(true);
    }

    void saveCustomer() {

        Connection con = null;
        try {
            String nm = name.getText().trim();
            String addr = address.getText().trim();
            String ph = phone.getText().trim();

            if (nm.isEmpty()) {
                throw new Exception("Please enter customer name.");
            }
            if (addr.isEmpty()) {
                throw new Exception("Please enter customer address.");
            }
            if (!ph.isEmpty() && !ph.matches("^\\d{6,15}$")) {
                throw new Exception("Phone must be 6-15 digits or left empty.");
            }

            System.out.println("DEBUG: Connecting to database...");
            con = DBConnection.getConnection();
            System.out.println("DEBUG: Database connection successful");

            // Ensure 'customers' table exists (helpful if DB was not initialized)
            DatabaseMetaData meta = con.getMetaData();
            boolean tableExists = false;
            try (ResultSet trs = meta.getTables(con.getCatalog(), null, "customers", new String[] { "TABLE" })) {
                tableExists = trs.next();
            }

            if (!tableExists) {
                System.out.println("DEBUG: Creating customers table...");
                String createSql = "CREATE TABLE customers ("
                        + "customer_id INT PRIMARY KEY AUTO_INCREMENT,"
                        + "name VARCHAR(255),"
                        + "address VARCHAR(500),"
                        + "phone VARCHAR(50)"
                        + ")";
                try (Statement st = con.createStatement()) {
                    st.executeUpdate(createSql);
                    System.out.println("DEBUG: Customers table created");
                }
            } else {
                System.out.println("DEBUG: Customers table already exists");
            }

            System.out.println("DEBUG: Inserting customer: " + nm + ", " + addr + ", " + ph);
            String sql = "INSERT INTO customers(name,address,phone) VALUES(?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nm);
                ps.setString(2, addr);
                ps.setString(3, ph);

                int rowsAffected = ps.executeUpdate();
                System.out.println("DEBUG: Rows affected: " + rowsAffected);

                int customerId = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys != null && keys.next()) {
                        customerId = keys.getInt(1);
                        System.out.println("DEBUG: Got customer ID from getGeneratedKeys: " + customerId);
                    }
                }
                if (customerId == -1) {
                    System.out.println("DEBUG: getGeneratedKeys returned nothing, trying LAST_INSERT_ID()");
                    try (Statement st = con.createStatement();
                            ResultSet rs = st.executeQuery("SELECT LAST_INSERT_ID()")) {
                        if (rs.next()) {
                            customerId = rs.getInt(1);
                            System.out.println("DEBUG: Got customer ID from LAST_INSERT_ID: " + customerId);
                        }
                    }
                }
                if (customerId > 0) {
                    System.out.println("DEBUG: Showing success message with customer ID: " + customerId);
                    JOptionPane.showMessageDialog(this,
                            "Customer Added Successfully\nCustomer ID = " + customerId);
                } else {
                    System.out.println("DEBUG: Failed to get customer ID");
                    JOptionPane.showMessageDialog(this, "Customer Added Successfully");
                }
                name.setText("");
                address.setText("");
                phone.setText("");
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Exception occurred: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, e.getMessage());
        } finally {
            try {
                if (con != null && !con.isClosed())
                    con.close();
            } catch (Exception ignored) {
            }
        }
    }
}
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class GenerateBill extends JFrame {

    JTextField customerId, units, monthField;

    GenerateBill() {

        setTitle("Generate Bill");
        setSize(420, 320);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel l1 = new JLabel("Customer ID");
        l1.setBounds(30, 40, 120, 25);
        add(l1);

        customerId = new JTextField();
        customerId.setBounds(160, 40, 200, 25);
        add(customerId);

        JLabel l2 = new JLabel("Units Consumed");
        l2.setBounds(30, 90, 120, 25);
        add(l2);

        units = new JTextField();
        units.setBounds(160, 90, 200, 25);
        add(units);

        JLabel l3 = new JLabel("Billing Month");
        l3.setBounds(30, 140, 120, 25);
        add(l3);

        monthField = new JTextField();
        monthField.setBounds(160, 140, 200, 25);
        monthField.setText("April 2026");
        add(monthField);

        JButton btn = new JButton("Generate Invoice");
        btn.setBounds(120, 200, 180, 40);
        add(btn);

        btn.addActionListener(e -> generateBill());

        setVisible(true);
    }

    void generateBill() {
        try {
            final int customerIdValue = Integer.parseInt(customerId.getText().trim());
            final int u = Integer.parseInt(units.getText().trim());
            final String month = monthField.getText().trim();

            if (month.isEmpty()) {
                throw new Exception("Please enter the billing month.");
            }

            final double amount = u * 5;

            final JDialog progress = new JDialog(this, "Generating...", true);
            JProgressBar bar = new JProgressBar();
            bar.setIndeterminate(true);
            progress.setLayout(new BorderLayout());
            progress.add(new JLabel("Generating invoice, please wait..."), BorderLayout.NORTH);
            progress.add(bar, BorderLayout.CENTER);
            progress.setSize(320, 100);
            progress.setLocationRelativeTo(this);

            SwingWorker<Integer, Void> worker = new SwingWorker<>() {
                String customerName, customerAddress, customerPhone;
                Exception workerEx = null;
                int billId = -1;

                @Override
                protected Integer doInBackground() {
                    try (Connection con = DBConnection.getConnection()) {
                        String customerQuery = "SELECT name, address, phone FROM customers WHERE customer_id = ?";
                        try (PreparedStatement customerStmt = con.prepareStatement(customerQuery)) {
                            customerStmt.setInt(1, customerIdValue);
                            try (ResultSet customerRs = customerStmt.executeQuery()) {
                                if (!customerRs.next()) {
                                    throw new Exception("Customer not found for ID: " + customerIdValue);
                                }
                                customerName = customerRs.getString("name");
                                customerAddress = customerRs.getString("address");
                                customerPhone = customerRs.getString("phone");
                            }
                        }

                        String billingMonth = month;
                        String monthColumn = getMonthColumn(con);
                        if (monthColumn == null) {
                            throw new Exception(
                                    "No valid month column found in bills table. Expected billing_month or month.");
                        }

                        String sql = "INSERT INTO bills(customer_id, units, amount, " + monthColumn
                                + ", status) VALUES(?,?,?,?,?)";
                        try (PreparedStatement ps = con.prepareStatement(sql,
                                PreparedStatement.RETURN_GENERATED_KEYS)) {
                            ps.setInt(1, customerIdValue);
                            ps.setInt(2, u);
                            ps.setDouble(3, amount);
                            ps.setString(4, billingMonth);
                            ps.setString(5, "Unpaid");
                            ps.executeUpdate();
                            try (ResultSet keys = ps.getGeneratedKeys()) {
                                billId = keys.next() ? keys.getInt(1) : -1;
                            }
                        }

                        return billId;
                    } catch (Exception ex) {
                        workerEx = ex;
                        return -1;
                    }
                }

                @Override
                protected void done() {
                    progress.dispose();
                    if (workerEx != null) {
                        JOptionPane.showMessageDialog(GenerateBill.this, workerEx.getMessage());
                        return;
                    }
                    try {
                        int id = get();
                        JOptionPane.showMessageDialog(GenerateBill.this,
                                "Bill Generated Successfully for " + customerName + "\nTotal Amount = ₹"
                                        + String.format("%.2f", amount));

                        new BillInvoice(id, customerIdValue, customerName, customerAddress, customerPhone, month, u,
                                amount, "Unpaid");
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(GenerateBill.this, e.getMessage());
                    }
                }
            };

            worker.execute();
            progress.setVisible(true);

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Customer ID and Units must be numeric.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private String getMonthColumn(Connection con) throws Exception {
        DatabaseMetaData meta = con.getMetaData();
        String[] candidates = { "billing_month", "month" };

        String catalog = null;
        try {
            catalog = con.getCatalog();
        } catch (Exception ignored) {
        }

        // Iterate all columns for the 'bills' table and match case-insensitively
        try (ResultSet rs = meta.getColumns(catalog, null, "bills", "%")) {
            while (rs.next()) {
                String colName = rs.getString("COLUMN_NAME");
                for (String candidate : candidates) {
                    if (colName != null && colName.equalsIgnoreCase(candidate)) {
                        return colName;
                    }
                }
            }
        }
        // If we reach here, no candidate month column found. Try to ensure table/column
        // exists.
        // Check if 'bills' table exists
        boolean tableExists = false;
        try (ResultSet trs = meta.getTables(catalog, null, "bills", new String[] { "TABLE" })) {
            tableExists = trs.next();
        }

        try (java.sql.Statement st = con.createStatement()) {
            if (!tableExists) {
                // Create bills table with a billing_month column
                String createSql = "CREATE TABLE bills ("
                        + "bill_id INT PRIMARY KEY AUTO_INCREMENT,"
                        + "customer_id INT,"
                        + "units INT,"
                        + "amount DOUBLE,"
                        + "billing_month VARCHAR(255),"
                        + "status VARCHAR(50)"
                        + ")";
                st.executeUpdate(createSql);
                return "billing_month";
            } else {
                // Table exists but missing expected month column — add billing_month
                String alterSql = "ALTER TABLE bills ADD COLUMN billing_month VARCHAR(255)";
                st.executeUpdate(alterSql);
                return "billing_month";
            }
        } catch (Exception ex) {
            // If altering/creating fails, propagate original null result as exception
            throw new Exception(
                    "No valid month column found in bills table, and automatic creation failed: " + ex.getMessage());
        }
    }
}
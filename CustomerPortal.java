import javax.swing.*;
import java.sql.*;

public class CustomerPortal extends JFrame {

    JTextField customerIdField;
    JTextArea displayArea;

    CustomerPortal() {
        setTitle("Customer Portal");
        setSize(500, 500);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel l1 = new JLabel("Enter Customer ID");
        l1.setBounds(30, 20, 150, 25);
        add(l1);

        customerIdField = new JTextField();
        customerIdField.setBounds(180, 20, 150, 25);
        add(customerIdField);

        JButton view = new JButton("View Account");
        view.setBounds(340, 20, 130, 25);
        add(view);

        displayArea = new JTextArea();
        displayArea.setBounds(20, 60, 460, 350);
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBounds(20, 60, 460, 350);
        add(scrollPane);

        JButton downloadInvoice = new JButton("Download Recent Invoice");
        downloadInvoice.setBounds(80, 420, 340, 35);
        add(downloadInvoice);

        view.addActionListener(e -> viewCustomerAccount());
        downloadInvoice.addActionListener(e -> downloadInvoice());

        setVisible(true);
    }

    void viewCustomerAccount() {
        try {
            int customerId = Integer.parseInt(customerIdField.getText().trim());
            StringBuilder info = new StringBuilder();

            try (Connection con = DBConnection.getConnection()) {
                // Customer Details
                String customerSql = "SELECT * FROM customers WHERE customer_id = ?";
                try (PreparedStatement ps = con.prepareStatement(customerSql)) {
                    ps.setInt(1, customerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            displayArea.setText("Customer not found");
                            return;
                        }

                        info.append("===== CUSTOMER ACCOUNT =====\n\n");
                        info.append("Customer ID: ").append(rs.getInt("customer_id")).append("\n");
                        info.append("Name: ").append(rs.getString("name")).append("\n");
                        info.append("Address: ").append(rs.getString("address")).append("\n");
                        info.append("Phone: ").append(rs.getString("phone")).append("\n\n");
                    }
                }

                // Bills
                info.append("===== BILLING HISTORY =====\n\n");
                String billSql = "SELECT bill_id, units, amount, billing_month, status FROM bills WHERE customer_id = ? ORDER BY bill_id DESC LIMIT 10";
                try (PreparedStatement ps = con.prepareStatement(billSql)) {
                    ps.setInt(1, customerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        boolean hasBills = false;
                        while (rs.next()) {
                            hasBills = true;
                            info.append("Bill ID: ").append(rs.getInt("bill_id"))
                                    .append(" | Month: ").append(rs.getString("billing_month"))
                                    .append(" | Amount: ₹").append(String.format("%.2f", rs.getDouble("amount")))
                                    .append(" | Status: ").append(rs.getString("status")).append("\n");
                        }
                        if (!hasBills) {
                            info.append("No bills found\n");
                        }
                    }
                }

                // Outstanding Due
                info.append("\n===== OUTSTANDING DUE =====\n");
                String dueSql = "SELECT SUM(amount) as total FROM bills WHERE customer_id = ? AND status = 'Unpaid'";
                try (PreparedStatement ps = con.prepareStatement(dueSql)) {
                    ps.setInt(1, customerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            double due = rs.getDouble("total");
                            info.append("Total Unpaid Amount: ₹").append(String.format("%.2f", due)).append("\n");
                        }
                    }
                }
            }

            displayArea.setText(info.toString());
        } catch (NumberFormatException ex) {
            displayArea.setText("Please enter a valid Customer ID");
        } catch (Exception e) {
            displayArea.setText("Error: " + e.getMessage());
        }
    }

    void downloadInvoice() {
        try {
            int customerId = Integer.parseInt(customerIdField.getText().trim());

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT * FROM bills WHERE customer_id = ? ORDER BY bill_id DESC LIMIT 1";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, customerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int billId = rs.getInt("bill_id");
                            JOptionPane.showMessageDialog(this,
                                    "Invoice for Bill ID: " + billId + "\n" +
                                            "Amount: ₹" + String.format("%.2f", rs.getDouble("amount")) + "\n" +
                                            "Status: " + rs.getString("status") + "\n\n" +
                                            "[Invoice would be downloaded as PDF in a real application]",
                                    "Invoice", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, "No invoices found for this customer");
                        }
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}

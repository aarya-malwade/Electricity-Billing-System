import javax.swing.*;
import java.sql.*;
import java.time.LocalDateTime;

public class Notifications extends JFrame {

    JTextField customerIdField, messageField;
    JComboBox<String> typeCombo;

    Notifications() {
        setTitle("Send Notifications");
        setSize(450, 400);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel l1 = new JLabel("Customer ID");
        l1.setBounds(30, 40, 100, 25);
        add(l1);

        customerIdField = new JTextField();
        customerIdField.setBounds(140, 40, 250, 25);
        add(customerIdField);

        JLabel l2 = new JLabel("Type");
        l2.setBounds(30, 90, 100, 25);
        add(l2);

        typeCombo = new JComboBox<>(new String[] { "Email", "SMS", "Portal Message" });
        typeCombo.setBounds(140, 90, 250, 25);
        add(typeCombo);

        JLabel l3 = new JLabel("Message");
        l3.setBounds(30, 140, 100, 25);
        add(l3);

        messageField = new JTextField();
        messageField.setBounds(140, 140, 250, 60);
        add(messageField);

        JButton send = new JButton("Send Notification");
        send.setBounds(120, 220, 200, 35);
        add(send);

        JButton billReminder = new JButton("Send Bill Reminder");
        billReminder.setBounds(120, 270, 200, 35);
        add(billReminder);

        send.addActionListener(e -> sendNotification());
        billReminder.addActionListener(e -> sendBillReminder());

        setVisible(true);
    }

    void sendNotification() {
        try {
            int customerId = Integer.parseInt(customerIdField.getText().trim());
            String type = (String) typeCombo.getSelectedItem();
            String message = messageField.getText().trim();

            if (message.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a message");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                // Check if customer exists
                String checkSql = "SELECT name FROM customers WHERE customer_id = ?";
                String customerName = null;
                try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                    ps.setInt(1, customerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            customerName = rs.getString("name");
                        }
                    }
                }

                if (customerName == null) {
                    JOptionPane.showMessageDialog(this, "Customer not found");
                    return;
                }

                // Save notification
                String insertSql = "INSERT INTO notifications(customer_id, type, message, sent_time) VALUES(?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, customerId);
                    ps.setString(2, type);
                    ps.setString(3, message);
                    ps.setString(4, LocalDateTime.now().toString());
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(this,
                        "Notification Sent to " + customerName + " via " + type + "\n" +
                                "Message: " + message);

                customerIdField.setText("");
                messageField.setText("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid Customer ID");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void sendBillReminder() {
        try {
            int customerId = Integer.parseInt(customerIdField.getText().trim());
            String type = (String) typeCombo.getSelectedItem();

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT c.name, SUM(b.amount) as totalDue FROM customers c " +
                        "LEFT JOIN bills b ON c.customer_id = b.customer_id WHERE b.status = 'Unpaid' AND c.customer_id = ? "
                        +
                        "GROUP BY c.customer_id";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, customerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String name = rs.getString("name");
                            double due = rs.getDouble("totalDue");

                            String reminderMsg = "Hi " + name + ", you have outstanding dues of ₹" +
                                    String.format("%.2f", due) + ". Please make payment at your earliest.";

                            // Save notification
                            String insertSql = "INSERT INTO notifications(customer_id, type, message, sent_time) VALUES(?,?,?,?)";
                            try (PreparedStatement ps2 = con.prepareStatement(insertSql)) {
                                ps2.setInt(1, customerId);
                                ps2.setString(2, type);
                                ps2.setString(3, reminderMsg);
                                ps2.setString(4, LocalDateTime.now().toString());
                                ps2.executeUpdate();
                            }

                            JOptionPane.showMessageDialog(this, "Bill Reminder Sent to " + name);
                            customerIdField.setText("");
                        } else {
                            JOptionPane.showMessageDialog(this, "No unpaid bills found for this customer");
                        }
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}

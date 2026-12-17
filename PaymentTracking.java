import javax.swing.*;
import java.sql.*;

public class PaymentTracking extends JFrame {

    JTextField billIdField, amountField;
    JComboBox<String> statusCombo;

    PaymentTracking() {
        setTitle("Payment Tracking");
        setSize(420, 320);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel l1 = new JLabel("Bill ID");
        l1.setBounds(30, 40, 100, 25);
        add(l1);

        billIdField = new JTextField();
        billIdField.setBounds(140, 40, 200, 25);
        add(billIdField);

        JLabel l2 = new JLabel("Amount");
        l2.setBounds(30, 90, 100, 25);
        add(l2);

        amountField = new JTextField();
        amountField.setBounds(140, 90, 200, 25);
        add(amountField);

        JLabel l3 = new JLabel("Status");
        l3.setBounds(30, 140, 100, 25);
        add(l3);

        statusCombo = new JComboBox<>(new String[] { "Unpaid", "Paid" });
        statusCombo.setBounds(140, 140, 200, 25);
        add(statusCombo);

        JButton update = new JButton("Update Payment");
        update.setBounds(120, 190, 180, 35);
        add(update);

        update.addActionListener(e -> updatePayment());

        setVisible(true);
    }

    void updatePayment() {
        try {
            int billId = Integer.parseInt(billIdField.getText().trim());
            String status = (String) statusCombo.getSelectedItem();
            double amount = Double.parseDouble(amountField.getText().trim());

            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE bills SET status = ?, amount = ? WHERE bill_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, status);
                    ps.setDouble(2, amount);
                    ps.setInt(3, billId);
                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "Payment Updated Successfully");
                        billIdField.setText("");
                        amountField.setText("");
                    } else {
                        JOptionPane.showMessageDialog(this, "Bill ID not found");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}

import javax.swing.*;
import java.sql.*;

public class DiscountsAndFees extends JFrame {

    JTextField billIdField, discountField, lateFeesField;

    DiscountsAndFees() {
        setTitle("Discounts & Late Fees");
        setSize(420, 380);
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

        JLabel l2 = new JLabel("Discount (%)");
        l2.setBounds(30, 90, 100, 25);
        add(l2);

        discountField = new JTextField();
        discountField.setBounds(140, 90, 200, 25);
        add(discountField);

        JLabel l3 = new JLabel("Late Fees (₹)");
        l3.setBounds(30, 140, 100, 25);
        add(l3);

        lateFeesField = new JTextField();
        lateFeesField.setBounds(140, 140, 200, 25);
        add(lateFeesField);

        JButton apply = new JButton("Apply");
        apply.setBounds(120, 200, 180, 35);
        add(apply);

        JButton view = new JButton("View Adjustments");
        view.setBounds(120, 250, 180, 35);
        add(view);

        apply.addActionListener(e -> applyAdjustments());
        view.addActionListener(e -> viewAdjustments());

        setVisible(true);
    }

    void applyAdjustments() {
        try {
            int billId = Integer.parseInt(billIdField.getText().trim());
            double discount = discountField.getText().isEmpty() ? 0 : Double.parseDouble(discountField.getText());
            double lateFees = lateFeesField.getText().isEmpty() ? 0 : Double.parseDouble(lateFeesField.getText());

            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE bills SET discount = ?, late_fees = ?, final_amount = amount - (amount * ?/100) + ? WHERE bill_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setDouble(1, discount);
                    ps.setDouble(2, lateFees);
                    ps.setDouble(3, discount);
                    ps.setDouble(4, lateFees);
                    ps.setInt(5, billId);
                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "Adjustments Applied Successfully");
                        billIdField.setText("");
                        discountField.setText("");
                        lateFeesField.setText("");
                    } else {
                        JOptionPane.showMessageDialog(this, "Bill ID not found");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void viewAdjustments() {
        try {
            int billId = Integer.parseInt(billIdField.getText().trim());
            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT amount, discount, late_fees, final_amount FROM bills WHERE bill_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, billId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            double amount = rs.getDouble("amount");
                            double discount = rs.getDouble("discount");
                            double fees = rs.getDouble("late_fees");
                            double finalAmount = rs.getDouble("final_amount");

                            String info = "Original Amount: ₹" + String.format("%.2f", amount) + "\n" +
                                    "Discount (%): " + discount + "%\n" +
                                    "Late Fees: ₹" + String.format("%.2f", fees) + "\n" +
                                    "Final Amount: ₹" + String.format("%.2f", finalAmount);
                            JOptionPane.showMessageDialog(this, info, "Bill Adjustments",
                                    JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, "Bill not found");
                        }
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}

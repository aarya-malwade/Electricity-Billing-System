import javax.swing.*;
import java.sql.*;

public class Reports extends JFrame {

    Reports() {
        setTitle("Reports & Analytics");
        setSize(500, 450);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Reports & Analytics");
        title.setBounds(150, 20, 200, 30);
        title.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
        add(title);

        JTextArea reportArea = new JTextArea();
        reportArea.setBounds(20, 70, 460, 300);
        reportArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBounds(20, 70, 460, 300);
        add(scrollPane);

        JButton generateReport = new JButton("Generate Report");
        generateReport.setBounds(150, 380, 200, 35);
        add(generateReport);

        generateReport.addActionListener(e -> {
            try {
                StringBuilder report = new StringBuilder();

                try (Connection con = DBConnection.getConnection()) {
                    // Total Revenue
                    try (Statement st = con.createStatement();
                            ResultSet rs = st
                                    .executeQuery("SELECT SUM(amount) as total FROM bills WHERE status = 'Paid'")) {
                        if (rs.next()) {
                            double revenue = rs.getDouble("total");
                            report.append("=== REVENUE REPORT ===\n");
                            report.append("Total Revenue (Paid Bills): ₹").append(String.format("%.2f", revenue))
                                    .append("\n\n");
                        }
                    }

                    // Outstanding Dues
                    try (Statement st = con.createStatement();
                            ResultSet rs = st
                                    .executeQuery("SELECT SUM(amount) as total FROM bills WHERE status = 'Unpaid'")) {
                        if (rs.next()) {
                            double dues = rs.getDouble("total");
                            report.append("=== OUTSTANDING DUES ===\n");
                            report.append("Total Unpaid Amount: ₹").append(String.format("%.2f", dues)).append("\n\n");
                        }
                    }

                    // Customer Count
                    try (Statement st = con.createStatement();
                            ResultSet rs = st.executeQuery("SELECT COUNT(*) as count FROM customers")) {
                        if (rs.next()) {
                            int count = rs.getInt("count");
                            report.append("=== CUSTOMER STATISTICS ===\n");
                            report.append("Total Customers: ").append(count).append("\n\n");
                        }
                    }

                    // Total Bills Generated
                    try (Statement st = con.createStatement();
                            ResultSet rs = st.executeQuery("SELECT COUNT(*) as count FROM bills")) {
                        if (rs.next()) {
                            int count = rs.getInt("count");
                            report.append("Total Bills Generated: ").append(count).append("\n\n");
                        }
                    }

                    // Bills by Status
                    try (Statement st = con.createStatement();
                            ResultSet rs = st
                                    .executeQuery("SELECT status, COUNT(*) as count FROM bills GROUP BY status")) {
                        report.append("=== BILLS BY STATUS ===\n");
                        while (rs.next()) {
                            report.append(rs.getString("status")).append(": ").append(rs.getInt("count")).append("\n");
                        }
                    }
                }

                reportArea.setText(report.toString());
            } catch (Exception ex) {
                reportArea.setText("Error: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}

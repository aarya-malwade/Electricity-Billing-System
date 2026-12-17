import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class BillInvoice extends JFrame {

    BillInvoice(int billId, int customerId, String customerName, String customerAddress,
            String customerPhone, String month, int units, double amount, String status) {

        setTitle("Electricity Bill Invoice");
        setSize(500, 520);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea invoiceArea = new JTextArea();
        invoiceArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        invoiceArea.setEditable(false);
        invoiceArea.setText(buildInvoiceText(billId, customerId, customerName, customerAddress,
                customerPhone, month, units, amount, status));
        invoiceArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(new JScrollPane(invoiceArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton printButton = new JButton("Print");
        JButton closeButton = new JButton("Close");

        printButton.addActionListener(e -> {
            try {
                invoiceArea.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Unable to print invoice: " + ex.getMessage());
            }
        });

        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private String buildInvoiceText(int billId, int customerId, String customerName, String customerAddress,
            String customerPhone, String month, int units, double amount, String status) {
        String header = "CITY ELECTRICITY BOARD\n" +
                "Official Billing System\n" +
                "123 Power Avenue, Main City\n" +
                "Phone: 1800-123-456\n" +
                "========================================\n";

        String invoiceDetails = String.format(
                "Invoice No.: %s\n" +
                        "Billing Date: %s\n" +
                        "Billing Period: %s\n" +
                        "========================================\n" +
                        "Customer ID: %d\n" +
                        "Name       : %s\n" +
                        "Address    : %s\n" +
                        "Phone      : %s\n" +
                        "========================================\n" +
                        "Units Consumed : %d\n" +
                        "Rate per Unit  : ₹%.2f\n" +
                        "Total Amount   : ₹%.2f\n" +
                        "Payment Status : %s\n" +
                        "========================================\n" +
                        "Please pay by the due date to avoid late fees.\n" +
                        "Thank you for choosing City Electricity Board.",
                billId < 0 ? "N/A" : String.valueOf(billId),
                LocalDate.now(),
                month,
                customerId,
                customerName,
                customerAddress,
                customerPhone,
                units,
                5.00,
                amount,
                status);

        return header + invoiceDetails;
    }
}

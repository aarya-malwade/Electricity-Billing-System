import javax.swing.*;

public class AdminPage extends JFrame {

    AdminPage() {

        setTitle("Admin Dashboard");
        setSize(500, 520);
        setResizable(false);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Electricity Billing System");
        title.setBounds(100, 10, 300, 30);
        title.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        add(title);

        JButton addCustomer = new JButton("1. New Customer");
        addCustomer.setBounds(50, 60, 400, 35);
        add(addCustomer);

        JButton generateBill = new JButton("2. Generate Bill");
        generateBill.setBounds(50, 105, 400, 35);
        add(generateBill);

        JButton paymentTracking = new JButton("3. Payment Tracking");
        paymentTracking.setBounds(50, 150, 400, 35);
        add(paymentTracking);

        JButton reports = new JButton("4. Reports & Analytics");
        reports.setBounds(50, 195, 400, 35);
        add(reports);

        JButton discounts = new JButton("5. Discounts & Late Fees");
        discounts.setBounds(50, 240, 400, 35);
        add(discounts);

        JButton notifications = new JButton("6. Send Notifications");
        notifications.setBounds(50, 285, 400, 35);
        add(notifications);

        JButton customerPortal = new JButton("7. Customer Portal");
        customerPortal.setBounds(50, 330, 400, 35);
        add(customerPortal);

        JButton exit = new JButton("Exit");
        exit.setBounds(50, 420, 400, 35);
        add(exit);

        addCustomer.addActionListener(e -> {
            NewCustomer nc = new NewCustomer();
            nc.toFront();
            nc.requestFocus();
        });
        generateBill.addActionListener(e -> {
            GenerateBill gb = new GenerateBill();
            gb.toFront();
            gb.requestFocus();
        });
        paymentTracking.addActionListener(e -> {
            PaymentTracking pt = new PaymentTracking();
            pt.toFront();
            pt.requestFocus();
        });
        reports.addActionListener(e -> {
            Reports rp = new Reports();
            rp.toFront();
            rp.requestFocus();
        });
        discounts.addActionListener(e -> {
            DiscountsAndFees df = new DiscountsAndFees();
            df.toFront();
            df.requestFocus();
        });
        notifications.addActionListener(e -> {
            Notifications notif = new Notifications();
            notif.toFront();
            notif.requestFocus();
        });
        customerPortal.addActionListener(e -> {
            CustomerPortal cp = new CustomerPortal();
            cp.toFront();
            cp.requestFocus();
        });
        exit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }
}
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ATMWithDB extends JFrame implements ActionListener {

    CardLayout card = new CardLayout();
    JPanel mainPanel = new JPanel(card);

    JTextField pinField, amountField;
    JLabel messageLabel;

    Connection con;
    int currentUserId;

    String action = "";

    public ATMWithDB() {

        connectDB();

        setTitle("ATM with Database");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        createScreens();

        add(mainPanel);
        setVisible(true);
    }

    // DATABASE CONNECTION
    void connectDB() {
        try {
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/atm_db",
                "root",
                "Saigoutham@122177"   // change your password
            );
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    // SCREENS
    void createScreens() {

        // PIN SCREEN
        JPanel pinPanel = new JPanel(new GridLayout(3,1));

        pinField = new JTextField();
        JButton loginBtn = new JButton("Login");

        loginBtn.addActionListener(e -> login());

        pinPanel.add(new JLabel("Enter PIN"));
        pinPanel.add(pinField);
        pinPanel.add(loginBtn);

        // MENU
        JPanel menu = new JPanel(new GridLayout(4,1));

        JButton b1 = new JButton("Balance");
        JButton b2 = new JButton("Deposit");
        JButton b3 = new JButton("Withdraw");
        JButton b4 = new JButton("Exit");

        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);
        b4.addActionListener(e -> System.exit(0));

        menu.add(b1); menu.add(b2); menu.add(b3); menu.add(b4);

        // TRANSACTION
        JPanel trans = new JPanel(new GridLayout(3,1));

        amountField = new JTextField();
        JButton submit = new JButton("Submit");

        submit.addActionListener(this);

        trans.add(new JLabel("Enter Amount"));
        trans.add(amountField);
        trans.add(submit);

        mainPanel.add(pinPanel, "pin");
        mainPanel.add(menu, "menu");
        mainPanel.add(trans, "trans");

        card.show(mainPanel, "pin");
    }

    // LOGIN FROM DB
    void login() {
        try {
            int pin = Integer.parseInt(pinField.getText());

            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM accounts WHERE pin=?"
            );
            ps.setInt(1, pin);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                currentUserId = rs.getInt("id");
                JOptionPane.showMessageDialog(this, "Login Success");
                card.show(mainPanel, "menu");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid PIN");
            }

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    // GET BALANCE
    double getBalance() {
        try {
            PreparedStatement ps = con.prepareStatement(
                "SELECT balance FROM accounts WHERE id=?"
            );
            ps.setInt(1, currentUserId);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                return rs.getDouble("balance");
            }
        } catch(Exception e) {}
        return 0;
    }

    // UPDATE BALANCE
    void updateBalance(double newBalance) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE accounts SET balance=? WHERE id=?"
            );
            ps.setDouble(1, newBalance);
            ps.setInt(2, currentUserId);
            ps.executeUpdate();
        } catch(Exception e) {}
    }

    // ACTIONS
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if(cmd.equals("Balance")) {
            double bal = getBalance();
            JOptionPane.showMessageDialog(this, "Balance: ₹" + bal);
        }

        else if(cmd.equals("Deposit")) {
            action = "deposit";
            card.show(mainPanel, "trans");
        }

        else if(cmd.equals("Withdraw")) {
            action = "withdraw";
            card.show(mainPanel, "trans");
        }

        else if(cmd.equals("Submit")) {
            double amt = Double.parseDouble(amountField.getText());
            double bal = getBalance();

            if(action.equals("deposit")) {
                bal += amt;
                updateBalance(bal);
                JOptionPane.showMessageDialog(this, "Deposited!");
            }
            else {
                if(amt <= bal) {
                    bal -= amt;
                    updateBalance(bal);
                    JOptionPane.showMessageDialog(this, "Withdrawn!");
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient Balance");
                }
            }

            card.show(mainPanel, "menu");
        }
    }

    public static void main(String[] args) {
        new ATMWithDB();
    }
}
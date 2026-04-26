package com.dairy.ui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import com.dairy.db.DBConnection;

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginFrame() {
        setTitle("Dairy Farm - Secure Login");
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(245, 246, 250));

        ShadowPanel card = new ShadowPanel(35);
        card.setPreferredSize(new Dimension(400, 480));
        card.setLayout(new GridLayout(6, 1, 10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel lblTitle = new JLabel("S Dairy Farm", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        card.add(lblTitle);

        txtUser = new JTextField("");
        txtUser.setBorder(BorderFactory.createTitledBorder("Username"));
        card.add(txtUser);

        txtPass = new JPasswordField("");
        txtPass.setBorder(BorderFactory.createTitledBorder("Password"));
        card.add(txtPass);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBackground(new Color(33, 37, 41));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        card.add(btnLogin);

        btnLogin.addActionListener(e -> handleLogin());

        add(card);
        setVisible(true);
    }

    private void handleLogin() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        try {
            Connection con = DBConnection.getConnection();
            if (con != null) {
                String sql = "SELECT * FROM login WHERE username=? AND password=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, user);
                pst.setString(2, pass);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    openDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credentials");
                }
                con.close();
            } else {
                // Fallback for Demo purposes
                if(user.equals("admin") && pass.equals("123")) openDashboard();
                else JOptionPane.showMessageDialog(this, "DB Offline & Wrong Login");
            }
        } catch (Exception ex) {
            if(user.equals("admin") && pass.equals("123")) openDashboard();
            else ex.printStackTrace();
        }
    }

    private void openDashboard() {
        new Dashboard().setVisible(true);
        this.dispose();
    }
}
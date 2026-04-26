package com.dairy.ui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import com.dairy.db.DBConnection;

public class MemberPanel extends JPanel {
    private JTextField txtName, txtAddress, txtPhone;
    private JComboBox<String> cbGender;

    public MemberPanel() {
        setLayout(new GridBagLayout());
        setOpaque(false);

        ShadowPanel card = new ShadowPanel(30);
        card.setPreferredSize(new Dimension(500, 480));
        card.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblHeader = new JLabel("FARMER REGISTRATION");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblHeader, gbc);

        gbc.gridwidth = 1;
        addFormRow("Full Name:", txtName = new JTextField(15), card, gbc, 1);
        addFormRow("Address:", txtAddress = new JTextField(15), card, gbc, 2);
        addFormRow("Phone Number:", txtPhone = new JTextField(15), card, gbc, 3);
        
        gbc.gridy = 4; gbc.gridx = 0; card.add(new JLabel("Gender:"), gbc);
        cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        gbc.gridx = 1; card.add(cbGender, gbc);

        JButton btnSave = new JButton("SAVE FARMER DETAILS");
        btnSave.setBackground(new Color(41, 128, 185));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setPreferredSize(new Dimension(0, 45));
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 15, 10, 15);
        card.add(btnSave, gbc);

        btnSave.addActionListener(e -> saveToDatabase());
        add(card);
    }

    private void addFormRow(String label, JTextField field, JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridy = row; gbc.gridx = 0; panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; panel.add(field, gbc);
    }

   private void saveToDatabase() {
    String name = txtName.getText().trim();
    String phone = txtPhone.getText().trim();
    String address = txtAddress.getText().trim();

    // 1. Check for Empty Name
    if(name.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter a Name");
        return;
    }

    // 2. VALIDATION: Check if phone is exactly 10 digits and numeric
    // Matches: Start, 0-9 exactly 10 times, End
    if(!phone.matches("^[0-9]{10}$")) {
        JOptionPane.showMessageDialog(this, 
            "Invalid Phone Number!\n- Must be exactly 10 digits\n- No alphabets or symbols allowed", 
            "Input Error", 
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    String sql = "INSERT INTO members (name, address, phone, gender) VALUES (?, ?, ?, ?)";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {
        
        pst.setString(1, name);
        pst.setString(2, address);
        pst.setString(3, phone);
        pst.setString(4, cbGender.getSelectedItem().toString());

        pst.executeUpdate();
        JOptionPane.showMessageDialog(this, "Farmer Registered Successfully!");
        
        // Clear fields
        txtName.setText(""); txtAddress.setText(""); txtPhone.setText("");

    } catch (SQLException ex) {
        // 3. DATABASE CHECK: Handle the 'Unique Constraint' violation
        if (ex.getErrorCode() == 1062) { // 1062 is the MySQL error code for Duplicate Entry
            JOptionPane.showMessageDialog(this, 
                "Error: This phone number is already registered to another farmer!", 
                "Duplicate Entry", 
                JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }
}
}
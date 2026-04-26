package com.dairy.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import com.dairy.db.DBConnection;
import java.util.HashMap;

public class CattleManagementPanel extends JPanel {
    private JTextField txtTag, txtBreed, txtAge;
    private JComboBox<String> cbFarmers, cbCattleType;
    private HashMap<String, Integer> farmerMap = new HashMap<>(); 

    public CattleManagementPanel() {
        setLayout(new GridBagLayout());
        setOpaque(false);

        ShadowPanel card = new ShadowPanel(30);
        card.setPreferredSize(new Dimension(500, 550)); // Increased height for new field
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblHeader = new JLabel("CATTLE REGISTRATION");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblHeader, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        card.add(new JLabel("Select Owner:"), gbc);
        cbFarmers = new JComboBox<>();
        gbc.gridx = 1;
        card.add(cbFarmers, gbc);

        addFormRow("Tag Number:", txtTag = new JTextField(15), card, gbc, 2);
        
        // NEW: Cattle Type Selection
        gbc.gridy = 3; gbc.gridx = 0;
        card.add(new JLabel("Cattle Type:"), gbc);
        cbCattleType = new JComboBox<>(new String[]{"Cow", "Buffalo"});
        gbc.gridx = 1;
        card.add(cbCattleType, gbc);

        addFormRow("Breed:", txtBreed = new JTextField(15), card, gbc, 4);
        addFormRow("Age (Years):", txtAge = new JTextField(15), card, gbc, 5);

        JButton btnSave = new JButton("ADD CATTLE TO FARMER");
        btnSave.setBackground(new Color(41, 128, 185));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setPreferredSize(new Dimension(0, 45));
        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 15, 10, 15);
        card.add(btnSave, gbc);
        
        btnSave.addActionListener(e -> saveCattle());
        add(card);
        
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadFarmers();
            }
        });
        loadFarmers(); 
    }

    private void addFormRow(String label, JTextField field, JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridy = row; gbc.gridx = 0; panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; panel.add(field, gbc);
    }

    public void loadFarmers() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT member_id, name FROM members ORDER BY member_id DESC")) {
            cbFarmers.removeAllItems();
            farmerMap.clear(); 
            while (rs.next()) {
                int id = rs.getInt("member_id");
                String name = rs.getString("name");
                String display = id + " - " + name;
                cbFarmers.addItem(display);
                farmerMap.put(display, id);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void saveCattle() {
    // 1. Get and trim inputs
    String selected = (String) cbFarmers.getSelectedItem();
    String tagNum = txtTag.getText().trim();
    String type = (String) cbCattleType.getSelectedItem();
    String breed = txtBreed.getText().trim();
    String ageStr = txtAge.getText().trim();

    // 2. PRE-SUBMISSION VALIDATION (The "Firewall")
    // This stops the ID from increasing because the DB isn't contacted yet
    if (selected == null || tagNum.isEmpty() || breed.isEmpty() || ageStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "All fields are required!", "Input Error", JOptionPane.WARNING_MESSAGE);
        return;
    }

    int age;
    try {
        age = Integer.parseInt(ageStr);
        if (age < 0 || age > 30) { // Practical sanity check
            JOptionPane.showMessageDialog(this, "Please enter a valid age (0-30).", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Age must be a valid number!", "Input Error", JOptionPane.ERROR_MESSAGE);
        return; // STOP: Won't increase ID
    }

    // 3. DATABASE OPERATION (Only runs if data is 100% valid)
    String sql = "INSERT INTO cattle (tag_number, cattle_type, breed, age, member_id) VALUES (?, ?, ?, ?, ?)";
    
    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {
        
        int farmerId = farmerMap.get(selected);
        pst.setString(1, tagNum);
        pst.setString(2, type);
        pst.setString(3, breed);
        pst.setInt(4, age);
        pst.setInt(5, farmerId);
        
        pst.executeUpdate();
        
        JOptionPane.showMessageDialog(this, "Cattle registered successfully!");
        
        // Clear fields on success
        txtTag.setText(""); 
        txtBreed.setText(""); 
        txtAge.setText("");
        
    } catch (SQLException ex) {
        if (ex.getErrorCode() == 1062) { // Duplicate Entry error code
            JOptionPane.showMessageDialog(this, "Tag Number '" + tagNum + "' already exists!", "Duplicate Tag", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}
}
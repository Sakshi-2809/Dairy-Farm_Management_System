package com.dairy.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import com.dairy.db.DBConnection;

public class CollectionPanel extends JPanel {
    private JComboBox<String> cbMembers, cbSession, cbType;
    private JTextField txtLiter, txtFat, txtRate;
    private JLabel lblCalculatedTotal;

    public CollectionPanel() {
        setLayout(new GridBagLayout());
        setOpaque(false);

        ShadowPanel card = new ShadowPanel(30);
        card.setPreferredSize(new Dimension(500, 600)); // Adjusted height
        card.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblHeader = new JLabel("DAILY MILK COLLECTION");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblHeader, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        card.add(new JLabel("Select Member:"), gbc);
        cbMembers = new JComboBox<>();
        gbc.gridx = 1;
        card.add(cbMembers, gbc);

        // NEW: Session & Type Selection
        gbc.gridy = 2; gbc.gridx = 0; card.add(new JLabel("Session:"), gbc);
        cbSession = new JComboBox<>(new String[]{"Morning", "Evening"});
        gbc.gridx = 1; card.add(cbSession, gbc);

        gbc.gridy = 3; gbc.gridx = 0; card.add(new JLabel("Cattle Type:"), gbc);
        cbType = new JComboBox<>(new String[]{"Cow", "Buffalo"});
        gbc.gridx = 1; card.add(cbType, gbc);

        addFormRow("Liters Collected:", txtLiter = new JTextField(15), card, gbc, 4);
        addFormRow("Fat Percentage (%):", txtFat = new JTextField(15), card, gbc, 5);
        addFormRow("Rate per Liter (₹):", txtRate = new JTextField(15), card, gbc, 6);

        gbc.gridy = 7; gbc.gridx = 0;
        card.add(new JLabel("Estimated Total:"), gbc);
        lblCalculatedTotal = new JLabel("₹ 0.00");
        lblCalculatedTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCalculatedTotal.setForeground(new Color(39, 174, 96)); 
        gbc.gridx = 1;
        card.add(lblCalculatedTotal, gbc);

        JButton btnSave = new JButton("SAVE COLLECTION ENTRY");
        btnSave.setBackground(new Color(41, 128, 185));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setPreferredSize(new Dimension(0, 45));
        
        gbc.gridy = 8; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 15, 15, 15);
        card.add(btnSave, gbc);

        btnSave.addActionListener(e -> saveCollection());
        add(card);

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) { loadMembers(); }
        });
        loadMembers();
    }

    private void loadMembers() {
        cbMembers.removeAllItems();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT member_id, name FROM members ORDER BY member_id DESC")) {
            while (rs.next()) {
                cbMembers.addItem(rs.getInt("member_id") + " - " + rs.getString("name"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addFormRow(String label, JTextField field, JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridy = row; gbc.gridx = 0; panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; panel.add(field, gbc);
    }

    private void saveCollection() {
        String selected = (String) cbMembers.getSelectedItem();
        if(selected == null || txtLiter.getText().isEmpty() || txtRate.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try {
            int mid = Integer.parseInt(selected.split(" - ")[0]);
            double liters = Double.parseDouble(txtLiter.getText());
            double fat = Double.parseDouble(txtFat.getText());
            double rate = Double.parseDouble(txtRate.getText());
            String session = (String) cbSession.getSelectedItem();
            String type = (String) cbType.getSelectedItem();
            double total = liters * rate;

            String sql = "INSERT INTO daily_collection (member_id, session, cattle_type, liters, fat_percent, rate_per_ltr, total_amount, payment_status) VALUES (?, ?, ?, ?, ?, ?, ?, 'Pending')";
            
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, mid);
                pst.setString(2, session);
                pst.setString(3, type);
                pst.setDouble(4, liters);
                pst.setDouble(5, fat);
                pst.setDouble(6, rate);
                pst.setDouble(7, total);

                pst.executeUpdate();
                lblCalculatedTotal.setText("₹ " + String.format("%.2f", total));
                JOptionPane.showMessageDialog(this, "Entry Saved!");
                txtLiter.setText(""); txtFat.setText(""); txtRate.setText("");
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }
}
package com.dairy.ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import com.dairy.db.DBConnection;

public class PaymentPanel extends JPanel {
    private JComboBox<String> nameCombo, idCombo;
    private JTextPane billPreview; 
    private JButton btnGenerateBill, btnConfirmPayment;
    private double currentBillAmount = 0;

    public PaymentPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. HEADER
        JLabel title = new JLabel("Smart Billing & Settlement");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        // 2. LEFT PANEL: Selection Filters
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameCombo = new JComboBox<>();
        idCombo = new JComboBox<>();
        
        nameCombo.addActionListener(e -> filterIdsByName());

        btnGenerateBill = new JButton("View Invoice");
        btnGenerateBill.setBackground(new Color(41, 128, 185));
        btnGenerateBill.setForeground(Color.WHITE);
        btnGenerateBill.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGenerateBill.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGenerateBill.addActionListener(e -> generateBill());

        btnConfirmPayment = new JButton("Complete Payment");
        btnConfirmPayment.setBackground(new Color(39, 174, 96));
        btnConfirmPayment.setForeground(Color.WHITE);
        btnConfirmPayment.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConfirmPayment.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConfirmPayment.setEnabled(false);
        btnConfirmPayment.addActionListener(e -> processPayment());

        gbc.gridx = 0; gbc.gridy = 0; leftPanel.add(new JLabel("Step 1: Select Name"), gbc);
        gbc.gridx = 0; gbc.gridy = 1; leftPanel.add(nameCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 2; leftPanel.add(new JLabel("Step 2: Verify ID"), gbc);
        gbc.gridx = 0; gbc.gridy = 3; leftPanel.add(idCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 4; leftPanel.add(Box.createVerticalStrut(20), gbc);
        gbc.gridx = 0; gbc.gridy = 5; leftPanel.add(btnGenerateBill, gbc);
        gbc.gridx = 0; gbc.gridy = 6; leftPanel.add(btnConfirmPayment, gbc);

        add(leftPanel, BorderLayout.WEST);

        // 3. CENTER: Receipt Card
        ShadowPanel receiptCard = new ShadowPanel(30);
        receiptCard.setLayout(new BorderLayout());
        receiptCard.setBackground(Color.WHITE);
        
        billPreview = new JTextPane();
        billPreview.setEditable(false);
        billPreview.setFont(new Font("Monospaced", Font.BOLD, 14));

        StyledDocument doc = billPreview.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);

        JScrollPane scroll = new JScrollPane(billPreview);
        scroll.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        receiptCard.add(scroll, BorderLayout.CENTER);

        add(receiptCard, BorderLayout.CENTER);

        // --- REFRESH TRIGGER ---
        // This makes sure the list updates every time the panel is shown
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadFarmers();
            }
        });

        loadFarmers(); 
    }

    public void loadFarmers() {
        String currentSelection = (String) nameCombo.getSelectedItem();
        nameCombo.removeAllItems();
        idCombo.removeAllItems(); // Clear ID combo to keep data in sync
        
        try (Connection con = DBConnection.getConnection(); 
             Statement st = con.createStatement(); 
             ResultSet rs = st.executeQuery("SELECT DISTINCT name FROM members ORDER BY name")) {
            while(rs.next()) {
                nameCombo.addItem(rs.getString("name"));
            }
            if (currentSelection != null) nameCombo.setSelectedItem(currentSelection);
        } catch(Exception e) { 
            e.printStackTrace(); 
        }
    }

    private void filterIdsByName() {
        String selectedName = (String) nameCombo.getSelectedItem();
        if (selectedName == null) return;
        
        idCombo.removeAllItems();
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement("SELECT member_id FROM members WHERE name = ?")) {
            ps.setString(1, selectedName);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                idCombo.addItem(String.valueOf(rs.getInt("member_id")));
            }
        } catch(Exception e) { 
            e.printStackTrace(); 
        }
    }

    private void generateBill() {
        String name = (String) nameCombo.getSelectedItem();
        String id = (String) idCombo.getSelectedItem();
        
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Please select a valid Farmer.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("              DAIRY PRO SYSTEM            \n");
        sb.append("            TRANSACTION RECEIPT           \n");
        sb.append("==========================================\n\n");
        sb.append(" FARMER NAME : ").append(name.toUpperCase()).append("\n");
        sb.append(" MEMBER ID   : ").append(id).append("\n");
        sb.append(" DATE        : ").append(new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(new java.util.Date())).append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format(" %-15s %-10s %-10s\n", "COLLECTION", "LITERS", "AMOUNT"));
        sb.append("------------------------------------------\n");

        double totalL = 0, totalA = 0;
        String sql = "SELECT DATE(collection_date), liters, total_amount FROM daily_collection " +
                     "WHERE member_id = ? AND payment_status = 'Pending'";

        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();
            
            while(rs.next()) {
                double l = rs.getDouble(2);
                double a = rs.getDouble(3);
                totalL += l; totalA += a;
                sb.append(String.format(" %-15s %-10.2f ₹%-10.2f\n", rs.getString(1), l, a));
            }

            if(totalL > 0) {
                sb.append("------------------------------------------\n");
                sb.append(String.format(" TOTAL MILK VOLUME : %.2f Ltrs\n", totalL));
                sb.append(String.format(" NET PAYABLE CASH  : ₹%.2f\n", totalA));
                sb.append("------------------------------------------\n\n");
                sb.append("       AUTHORIZED ADMIN SIGNATURE         \n\n");
                sb.append("==========================================\n");
                
                billPreview.setText(sb.toString());
                currentBillAmount = totalA;
                btnConfirmPayment.setEnabled(true);
            } else {
                billPreview.setText("\n\n\n[ NO PENDING DUES FOUND ]\nCheck if payments were already cleared.");
                btnConfirmPayment.setEnabled(false);
            }
        } catch(Exception e) { 
            e.printStackTrace(); 
        }
    }

    private void processPayment() {
        String id = (String) idCombo.getSelectedItem();
        int confirm = JOptionPane.showConfirmDialog(this, "Confirm payment of ₹" + currentBillAmount + "?", "Verify Action", JOptionPane.YES_NO_OPTION);
        
        if(confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection(); 
                 PreparedStatement ps = con.prepareStatement("UPDATE daily_collection SET payment_status = 'Paid' WHERE member_id = ? AND payment_status = 'Pending'")) {
                ps.setInt(1, Integer.parseInt(id));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Payment Successful.");
                billPreview.setText("\n\n\n[ BILL SETTLED SUCCESSFULLY ]");
                btnConfirmPayment.setEnabled(false);
            } catch(Exception e) { 
                e.printStackTrace(); 
            }
        }
    }
}
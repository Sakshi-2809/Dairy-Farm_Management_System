package com.dairy.ui;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.dairy.db.DBConnection;

public class Dashboard extends JFrame {
    private JPanel mainContentArea;
    private CardLayout cardLayout;
    private Color sidebarColor = new Color(33, 37, 41);
    private Color activeAccent = new Color(41, 128, 185);
    private Color bgBody = new Color(248, 249, 250); 
    
    private JPanel reportScreen; 
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JLabel lblReportTitle;

    // Dynamic Buttons
    private JButton btnEdit, btnDelete, btnClose, btnRestore;

    private ArrayList<JButton> navButtons = new ArrayList<>();
    private MemberPanel memberPanel;
    private CattleManagementPanel cattlePanel;
    private PaymentPanel paymentPanel; 
    private CollectionPanel collectionPanel;
    private CollectionReportPanel collectionReportPanel;      

    public Dashboard() {
        setTitle("Dairy Farm Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        getContentPane().setBackground(bgBody);
        setLayout(new BorderLayout());

        // 1. SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(30, 15, 30, 15));

        JPanel sideTop = new JPanel(new GridLayout(2, 1));
        sideTop.setOpaque(false);
        
        JLabel lblLogo = new JLabel("S DAIRY FARM");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        sideTop.add(lblLogo);

        String today = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"));
        JLabel lblDate = new JLabel("System Active: " + today);
        lblDate.setForeground(new Color(150, 150, 150));
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sideTop.add(lblDate);
        
        sidebar.add(sideTop, BorderLayout.NORTH);

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.add(Box.createVerticalStrut(40));

        String[] navItems = {"Dashboard", "Farmer Registry", "Cattle Inventory", "Milk Collection", "Payments & Billing", "Collection Report", "Deleted History", "Logout"};
        for (String item : navItems) {
            JButton btn = createSidebarBtn(item);
            navButtons.add(btn);
            navPanel.add(btn);
            navPanel.add(Box.createVerticalStrut(8));
        }
        sidebar.add(navPanel, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);

        // 2. MAIN CONTENT AREA
        cardLayout = new CardLayout();
        mainContentArea = new JPanel(cardLayout);
        mainContentArea.setBackground(bgBody);
        mainContentArea.setBorder(new EmptyBorder(20, 20, 20, 20)); 
        
        memberPanel = new MemberPanel();
        cattlePanel = new CattleManagementPanel();
        paymentPanel = new PaymentPanel();
        collectionPanel = new CollectionPanel(); 
        collectionReportPanel = new CollectionReportPanel(); 
        reportScreen = createReportScreen(); 

        mainContentArea.add(createOverviewPanel(), "Dashboard");
        mainContentArea.add(reportScreen, "ReportView"); 
        mainContentArea.add(memberPanel, "Farmer Registry");
        mainContentArea.add(cattlePanel, "Cattle Inventory");
        mainContentArea.add(collectionPanel, "Milk Collection");
        mainContentArea.add(paymentPanel, "Payments & Billing");
        mainContentArea.add(collectionReportPanel, "Collection Report");

        add(mainContentArea, BorderLayout.CENTER);
        updateSidebarStyle("Dashboard");
    }

    private void switchScreen(String name) {
        updateSidebarStyle(name);
        
        // Reset button states for every switch to ensure UI consistency
        btnEdit.setVisible(true);
        btnRestore.setVisible(false);

        if (name.equals("Dashboard")) {
            mainContentArea.remove(0); 
            mainContentArea.add(createOverviewPanel(), "Dashboard", 0);
            cardLayout.show(mainContentArea, name);
        } 
        else if (name.equals("Collection Report")) {
            collectionReportPanel.refreshData(); 
            cardLayout.show(mainContentArea, name);
        }
        else if (name.equals("Deleted History")) {
            btnEdit.setVisible(false);
            btnRestore.setVisible(true);
            loadDeletedFarmerData();
            cardLayout.show(mainContentArea, "ReportView");
        }
        else {
            cardLayout.show(mainContentArea, name);
        }
        mainContentArea.revalidate();
        mainContentArea.repaint();
    }

    private JPanel createReportScreen() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setOpaque(false);

        lblReportTitle = new JLabel("Report Detail");
        lblReportTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        panel.add(lblReportTitle, BorderLayout.NORTH);

        ShadowPanel tableCard = new ShadowPanel(20);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableModel = new DefaultTableModel() { @Override public boolean isCellEditable(int r, int c) { return false; } };
        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(40);
        reportTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        footer.setOpaque(false);

        btnRestore = createStyledBtn("Restore Record", new Color(39, 174, 96));
        btnEdit = createStyledBtn("Edit Record", new Color(41, 128, 185));
        btnDelete = createStyledBtn("Delete Record", new Color(192, 57, 43));
        btnClose = createStyledBtn("Close Report", new Color(52, 73, 94));

        btnRestore.setVisible(false); // Default hidden

        btnRestore.addActionListener(e -> restoreFarmer());
        btnEdit.addActionListener(e -> editSelectedRecord());
        btnDelete.addActionListener(e -> deleteSelectedRecord());
        btnClose.addActionListener(e -> cardLayout.show(mainContentArea, "Dashboard"));

        footer.add(btnRestore);
        footer.add(btnEdit); 
        footer.add(btnDelete); 
        footer.add(btnClose);
        
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void restoreFarmer() {
        int row = reportTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a record to restore!"); return; }
        String id = reportTable.getValueAt(row, 0).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this, "Move this farmer back to active registry?", "Restore", JOptionPane.YES_NO_OPTION);
        if(confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "INSERT INTO members (member_id, name, address, phone, gender) SELECT member_id, name, address, phone, gender FROM deleted_members WHERE member_id = ?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, id);
                pst.executeUpdate();
                executeSQL_NoMsg("DELETE FROM deleted_members WHERE member_id = ?", id);
                loadDeletedFarmerData();
                JOptionPane.showMessageDialog(this, "Farmer Restored Successfully!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    private void executeSQL(String sql, Object... params) {
        try (Connection con = DBConnection.getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) pst.setObject(i + 1, params[i]);
            pst.executeUpdate(); JOptionPane.showMessageDialog(this, "Success: Database Updated!");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage()); }
    }

    private void executeSQL_NoMsg(String sql, Object... params) throws Exception {
        try (Connection con = DBConnection.getConnection(); PreparedStatement pst = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) pst.setObject(i + 1, params[i]);
            pst.executeUpdate();
        }
    }

    private JPanel createOverviewPanel() {
        JPanel container = new JPanel(new BorderLayout(25, 25));
        container.setOpaque(false);

        JLabel lblContext = new JLabel("Dashboard Overview");
        lblContext.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblContext.setForeground(new Color(44, 62, 80));
        container.add(lblContext, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 20));
        statsPanel.setOpaque(false);

        double pending = getDbSum("SELECT COALESCE(SUM(total_amount), 0) FROM daily_collection WHERE UPPER(payment_status) LIKE 'PENDING%'");
        double paid = getDbSum("SELECT COALESCE(SUM(total_amount), 0) FROM daily_collection WHERE UPPER(payment_status) LIKE 'PAID%'");
        double totalLtrs = getDbSum("SELECT COALESCE(SUM(liters), 0) FROM daily_collection");

        JPanel card1 = createStatCard("TOTAL FARMERS", getDbCount("SELECT COUNT(*) FROM members") + " Reg.", activeAccent);
        JPanel card2 = createStatCard("TOTAL CATTLE", getDbCount("SELECT COUNT(*) FROM cattle") + " Ani.", new Color(230, 126, 34));
        JPanel card3 = createStatCard("TOTAL MILK", String.format("%.1f", totalLtrs) + " Ltrs", new Color(39, 174, 96));
        JPanel card4 = createStatCard("FINANCIAL SUMMARY", 
            "<html>Unpaid: <span style='color:#e74c3c;'>₹" + String.format("%.2f", pending) + "</span><br>Paid: <span style='color:#27ae60;'>₹" + String.format("%.2f", paid) + "</span></html>", 
            new Color(142, 68, 173));

        card1.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { lblReportTitle.setText("Farmer Directory"); loadFarmerData(); cardLayout.show(mainContentArea, "ReportView"); } });
        card2.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { lblReportTitle.setText("Cattle Inventory"); loadCattleData(); cardLayout.show(mainContentArea, "ReportView"); } });
        card3.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { lblReportTitle.setText("Collection History"); loadMilkData(); cardLayout.show(mainContentArea, "ReportView"); } });
        card4.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { lblReportTitle.setText("Full Settlement Ledger"); loadUniversalPaymentReport(); cardLayout.show(mainContentArea, "ReportView"); } });

        statsPanel.add(card1); statsPanel.add(card2); statsPanel.add(card3); statsPanel.add(card4);
        
        JPanel centerContent = new JPanel(new BorderLayout(0, 20));
        centerContent.setOpaque(false);
        centerContent.add(statsPanel, BorderLayout.NORTH);

        ShadowPanel chartCard = new ShadowPanel(25);
        chartCard.setLayout(new BorderLayout());
        chartCard.setBackground(Color.WHITE);
        chartCard.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblChartTitle = new JLabel("Weekly Collection Trends (Volume)");
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblChartTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        chartCard.add(lblChartTitle, BorderLayout.NORTH);
        chartCard.add(new QuickStatsChart(), BorderLayout.CENTER);
        
        centerContent.add(chartCard, BorderLayout.CENTER);
        container.add(centerContent, BorderLayout.CENTER);

        return container;
    }

    class QuickStatsChart extends JPanel {
        private double[] data = new double[7];
        private String[] days = new String[7]; 
        private Color barColor = new Color(52, 152, 219);

        public QuickStatsChart() {
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            loadWeeklyData();
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { switchScreen("Collection Report"); }
            });
        }

        private void loadWeeklyData() {
            java.time.LocalDate today = java.time.LocalDate.now();
            for (int i = 0; i < 7; i++) {
                java.time.LocalDate date = today.minusDays(6 - i);
                days[i] = date.getDayOfWeek().name().substring(0, 3);
                data[i] = 0; 
            }
            String sql = "SELECT DATE(collection_date) as d, SUM(liters) FROM daily_collection " +
                         "WHERE collection_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                         "GROUP BY d ORDER BY d ASC";
            try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while(rs.next()) {
                    Date dbDate = rs.getDate(1);
                    double totalLiters = rs.getDouble(2);
                    for (int i = 0; i < 7; i++) {
                        java.time.LocalDate windowDate = today.minusDays(6 - i);
                        if (dbDate.toLocalDate().equals(windowDate)) { data[i] = totalLiters; break; }
                    }
                }
            } catch(Exception e) { e.printStackTrace(); }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), p = 40;
            if(w < 100 || h < 100) return;
            int barW = (w - (p * 2)) / 7 - 15;
            double max = 5.0; 
            for(double d : data) if(d > max) max = d;
            max *= 1.2;
            for (int i = 0; i < 7; i++) {
                int barH = (int) ((data[i] / max) * (h - p * 2));
                int x = p + i * (barW + 15);
                int y = h - p - barH;
                g2.setColor(new Color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 30));
                g2.fillRoundRect(x + 2, y + 2, barW, barH, 10, 10); 
                g2.setColor(barColor);
                g2.fillRoundRect(x, y, barW, barH, 10, 10);
                g2.setColor(new Color(127, 140, 141));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString(days[i], x + (barW/2) - 12, h - 15);
            }
        }
    }

    private void editSelectedRecord() {
        int row = reportTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a record first!"); return; }
        String title = lblReportTitle.getText();
        String id = reportTable.getValueAt(row, 0).toString();
        if (title.contains("Farmer") && !title.contains("Archived")) {
            JTextField nameFld = new JTextField(reportTable.getValueAt(row, 1).toString());
            JTextField phoneFld = new JTextField(reportTable.getValueAt(row, 2).toString());
            JTextField addrFld = new JTextField(reportTable.getValueAt(row, 3).toString());
            Object[] message = { "Full Name:", nameFld, "Phone:", phoneFld, "Address:", addrFld };
            int option = JOptionPane.showConfirmDialog(this, message, "Update Farmer", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) { executeSQL("UPDATE members SET name=?, phone=?, address=? WHERE member_id=?", nameFld.getText(), phoneFld.getText(), addrFld.getText(), id); loadFarmerData(); }
        } else if (title.contains("Cattle")) {
            JTextField tagFld = new JTextField(reportTable.getValueAt(row, 1).toString());
            JTextField breedFld = new JTextField(reportTable.getValueAt(row, 2).toString());
            Object[] message = { "Tag Number:", tagFld, "Breed:", breedFld };
            int option = JOptionPane.showConfirmDialog(this, message, "Update Cattle", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) { executeSQL("UPDATE cattle SET tag_number=?, breed=? WHERE id=?", tagFld.getText(), breedFld.getText(), id); loadCattleData(); }
        } else if (title.contains("Collection") || title.contains("History") || title.contains("Settlement")) {
            JTextField literFld = new JTextField(reportTable.getValueAt(row, 2).toString());
            Object[] message = { "New Liters:", literFld };
            int option = JOptionPane.showConfirmDialog(this, message, "Update Milk Entry", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) { executeSQL("UPDATE daily_collection SET liters=?, total_amount = liters * rate_per_ltr WHERE id=?", literFld.getText(), id); if(title.contains("Settlement")) loadUniversalPaymentReport(); else loadMilkData(); }
        }
    }

    private void deleteSelectedRecord() {
        int row = reportTable.getSelectedRow();
        if(row == -1) { JOptionPane.showMessageDialog(this, "Please select a row first!"); return; }
        String id = reportTable.getValueAt(row, 0).toString();
        String currentReport = lblReportTitle.getText();
        if(currentReport.contains("Farmer") && !currentReport.contains("Archived")) { 
            int confirm = JOptionPane.showConfirmDialog(this, "Archive this farmer?", "Archive", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                try (Connection con = DBConnection.getConnection()) {
                    String archiveSQL = "INSERT INTO deleted_members (member_id, name, address, phone, gender) SELECT member_id, name, address, phone, gender FROM members WHERE member_id = ?";
                    PreparedStatement pst = con.prepareStatement(archiveSQL); pst.setString(1, id); pst.executeUpdate();
                    executeSQL_NoMsg("DELETE FROM members WHERE member_id = ?", id); loadFarmerData();
                    JOptionPane.showMessageDialog(this, "Farmer Archived.");
                } catch (Exception ex) { ex.printStackTrace(); }
            }
            return;
        }
        String table = currentReport.contains("Cattle") ? "cattle" : (currentReport.contains("Archived") ? "deleted_members" : "daily_collection");
        String col = table.equals("deleted_members") ? "member_id" : "id";
        int confirm = JOptionPane.showConfirmDialog(this, "Confirm permanent deletion?", "Warning", JOptionPane.YES_NO_OPTION);
        if(confirm == JOptionPane.YES_OPTION) { executeSQL("DELETE FROM " + table + " WHERE " + col + " = ?", id); if(currentReport.contains("Archived")) loadDeletedFarmerData(); else if(table.equals("daily_collection")) { if(currentReport.contains("Settlement")) loadUniversalPaymentReport(); else loadMilkData(); } else if(table.equals("cattle")) loadCattleData(); }
    }

    private void loadUniversalPaymentReport() {
        tableModel.setColumnIdentifiers(new String[]{"ID", "Farmer Name", "Liters", "Amount (₹)", "Status"});
        tableModel.setRowCount(0);
        String sql = "SELECT dc.id, IFNULL(m.name, '--- DELETED ---'), dc.liters, dc.total_amount, dc.payment_status FROM daily_collection dc LEFT JOIN members m ON CAST(dc.member_id AS CHAR) = CAST(m.member_id AS CHAR) ORDER BY dc.collection_date DESC";
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while(rs.next()) { String statusText = (rs.getString(5) != null && rs.getString(5).equalsIgnoreCase("Paid")) ? "✅ SETTLED" : "❌ UNPAID"; tableModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getDouble(3), "₹ " + String.format("%.2f", rs.getDouble(4)), statusText}); }
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void loadFarmerData() {
        tableModel.setColumnIdentifiers(new String[]{"ID", "Name", "Phone", "Address", "Gender"});
        tableModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT member_id, name, phone, address, gender FROM members")) {
            while(rs.next()) tableModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)});
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void loadCattleData() {
        tableModel.setColumnIdentifiers(new String[]{"ID", "Tag #", "Breed", "Age", "Owner"});
        tableModel.setRowCount(0);
        String sql = "SELECT c.id, c.tag_number, c.breed, c.age, IFNULL(m.name, 'Unknown') FROM cattle c LEFT JOIN members m ON CAST(c.member_id AS CHAR) = CAST(m.member_id AS CHAR)";
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while(rs.next()) tableModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5)});
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void loadMilkData() {
        tableModel.setColumnIdentifiers(new String[]{"ID", "Date", "Farmer Name", "Liters", "Amount (₹)"});
        tableModel.setRowCount(0);
        String sql = "SELECT dc.id, dc.collection_date, IFNULL(m.name, '--- DELETED ---'), dc.liters, dc.total_amount FROM daily_collection dc LEFT JOIN members m ON CAST(dc.member_id AS CHAR) = CAST(m.member_id AS CHAR) ORDER BY dc.collection_date DESC";
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while(rs.next()) tableModel.addRow(new Object[]{rs.getInt(1), rs.getTimestamp(2), rs.getString(3), rs.getDouble(4), "₹ " + String.format("%.2f", rs.getDouble(5))});
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void loadDeletedFarmerData() {
        tableModel.setColumnIdentifiers(new String[]{"Orig. ID", "Name", "Phone", "Address", "Date Deleted"});
        tableModel.setRowCount(0);
        String sql = "SELECT member_id, name, phone, address, deletion_date FROM deleted_members ORDER BY deletion_date DESC";
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while(rs.next()) tableModel.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getTimestamp(5)});
            lblReportTitle.setText("Archived Farmer Directory");
        } catch(Exception e) { }
    }

    private int getDbCount(String sql) {
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) { if (rs.next()) return rs.getInt(1); } catch (Exception e) { }
        return 0;
    }

    private double getDbSum(String sql) {
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) { if (rs.next()) return rs.getDouble(1); } catch (Exception e) { }
        return 0.0;
    }

    private void updateSidebarStyle(String activeName) {
        for (JButton btn : navButtons) {
            if (btn.getText().equals(activeName)) {
                btn.setForeground(Color.WHITE); btn.setContentAreaFilled(true); btn.setBackground(activeAccent);
            } else {
                btn.setForeground(new Color(200, 200, 200)); btn.setContentAreaFilled(false); btn.setBackground(sidebarColor);
            }
        }
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(250, 45));
        btn.setForeground(new Color(200, 200, 200));
        btn.setBorderPainted(false); btn.setFocusPainted(false); btn.setContentAreaFilled(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> { if (text.equals("Logout")) this.dispose(); else switchScreen(text); });
        return btn;
    }

    private JButton createStyledBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(150, 40));
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13)); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel createStatCard(String title, String value, Color accent) {
        ShadowPanel card = new ShadowPanel(30);
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel strip = new JPanel(); strip.setPreferredSize(new Dimension(8, 0)); strip.setBackground(accent);
        card.add(strip, BorderLayout.WEST);
        JLabel lbl = new JLabel("<html><div style='padding:20px;'><b style='color:gray; font-size:11px;'>" + title + "</b><br><br><span style='font-size:18px; font-weight:bold; color:#2c3e50;'>" + value + "</span></div></html>");
        card.add(lbl, BorderLayout.CENTER);
        return card;
    }
}
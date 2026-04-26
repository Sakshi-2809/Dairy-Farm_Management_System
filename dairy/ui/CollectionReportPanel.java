package com.dairy.ui;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.dairy.db.DBConnection;

public class CollectionReportPanel extends JPanel {
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> viewTypeCombo;
    private JLabel lblStatsLeft, lblStatsRight;

    public CollectionReportPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel title = new JLabel("Milk Collection Analytics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        topPanel.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controls.setOpaque(false);
        viewTypeCombo = new JComboBox<>(new String[]{"Daily Summary", "Monthly Summary", "Top Contributing Farmers"});
        viewTypeCombo.addActionListener(e -> refreshData());
        controls.add(new JLabel("View By: "));
        controls.add(viewTypeCombo);
        topPanel.add(controls, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(35);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        lblStatsLeft = new JLabel("Total Liters: 0.00 L");
        lblStatsRight = new JLabel("Total Amount: ₹ 0.00");
        bottomPanel.add(lblStatsLeft, BorderLayout.WEST);
        bottomPanel.add(lblStatsRight, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshData();
    }

    public void refreshData() {
        String selected = (String) viewTypeCombo.getSelectedItem();
        tableModel.setRowCount(0);
        double totalLtrs = 0, totalCash = 0;
        String sql = "";

        if ("Daily Summary".equals(selected)) {
            // NEW: Added Session and Type to Report Columns
            tableModel.setColumnIdentifiers(new String[]{"Date", "Session", "Type", "Liters", "Amount (₹)"});
            sql = "SELECT DATE(collection_date), session, cattle_type, SUM(liters), SUM(total_amount) " +
                  "FROM daily_collection GROUP BY DATE(collection_date), session, cattle_type ORDER BY DATE(collection_date) DESC";
        } else if ("Monthly Summary".equals(selected)) {
            tableModel.setColumnIdentifiers(new String[]{"Month", "Liters", "Amount (₹)"});
            sql = "SELECT DATE_FORMAT(collection_date, '%M %Y'), SUM(liters), SUM(total_amount) FROM daily_collection GROUP BY 1 ORDER BY MIN(collection_date) DESC";
        } else {
            tableModel.setColumnIdentifiers(new String[]{"Rank", "Farmer", "Liters", "Worth (₹)"});
            sql = "SELECT m.name, SUM(dc.liters), SUM(dc.total_amount) FROM members m LEFT JOIN daily_collection dc ON m.member_id = dc.member_id GROUP BY m.member_id ORDER BY 2 DESC";
        }

        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            int rank = 1;
            while (rs.next()) {
                if ("Daily Summary".equals(selected)) {
                    Object[] row = {rs.getString(1), rs.getString(2), rs.getString(3), String.format("%.2f L", rs.getDouble(4)), "₹ " + String.format("%.2f", rs.getDouble(5))};
                    tableModel.addRow(row);
                    totalLtrs += rs.getDouble(4); totalCash += rs.getDouble(5);
                } else if ("Monthly Summary".equals(selected)) {
                    tableModel.addRow(new Object[]{rs.getString(1), String.format("%.2f L", rs.getDouble(2)), "₹ " + String.format("%.2f", rs.getDouble(3))});
                    totalLtrs += rs.getDouble(2); totalCash += rs.getDouble(3);
                } else {
                    tableModel.addRow(new Object[]{"#" + (rank++), rs.getString(1), String.format("%.2f L", rs.getDouble(2)), "₹ " + String.format("%.2f", rs.getDouble(3))});
                    totalLtrs += rs.getDouble(2); totalCash += rs.getDouble(3);
                }
            }
            lblStatsLeft.setText(String.format("Total: %.2f L", totalLtrs));
            lblStatsRight.setText(String.format("Total: ₹ %.2f", totalCash));
        } catch (Exception e) { e.printStackTrace(); }
    }
}
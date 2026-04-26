package com.dairy.ui;

import javax.swing.*;
import java.awt.*;

public class ShadowPanel extends JPanel {
    private int cornerRadius;
    private int shadowSize = 6; 
    private Color shadowColor = new Color(0, 0, 0, 30); 

    public ShadowPanel(int radius) {
        this.cornerRadius = radius;
        setOpaque(false); 
        setBackground(Color.WHITE); // Default to white, but now changeable
    }

    @Override
    protected void paintComponent(Graphics g) {
        // We don't call super.paintComponent(g) here because we are 
        // painting the background ourselves with rounded corners.
        
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // 1. Paint the Soft Shadow (offset slightly)
        g2.setColor(shadowColor);
        g2.fillRoundRect(3, 3, width - shadowSize, height - shadowSize, cornerRadius, cornerRadius);

        // 2. Paint the Card Body using the setBackground() color
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, width - shadowSize, height - shadowSize, cornerRadius, cornerRadius);

        // 3. Thin Border for definition
        g2.setColor(new Color(220, 220, 220));
        g2.drawRoundRect(0, 0, width - shadowSize - 1, height - shadowSize - 1, cornerRadius, cornerRadius);

        g2.dispose();
    }
}
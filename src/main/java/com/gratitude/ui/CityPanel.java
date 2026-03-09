package com.gratitude.ui;

import com.gratitude.model.JournalEntry;
import com.gratitude.service.JournalService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CityPanel extends JPanel {

    private JournalService service;

    // Colors
    private static final Color SKY_TOP = new Color(10, 10, 40);
    private static final Color SKY_BOTTOM = new Color(30, 30, 80);
    private static final Color GROUND = new Color(20, 20, 20);
    private static final Color MOON = new Color(255, 255, 200);

    // Building colors
    private static final Color[] BUILDING_COLORS = {
        new Color(70, 130, 180),   // steel blue
        new Color(100, 149, 237),  // cornflower
        new Color(72, 61, 139),    // dark slate
        new Color(60, 60, 120),    // navy
        new Color(80, 80, 160),    // medium blue
    };

    private static final Color RUIN_COLOR = new Color(80, 50, 30);
    private static final Color WINDOW_ON = new Color(255, 255, 150);
    private static final Color WINDOW_OFF = new Color(30, 30, 60);

    public CityPanel(JournalService service) {
        this.service = service;
        setPreferredSize(new Dimension(800, 300));
        setBackground(SKY_TOP);
    }

    public void refresh() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Draw sky gradient
        GradientPaint sky = new GradientPaint(0, 0, SKY_TOP, 0, h, SKY_BOTTOM);
        g2.setPaint(sky);
        g2.fillRect(0, 0, w, h);

        // Draw moon
        g2.setColor(MOON);
        g2.fillOval(w - 80, 20, 50, 50);

        // Draw stars
        g2.setColor(new Color(255, 255, 255, 180));
        int[][] stars = {{50,30},{120,20},{200,40},{350,15},{500,25},{620,35},{700,10},{750,30}};
        for (int[] star : stars) {
            g2.fillOval(star[0], star[1], 3, 3);
        }

        // Draw buildings
        List<JournalEntry> entries = service.getEntries();
        int groundY = h - 40;
        int buildingWidth = 55;
        int gap = 10;
        int startX = 20;

        for (int i = 0; i < entries.size() && i < 13; i++) {
            JournalEntry entry = entries.get(i);
            int x = startX + i * (buildingWidth + gap);
            int buildingH = 80 + (i % 5) * 30; // varying heights
            int y = groundY - buildingH;

            if (entry.isMissed()) {
                drawRuin(g2, x, groundY, buildingWidth, buildingH);
            } else {
                drawBuilding(g2, x, y, buildingWidth, buildingH, i);
            }
        }

        // Draw ground
        g2.setColor(GROUND);
        g2.fillRect(0, groundY, w, h - groundY);

        // Draw road line
        g2.setColor(new Color(60, 60, 60));
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{10}, 0));
        g2.drawLine(0, groundY + 20, w, groundY + 20);
    }

    private void drawBuilding(Graphics2D g2, int x, int y, int w, int h, int index) {
        Color color = BUILDING_COLORS[index % BUILDING_COLORS.length];

        // Building body
        g2.setColor(color);
        g2.fillRect(x, y, w, h);

        // Building outline
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(1));
        g2.drawRect(x, y, w, h);

        // Roof detail
        g2.setColor(color.brighter());
        g2.fillRect(x + 5, y - 8, w - 10, 10);

        // Windows
        int rows = h / 20;
        int cols = 2;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int wx = x + 8 + col * 22;
                int wy = y + 10 + row * 18;
                // random-ish window lights
                boolean lit = (index + row + col) % 3 != 0;
                g2.setColor(lit ? WINDOW_ON : WINDOW_OFF);
                g2.fillRect(wx, wy, 12, 8);
            }
        }
    }

    private void drawRuin(Graphics2D g2, int x, int groundY, int w, int fullH) {
        int ruinH = fullH / 3; // collapsed to 1/3 height
        int y = groundY - ruinH;

        // Ruin body
        g2.setColor(RUIN_COLOR);
        g2.fillRect(x, y, w, ruinH);

        // Jagged top (ruins look)
        g2.setColor(RUIN_COLOR.darker());
        int[] xPoints = {x, x+10, x+20, x+30, x+40, x+w, x+w, x};
        int[] yPoints = {y, y-10, y-5, y-15, y-8, y, y+ruinH, y+ruinH};
        g2.fillPolygon(xPoints, yPoints, xPoints.length);

        // Debris on ground
        g2.setColor(new Color(60, 40, 20));
        g2.fillRect(x - 5, groundY - 5, w + 10, 8);

        // X mark
        g2.setColor(new Color(180, 50, 50));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(x + 10, y + 5, x + w - 10, y + ruinH - 5);
        g2.drawLine(x + w - 10, y + 5, x + 10, y + ruinH - 5);
    }
}

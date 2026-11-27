/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.gui;

/**
 *
 * @author Chan Xiao Wen - 404 ERROR
 */
import expiryhero.model.FoodItem;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.List;
import javax.swing.*;

/** A live doughnut chart and legend for the three expiry status categories. */
public class FoodStatusChartPanel extends RoundedPanel {
    private int fresh;
    private int soon;
    private int expired;
    private final JLabel freshLegend = legendLabel();
    private final JLabel soonLegend = legendLabel();
    private final JLabel expiredLegend = legendLabel();
    private final DonutCanvas donut = new DonutCanvas();

    public FoodStatusChartPanel() {
        super(new Color(226, 242, 255), 24);
        setLayout(new BorderLayout(0, 7));
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel title = new JLabel("Food Status Overview");
        title.setFont(Theme.HEADING_FONT);
        title.setForeground(Theme.DARK_GREEN);
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(6, 0));
        center.setOpaque(false);
        donut.setPreferredSize(new Dimension(138, 125));
        center.add(donut, BorderLayout.WEST);

        JPanel legend = new JPanel();
        legend.setOpaque(false);
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.add(Box.createVerticalGlue());
        legend.add(legendRow(Theme.GREEN, freshLegend));
        legend.add(Box.createVerticalStrut(10));
        legend.add(legendRow(Theme.ORANGE, soonLegend));
        legend.add(Box.createVerticalStrut(10));
        legend.add(legendRow(Theme.RED, expiredLegend));
        legend.add(Box.createVerticalGlue());
        center.add(legend, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        refreshLabels();
    }

    public void updateChart(List<FoodItem> foods) {
        fresh = 0;
        soon = 0;
        expired = 0;
        for (FoodItem food : foods) {
            switch (food.getStatus()) {
                case "Fresh": fresh++; break;
                case "Expiring Soon": soon++; break;
                case "Expired": expired++; break;
                default: break;
            }
        }
        refreshLabels();
        donut.repaint();
    }

    private void refreshLabels() {
        int total = fresh + soon + expired;
        freshLegend.setText(InventoryLanguage.t("Fresh")+": " + fresh + " (" + percentage(fresh, total) + "%)");
        soonLegend.setText(InventoryLanguage.t("Expiring Soon")+": " + soon + " (" + percentage(soon, total) + "%)");
        expiredLegend.setText(InventoryLanguage.t("Expired")+": " + expired + " (" + percentage(expired, total) + "%)");
        for(JLabel l:new JLabel[]{freshLegend,soonLegend,expiredLegend}) InventoryLanguage.font(l,l.getText());
    }

    private static int percentage(int value, int total) {
        return total == 0 ? 0 : (int) Math.round(value * 100.0 / total);
    }

    private static JLabel legendLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(Theme.TEXT);
        return label;
    }

    private static JPanel legendRow(Color color, JLabel text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        row.setOpaque(false);
        JPanel swatch = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(color);
                g.fillRoundRect(0, 1, 11, 11, 4, 4);
            }
        };
        swatch.setOpaque(false);
        swatch.setPreferredSize(new Dimension(12, 13));
        row.add(swatch);
        row.add(text);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private class DonutCanvas extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int size = Math.min(Math.min(getWidth() - 6, getHeight() - 6), 132);
            if (size < 35) { g2.dispose(); return; }
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            float strokeWidth = Math.max(12f, size * 0.18f);
            double inset = strokeWidth / 2.0 + 1;
            double ringSize = size - 2 * inset;
            g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(210, 225, 216));
            g2.draw(new Arc2D.Double(x + inset, y + inset, ringSize, ringSize,
                    0, 360, Arc2D.OPEN));

            int total = fresh + soon + expired;
            if (total > 0) {
                int[] counts = {fresh, soon, expired};
                Color[] colors = {Theme.GREEN, Theme.ORANGE, Theme.RED};
                double start = 90;
                for (int i = 0; i < counts.length; i++) {
                    if (counts[i] == 0) continue;
                    double angle = 360.0 * counts[i] / total;
                    g2.setColor(colors[i]);
                    g2.draw(new Arc2D.Double(x + inset, y + inset,
                            ringSize, ringSize, start, -angle, Arc2D.OPEN));
                    start -= angle;
                }
            }
            int cx = x + size / 2;
            int cy = y + size / 2;
            g2.setColor(Theme.DARK_GREEN);
            g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(19, size / 5)));
            String number = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(number, cx - fm.stringWidth(number) / 2, cy + 2);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String caption = InventoryLanguage.pick("Items","Item","件","பொருட்கள்");
            g2.setFont(Theme.displayFont(caption,Font.PLAIN,10));
            fm = g2.getFontMetrics();
            g2.drawString(caption, cx - fm.stringWidth(caption) / 2, cy + 17);
            g2.dispose();
        }
    }
}



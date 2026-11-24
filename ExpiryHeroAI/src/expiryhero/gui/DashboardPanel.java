/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.gui;

/**
 *
 * @author Chan Xiao Wen - 404 ERROR
 */
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

/** Lesson 8.3: Left-aligned dashboard cards with live counts and percentages. */
public class DashboardPanel extends JPanel {

    private final JLabel totalLabel = new JLabel("0");
    private final JLabel freshLabel = new JLabel("0");
    private final JLabel soonLabel = new JLabel("0");
    private final JLabel expiredLabel = new JLabel("0");

    private final JLabel totalDetail = new JLabel("items in inventory");
    private final JLabel freshDetail = new JLabel("(0%)");
    private final JLabel soonDetail = new JLabel("(0%)");
    private final JLabel expiredDetail = new JLabel("(0%)");

    public DashboardPanel() {
        super(new GridLayout(1, 4, 12, 0));
        setOpaque(false);
        add(createCard("Total Food", totalLabel, totalDetail,
                Theme.BLUE, Theme.LIGHT_BLUE, 0));
        add(createCard("Fresh", freshLabel, freshDetail,
                Theme.GREEN, Theme.LIGHT_GREEN, 1));
        add(createCard("Expiring Soon", soonLabel, soonDetail,
                Theme.ORANGE, Theme.LIGHT_ORANGE, 2));
        add(createCard("Expired", expiredLabel, expiredDetail,
                Theme.RED, Theme.LIGHT_RED, 3));
    }

    private JPanel createCard(String title, JLabel number, JLabel detail,
                              Color accent, Color pastel, int iconType) {
        RoundedPanel card = new RoundedPanel(pastel, 24);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(180, 145));
        card.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 12));

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 0, 14);
        IconDrawing icon = new IconDrawing(accent, iconType);
        icon.setPreferredSize(new Dimension(48, 48));
        content.add(icon, gbc);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(Theme.DARK_GREEN);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        number.setFont(new Font("Segoe UI", Font.BOLD, 39));
        number.setForeground(accent);
        number.setAlignmentX(Component.LEFT_ALIGNMENT);

        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detail.setForeground(new Color(55, 68, 62));
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(heading);
        text.add(Box.createVerticalStrut(2));
        text.add(number);
        text.add(Box.createVerticalStrut(1));
        text.add(detail);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(text, gbc);

        // Keep the icon-and-text group together, aligned to the left.
        card.add(content, BorderLayout.WEST);
        return card;
    }

    /** Existing MainFrame calls this method; keep the same signature. */
    public void updateCounts(int total, int fresh, int soon, int expired) {
        totalLabel.setText(Integer.toString(total));
        freshLabel.setText(Integer.toString(fresh));
        soonLabel.setText(Integer.toString(soon));
        expiredLabel.setText(Integer.toString(expired));

        totalDetail.setText(total == 1 ? "item in inventory" : "items in inventory");
        freshDetail.setText(percent(fresh, total));
        soonDetail.setText(percent(soon, total));
        expiredDetail.setText(percent(expired, total));
    }

    private String percent(int part, int total) {
        return "(" + (total == 0 ? 0 : Math.round(100.0 * part / total)) + "%)";
    }

    /** Small vector icons that fit inside a 48 x 48 area. */
    private static class IconDrawing extends JComponent {
        private final Color color;
        private final int type;

        IconDrawing(Color color, int type) {
            this.color = color;
            this.type = type;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            // Scale the drawings safely if Swing gives the component a smaller size.
            double scale = Math.min(getWidth() / 48.0, getHeight() / 48.0);
            g2.translate((getWidth() - 48 * scale) / 2.0,
                         (getHeight() - 48 * scale) / 2.0);
            g2.scale(scale, scale);

            switch (type) {
                case 0: // Package
                    Polygon box = new Polygon(
                            new int[]{5, 24, 43, 24},
                            new int[]{15, 5, 15, 25}, 4);
                    g2.drawPolygon(box);
                    g2.drawLine(5, 15, 5, 36);
                    g2.drawLine(43, 15, 43, 36);
                    g2.drawLine(5, 36, 24, 45);
                    g2.drawLine(43, 36, 24, 45);
                    g2.drawLine(24, 25, 24, 45);
                    break;
                case 1: // Two leaves, fully within the icon area
                    Path2D.Double leftLeaf = new Path2D.Double();
                    leftLeaf.moveTo(23, 34);
                    leftLeaf.curveTo(7, 32, 5, 18, 10, 8);
                    leftLeaf.curveTo(21, 9, 27, 18, 23, 34);
                    g2.draw(leftLeaf);
                    Path2D.Double rightLeaf = new Path2D.Double();
                    rightLeaf.moveTo(24, 34);
                    rightLeaf.curveTo(22, 15, 32, 7, 42, 6);
                    rightLeaf.curveTo(47, 22, 38, 33, 24, 34);
                    g2.draw(rightLeaf);
                    g2.drawLine(24, 42, 24, 34);
                    g2.drawLine(24, 34, 14, 18);
                    g2.drawLine(24, 34, 36, 17);
                    break;
                case 2: // Clock
                    g2.drawOval(5, 5, 38, 38);
                    g2.drawLine(24, 24, 24, 12);
                    g2.drawLine(24, 24, 33, 29);
                    break;
                default: // Warning triangle
                    Polygon triangle = new Polygon(
                            new int[]{24, 4, 44},
                            new int[]{5, 42, 42}, 3);
                    g2.drawPolygon(triangle);
                    g2.drawLine(24, 17, 24, 28);
                    g2.fillOval(22, 33, 4, 4);
                    break;
            }
            g2.dispose();
        }
    }
}


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.gui;

/**
 *
 * @author Chan Xiao Wen - 404 Error
 */
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Lesson 8.2: modern navigation sidebar for ExpiryHero AI. */
public class SidebarPanel extends JPanel {

    private final JFrame parent;
    private final Runnable focusInventory;
    private JButton selectedButton;

    public SidebarPanel(JFrame parent, Runnable focusInventory, Runnable showWaste, Runnable showAI, Runnable showImpact, Runnable showSettings) {
        this.parent = parent;
        this.focusInventory = focusInventory;
        setOpaque(false);
        setPreferredSize(new Dimension(235, 0));
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 12, 18, 12));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel mascot = new JLabel(new RobotIcon(96, 90));
        mascot.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(mascot);
        top.add(Box.createVerticalStrut(6));

        JLabel brand = new JLabel("ExpiryHero AI");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(brand);
        top.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Smart Food Waste");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(210, 243, 224));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(subtitle);

        JLabel subtitle2 = new JLabel("Management");
        subtitle2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle2.setForeground(new Color(210, 243, 224));
        subtitle2.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(subtitle2);
        top.add(Box.createVerticalStrut(32));

        JButton inventory = makeNavButton("Inventory", "\u25A3", () -> {
            select(findNavButton("inventory"));
            if (focusInventory != null) focusInventory.run();
        });
        inventory.putClientProperty("nav", "inventory");
        top.add(inventory);
        top.add(Box.createVerticalStrut(8));

        JButton waste = makeNavButton("Waste Tracker", "\u267B", () -> {
            select(findNavButton("waste"));
            showWaste.run();
        });
        waste.putClientProperty("nav", "waste");
        top.add(waste);
        top.add(Box.createVerticalStrut(8));

        JButton ai = makeNavButton("AI Suggestions", "\u2726", () -> {
            select(findNavButton("ai"));
            showAI.run();
        });
        ai.putClientProperty("nav", "ai");
        top.add(ai);
        top.add(Box.createVerticalStrut(8));

        JButton impact = makeNavButton("Community Impact", "", () -> {
            select(findNavButton("impact"));
            showImpact.run();
        });
        impact.putClientProperty("nav", "impact");
        top.add(impact);
        top.add(Box.createVerticalStrut(8));

        JButton settings = makeNavButton("Settings", "\u2699", () -> {
            select(findNavButton("settings"));
            showSettings.run();
        });
        settings.putClientProperty("nav", "settings");
        top.add(settings);

        add(top, BorderLayout.NORTH);
        selectedButton = inventory;
        inventory.repaint();

        JPanel artwork = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D p = (Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                double scale = Math.min(getWidth()/200.0, getHeight()/100.0);
                p.translate((getWidth()-200*scale)/2, getHeight()-100*scale);
                p.scale(scale,scale);
                HeaderPanel.drawGroceries(p,true);
                p.dispose();
            }
        };
        artwork.setOpaque(false);
        add(artwork, BorderLayout.CENTER);
    }

        private JButton inventoryButton() {
        return findNavButton("inventory");
    }

    private JButton findNavButton(String id) {
        Component top = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.NORTH);
        if (top instanceof JPanel) {
            for (Component component : ((JPanel) top).getComponents()) {
                if (component instanceof JButton &&
                        id.equals(((JButton) component).getClientProperty("nav"))) {
                    return (JButton) component;
                }
            }
        }
        return null;
    }

    public void refreshImpactLanguage() {
        JButton b = findNavButton("impact");
        String text = CommunityImpactPanel.pageTitle();
        b.setText(text);
        b.setFont(Theme.displayFont(text, Font.BOLD, 13));
    }

    private JButton makeNavButton(String label, String symbol, Runnable action) {
        JButton button = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = this == selectedButton;
                if (active) {
                    GradientPaint paint = new GradientPaint(0, 0,
                            new Color(218, 255, 218), getWidth(), getHeight(),
                            new Color(169, 237, 186));
                    g2.setPaint(paint);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 28));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                }
                g2.dispose();
                setForeground(active ? new Color(3, 65, 44) : Color.WHITE);
                super.paintComponent(g);
            }
        };
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        button.setPreferredSize(new Dimension(205, 52));
        button.setMinimumSize(new Dimension(0, 52));
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setIcon(new Icon() {
            public int getIconWidth() { return 24; }
            public int getIconHeight() { return 24; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D p=(Graphics2D)g.create(); p.translate(x,y);
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(c.getForeground()); p.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                switch(label) {
                    case "Dashboard": p.drawPolyline(new int[]{2,12,22},new int[]{11,2,11},3); p.drawRect(5,10,14,12); p.drawRect(10,15,4,7); break;
                    case "Inventory": p.drawPolygon(new int[]{12,22,22,12,2,2},new int[]{2,7,17,22,17,7},6); p.drawPolyline(new int[]{2,12,22},new int[]{7,12,7},3); p.drawLine(12,12,12,22); break;
                    case "Waste Tracker": p.drawRect(6,7,12,14); p.drawLine(3,5,21,5); p.drawLine(9,2,15,2); p.drawLine(10,10,10,18); p.drawLine(14,10,14,18); break;
                    case "AI Suggestions": p.drawPolygon(new int[]{12,15,22,15,12,9,2,9},new int[]{2,9,12,15,22,15,12,9},8); break;
                    case "Community Impact": p.draw(new java.awt.geom.CubicCurve2D.Double(12,7,2,-3,-5,12,12,22)); p.draw(new java.awt.geom.CubicCurve2D.Double(12,7,22,-3,29,12,12,22)); break;
                    default: p.drawOval(4,4,16,16); p.drawOval(9,9,6,6); for(int i=0;i<8;i++){ double a=i*Math.PI/4; p.drawLine(12+(int)(8*Math.cos(a)),12+(int)(8*Math.sin(a)),12+(int)(11*Math.cos(a)),12+(int)(11*Math.sin(a))); } break;
                }
                p.dispose();
            }
        });
        button.setIconTextGap(12);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(0, 17, 0, 8));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        return button;
    }

    private void select(JButton button) {
        if (button == null) return;
        JButton previous = selectedButton;
        selectedButton = button;
        if (previous != null) previous.repaint();
        button.repaint();
    }

    private void showComingSoon(String feature) {
    JOptionPane.showMessageDialog(parent,
            feature + " will be available after team integration.",
            "ExpiryHero AI", JOptionPane.INFORMATION_MESSAGE);

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(4, 98, 66),
                getWidth(), getHeight(), new Color(2, 62, 47)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(62, 163, 107, 38));
        g2.fillOval(-110, getHeight() - 240, 310, 300);
        g2.fillOval(115, -140, 230, 260);
        g2.dispose();
    }

    /** Lightweight vector mascot; no image file or external library needed. */
    private static class RobotIcon implements Icon {
        private final int width, height;
        RobotIcon(int width, int height) {
            this.width = width;
            this.height = height;
        }
        @Override public int getIconWidth() { return width; }
        @Override public int getIconHeight() { return height; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x, y);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(242, 251, 246));
            g2.fillRoundRect(15, 20, 67, 60, 26, 26);
            g2.fillOval(31, 5, 25, 24);
            g2.fillOval(47, 8, 22, 21);
            g2.fillOval(21, 11, 22, 19);
            g2.setColor(new Color(10, 66, 54));
            g2.fillRoundRect(22, 29, 53, 39, 19, 19);
            g2.setColor(Color.WHITE);
            g2.fillOval(33, 41, 10, 10);
            g2.fillOval(55, 41, 10, 10);
            g2.setColor(new Color(86, 211, 135));
            g2.drawArc(42, 46, 15, 13, 200, 140);
            g2.setColor(new Color(255, 168, 54));
            g2.fillOval(73, 65, 15, 15);
            g2.setColor(new Color(75, 181, 89));
            g2.fillOval(82, 58, 10, 8);
            g2.dispose();
        }
    }
}



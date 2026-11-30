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
import javax.swing.*;

public class RoundedPanel extends JPanel {
    private final Color backgroundColor;
    private final int cornerRadius;

    public RoundedPanel(Color backgroundColor, int cornerRadius) {
        this.backgroundColor = backgroundColor;
        this.cornerRadius = cornerRadius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        // Soft shadow, kept inside the panel bounds.
        for (int i = 4; i >= 1; i--) {
            g2.setColor(new Color(36, 83, 55, 12));
            g2.fillRoundRect(0, i, Math.max(0, getWidth()-1),
                    Math.max(0, getHeight()-i), cornerRadius, cornerRadius);
        }
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth()-2, Math.max(0, getHeight()-4), cornerRadius, cornerRadius);
        g2.dispose();
    }
}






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

public class SidebarPanel extends JPanel {
    private final JButton aiButton;

    public SidebarPanel(JFrame parent, Runnable focusInventory, Runnable chooseAI) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.DARK_GREEN);
        setPreferredSize(new Dimension(205, 0));
        setBorder(BorderFactory.createEmptyBorder(25, 12, 20, 12));

        JLabel logo = new JLabel("ExpiryHero AI");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 21));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Smart Food Waste");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(190,230,205));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(logo);
        add(Box.createVerticalStrut(8));
        add(subtitle);
        add(Box.createVerticalStrut(35));

        addNavigation("Dashboard", true, () -> JOptionPane.showMessageDialog(parent,
                "You are already on the Dashboard."));
        addNavigation("Inventory", false, focusInventory);
        addNavigation("Waste Tracker", false, () -> JOptionPane.showMessageDialog(parent,
                "Waste Tracker will be integrated later."));
        aiButton = addNavigation("AI Suggestions", false, chooseAI);
        addNavigation("Settings", false, () -> JOptionPane.showMessageDialog(parent,
                "Settings will be available later."));
    }

    // Disable the AI button until this window receives the current result.
    void setAIWorking(boolean working) {
        aiButton.setEnabled(!working);
        if (working) {
            aiButton.setText("AI is working...");
        } else {
            aiButton.setText("AI Suggestions");
        }
    }

    private JButton addNavigation(String label, boolean selected, Runnable action) {
        JButton button = new JButton(label);
        button.setFont(Theme.BUTTON_FONT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(selected ? new Color(200,245,210) : Theme.DARK_GREEN);
        button.setForeground(selected ? Theme.DARK_GREEN : Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 10));
        button.addActionListener(e -> action.run());
        add(button);
        add(Box.createVerticalStrut(10));
        return button;
    }
}

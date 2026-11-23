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
import javax.swing.*;
public class DashboardPanel extends JPanel {
    private final JLabel totalLabel = new JLabel("0");
    private final JLabel freshLabel = new JLabel("0");
    private final JLabel soonLabel = new JLabel("0");
    private final JLabel expiredLabel = new JLabel("0");

    public DashboardPanel() {
        super(new GridLayout(1, 4, 12, 0));
        setOpaque(false);
        add(createCard("TOTAL FOOD", totalLabel, Theme.BLUE, Theme.LIGHT_BLUE, "#"));
        add(createCard("FRESH", freshLabel, Theme.GREEN, Theme.LIGHT_GREEN, "\u2713"));
        add(createCard("EXPIRING SOON", soonLabel, Theme.ORANGE, Theme.LIGHT_ORANGE, "!"));
        add(createCard("EXPIRED", expiredLabel, Theme.RED, Theme.LIGHT_RED, "X"));
    }

    private JPanel createCard(String title, JLabel count, Color accent, Color pastel, String icon) {
        RoundedPanel card = new RoundedPanel(pastel, 22);
        card.setLayout(new BorderLayout(8, 0));
        card.setPreferredSize(new Dimension(175, 115));
        card.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 27));
        iconLabel.setForeground(accent);
        iconLabel.setPreferredSize(new Dimension(32, 55));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 11));
        heading.setForeground(Theme.DARK_GREEN);
        count.setFont(Theme.COUNTER_FONT);
        count.setForeground(accent);
        text.add(heading);
        text.add(count);
        card.add(iconLabel, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    public void updateCounts(int total, int fresh, int soon, int expired) {
        totalLabel.setText(String.valueOf(total));
        freshLabel.setText(String.valueOf(fresh));
        soonLabel.setText(String.valueOf(soon));
        expiredLabel.setText(String.valueOf(expired));
    }
}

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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;

public class ExpiryAlertsPanel extends RoundedPanel {
    private final List<FoodItem> alerts = new ArrayList<>();
    private int currentIndex = 0;

    private final JLabel counterLabel = new JLabel("0 of 0");
    private final JLabel messageLabel = new JLabel();
    private final JTextArea detailArea = new JTextArea();
    private final JButton previousButton = new JButton("< Previous");
    private final JButton nextButton = new JButton("Next >");

    public ExpiryAlertsPanel() {
        super(new Color(255, 246, 225), 24);
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel headingRow = new JPanel(new BorderLayout(8, 0));
        headingRow.setOpaque(false);
        JLabel heading = new JLabel("Expiry Alerts");
        heading.setFont(Theme.HEADING_FONT);
        heading.setForeground(new Color(135, 65, 10));
        headingRow.add(heading, BorderLayout.WEST);
        counterLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        counterLabel.setForeground(new Color(145, 108, 65));
        headingRow.add(counterLabel, BorderLayout.EAST);
        add(headingRow, BorderLayout.NORTH);

        JPanel textArea = new JPanel(new BorderLayout(0, 4));
        textArea.setOpaque(false);
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        messageLabel.setForeground(Theme.ORANGE);
        textArea.add(messageLabel, BorderLayout.NORTH);
        detailArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailArea.setForeground(new Color(104, 79, 49));
        detailArea.setOpaque(false);
        detailArea.setEditable(false);
        detailArea.setFocusable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        textArea.add(detailArea, BorderLayout.CENTER);
        add(textArea, BorderLayout.CENTER);

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navigation.setOpaque(false);
        styleButton(previousButton);
        styleButton(nextButton);
        previousButton.addActionListener(e -> {
            if (currentIndex > 0) {
                currentIndex--;
                showCurrentAlert();
            }
        });
        nextButton.addActionListener(e -> {
            if (currentIndex < alerts.size() - 1) {
                currentIndex++;
                showCurrentAlert();
            }
        });
        navigation.add(previousButton);
        navigation.add(nextButton);
        add(navigation, BorderLayout.SOUTH);
        showCurrentAlert();
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(new Color(255, 235, 179));
        button.setForeground(new Color(135, 80, 10));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(235, 207, 133)),
        BorderFactory.createEmptyBorder(5, 14, 5, 14)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void updateAlerts(List<FoodItem> foods) {
        alerts.clear();
        for (FoodItem food : foods) {
            String status = food.getStatus();
            if ("Expired".equals(status) || "Expiring Soon".equals(status)) {
                alerts.add(food);
            }
        }
        alerts.sort(Comparator.comparing(FoodItem::getExpiryDate));
        if (currentIndex >= alerts.size()) {
            currentIndex = Math.max(0, alerts.size() - 1);
        }
        showCurrentAlert();
    }

    private void showCurrentAlert() {
        if (alerts.isEmpty()) {
            counterLabel.setText("0 of 0");
            messageLabel.setText("No urgent expiry alerts.");
            messageLabel.setForeground(Theme.DARK_GREEN);
            detailArea.setText("Your food inventory has no items requiring attention.");
        } else {
            FoodItem food = alerts.get(currentIndex);
            long days = ChronoUnit.DAYS.between(LocalDate.now(), food.getExpiryDate());
            String name = food.getName();
            if (days < 0) {
                messageLabel.setText(name + " expired " + Math.abs(days) + " day(s) ago!");
                messageLabel.setForeground(Theme.RED);
                detailArea.setText("Review the date label and follow food-safety guidance.");
            } else if (days == 0) {
                messageLabel.setText(name + " expires today!");
                messageLabel.setForeground(Theme.ORANGE);
                detailArea.setText("Check its condition and use it today if safe.");
            } else {
                messageLabel.setText(name + " expires in " + days + " day(s)!");
                messageLabel.setForeground(Theme.ORANGE);
                detailArea.setText("Plan to use it soon to reduce food waste.");
            }
            counterLabel.setText((currentIndex + 1) + " of " + alerts.size());
        }
        previousButton.setEnabled(currentIndex > 0 && !alerts.isEmpty());
        nextButton.setEnabled(currentIndex < alerts.size() - 1);
        revalidate();
        repaint();
    }
}



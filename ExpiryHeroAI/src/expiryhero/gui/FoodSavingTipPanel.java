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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.*;
import expiryhero.model.FoodItem;

public class FoodSavingTipPanel extends RoundedPanel {

    private final JTextArea tip = new JTextArea();
    private final JLabel recommendation = new JLabel();
    private final JLabel counter = new JLabel();

    private final JButton previousButton = new JButton("< Previous");
private final JButton nextButton = new JButton("Next >");

    private final List<FoodItem> urgentFoods = new ArrayList<>();

    private int currentIndex = 0;

    public FoodSavingTipPanel() {

        super(new Color(237, 228, 250), 24);

        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        // Main heading
        JLabel title = new JLabel("AI Food-Saving Tip");
        title.setFont(Theme.HEADING_FONT);
        title.setForeground(Theme.DARK_GREEN);

        counter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        counter.setForeground(new Color(128, 84, 179));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(counter, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Purple recommendation
        recommendation.setFont(
                new Font("Segoe UI", Font.BOLD, 14));
        recommendation.setForeground(
                new Color(128, 84, 179));

        // Description
        tip.setOpaque(false);
        tip.setEditable(false);
        tip.setLineWrap(true);
        tip.setWrapStyleWord(true);
        tip.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tip.setForeground(new Color(85, 85, 85));

        JPanel textPanel = new JPanel(new BorderLayout(0, 4));
        textPanel.setOpaque(false);
        textPanel.add(recommendation, BorderLayout.NORTH);
        textPanel.add(tip, BorderLayout.CENTER);

        add(textPanel, BorderLayout.CENTER);

        // Navigation buttons
        styleButton(previousButton);
        styleButton(nextButton);

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navigation.setOpaque(false);
        navigation.add(previousButton);
        navigation.add(nextButton);

        add(navigation, BorderLayout.SOUTH);

        previousButton.addActionListener(e -> {
            if (currentIndex > 0) {
                currentIndex--;
                showCurrentTip();
            }
        });

        nextButton.addActionListener(e -> {
            if (currentIndex < urgentFoods.size() - 1) {
                currentIndex++;
                showCurrentTip();
            }
        });

        recommendation.setText("Start saving food");
        tip.setText("Add food to receive food-saving tips.");

        updateButtons();
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(new Color(230, 216, 250));
        button.setForeground(new Color(105, 65, 155));
        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 178, 232)),
            BorderFactory.createEmptyBorder(5, 14, 5, 14)
        ));

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void updateTips(List<FoodItem> foods) {

        urgentFoods.clear();

        for (FoodItem food : foods) {

            if ("Expiring Soon".equals(food.getStatus())
                    || "Expired".equals(food.getStatus())) {

                urgentFoods.add(food);
            }
        }

        // Earliest expiry date first
        urgentFoods.sort(
                Comparator.comparing(FoodItem::getExpiryDate));

        currentIndex = 0;

        if (urgentFoods.isEmpty()) {

            if (foods.isEmpty()) {
                recommendation.setText("Start saving food");
                tip.setText("Add food to your inventory "
                        + "to receive food-saving tips.");
            } else {
                recommendation.setText("Keep your food fresh!");
                tip.setText("Store your food properly and use "
                        + "items with the earliest expiry dates first.");
            }

            updateButtons();

        } else {
            showCurrentTip();
        }
    }

    private void showCurrentTip() {

        if (urgentFoods.isEmpty()) {
            updateButtons();
            return;
        }

        FoodItem food = urgentFoods.get(currentIndex);

        long days = ChronoUnit.DAYS.between(
                LocalDate.now(), food.getExpiryDate());

        String name = food.getName();

        if (days < 0) {

            recommendation.setText("Review expired " + name);

            tip.setText(name + " has passed its expiry date. "
                    + "Check the expiry label and discard it "
                    + "if unsafe.");

        } else if (days == 0) {

            recommendation.setText("Use " + name + " today");

            tip.setText(name + " expires today. "
                    + "Prioritize it in your meals "
                    + "if it is safe to eat.");

        } else {

            recommendation.setText(
                    "Save " + name + " before it expires");

            tip.setText(name + " has only " + days
                    + (days == 1 ? " day" : " days")
                    + " remaining. Plan a meal using this food "
                    + "if it is safe to eat.");
        }

        updateButtons();
    }

    private void updateButtons() {

        int total = urgentFoods.size();

        counter.setText(total == 0 ? ""
                : (currentIndex + 1) + " of " + total);

        previousButton.setEnabled(
                total > 0 && currentIndex > 0);

        nextButton.setEnabled(
                total > 0 && currentIndex < total - 1);

        previousButton.setVisible(total > 1);
        nextButton.setVisible(total > 1);

        revalidate();
        repaint();
    }
}

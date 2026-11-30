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
import java.util.Comparator;
import javax.swing.*;
import expiryhero.model.FoodItem;

public class FoodSavingTipPanel extends RoundedPanel {

    private final JTextArea tip = new JTextArea();
    private final JLabel recommendation = new JLabel();
    private final JLabel counter = new JLabel();

    private final JButton previousButton = new JButton("< Previous");
private final JButton nextButton = new JButton("Next >");

    private FoodItem[] urgentFoods = new FoodItem[0];
    private int urgentFoodsCount = 0;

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
            if (currentIndex < urgentFoodsCount - 1) {
                currentIndex++;
                showCurrentTip();
            }
        });

        recommendation.setText(InventoryLanguage.pick("Start saving food","Mula menjimatkan makanan","开始节约食物","உணவைச் சேமிக்கத் தொடங்குங்கள்"));
        tip.setText(InventoryLanguage.pick("Add food to receive food-saving tips.","Tambah makanan untuk menerima petua.","添加食物以获取节约提示。","உணவு சேமிப்பு குறிப்புகளைப் பெற உணவைச் சேர்க்கவும்."));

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

    public void updateTips(FoodItem[] foods) {

        urgentFoods = new FoodItem[foods.length];
        urgentFoodsCount = 0;

        for (FoodItem food : foods) {

            if ("Expiring Soon".equals(food.getStatus())
                    || "Expired".equals(food.getStatus())) {

                urgentFoods[urgentFoodsCount++] = food;
            }
        }

        // Earliest expiry date first
        java.util.Arrays.sort(urgentFoods, 0, urgentFoodsCount, Comparator.comparing(FoodItem::getExpiryDate));

        currentIndex = 0;

        if (urgentFoodsCount == 0) {

            if (foods.length == 0) {
                recommendation.setText(InventoryLanguage.pick("Start saving food","Mula menjimatkan makanan","开始节约食物","உணவைச் சேமிக்கத் தொடங்குங்கள்"));
                tip.setText(InventoryLanguage.pick("Add food to your inventory "
                        + "to receive food-saving tips.","Tambah makanan ke inventori untuk menerima petua.","添加食物以获取节约提示。","உணவு சேமிப்பு குறிப்புகளைப் பெற உணவைச் சேர்க்கவும்."));
            } else {
                recommendation.setText(InventoryLanguage.pick("Keep your food fresh!","Pastikan makanan kekal segar!","保持食物新鲜！","உணவைப் புதிதாக வைத்திருங்கள்!"));
                tip.setText(InventoryLanguage.pick("Store your food properly and use "
                        + "items with the earliest expiry dates first.","Simpan makanan dengan betul dan gunakan makanan yang hampir luput dahulu.","妥善储存食物，优先使用最早到期的食物。","உணவை முறையாகச் சேமித்து முதலில் காலாவதியாகும் உணவைப் பயன்படுத்தவும்."));
            }

            updateButtons();

        } else {
            showCurrentTip();
        }
    }

    private void showCurrentTip() {

        if (urgentFoodsCount == 0) {
            updateButtons();
            return;
        }

        FoodItem food = urgentFoods[currentIndex];

        long days = ChronoUnit.DAYS.between(
                LocalDate.now(), food.getExpiryDate());

        String name = food.getName();

        if (days < 0) {

            recommendation.setText(InventoryLanguage.pick("Review expired " + name,"Semak "+name+" yang telah luput","检查已过期的 "+name,"காலாவதியான "+name+" ஐ சரிபார்க்கவும்"));

            tip.setText(InventoryLanguage.pick(name + " has passed its expiry date. "
                    + "Check the expiry label and discard it "
                    + "if unsafe.",name+" telah luput. Semak label dan buang jika tidak selamat.",name+" 已过期。请检查日期标签，不安全则丢弃。",name+" காலாவதியாகிவிட்டது. தேதியைச் சரிபார்த்து பாதுகாப்பற்றதாக இருந்தால் அகற்றவும்."));

        } else if (days == 0) {

            recommendation.setText(InventoryLanguage.pick("Use " + name + " today","Gunakan "+name+" hari ini","今天使用 "+name,"இன்று "+name+" பயன்படுத்தவும்"));

            tip.setText(InventoryLanguage.pick(name + " expires today. "
                    + "Prioritize it in your meals "
                    + "if it is safe to eat.",name+" luput hari ini. Utamakan jika selamat dimakan.",name+" 今天到期。如果安全，请优先食用。",name+" இன்று காலாவதியாகிறது. பாதுகாப்பாக இருந்தால் முதலில் பயன்படுத்தவும்."));

        } else {

            recommendation.setText(
                    InventoryLanguage.pick("Save " + name + " before it expires","Selamatkan "+name+" sebelum luput","在到期前使用 "+name,name+" காலாவதியாகும் முன் பயன்படுத்தவும்"));

            tip.setText(InventoryLanguage.pick(name + " has only " + days
                    + (days == 1 ? " day" : " days")
                    + " remaining. Plan a meal using this food "
                    + "if it is safe to eat.",name+" berbaki "+days+" hari. Rancang hidangan jika selamat dimakan.",name+" 仅剩 "+days+" 天。如果安全，请安排食用。",name+" இன்னும் "+days+" நாட்கள் உள்ளது. பாதுகாப்பாக இருந்தால் உணவில் பயன்படுத்தவும்."));
        }

        updateButtons();
    }

    private void updateButtons() {

        int total = urgentFoodsCount;

        counter.setText(total == 0 ? ""
                : (currentIndex + 1) + " / " + total);

        previousButton.setEnabled(
                total > 0 && currentIndex > 0);

        nextButton.setEnabled(
                total > 0 && currentIndex < total - 1);

        previousButton.setVisible(total > 1);
        nextButton.setVisible(total > 1);

        InventoryLanguage.font(recommendation,recommendation.getText());
        InventoryLanguage.font(tip,tip.getText());
        revalidate();
        repaint();
    }
}

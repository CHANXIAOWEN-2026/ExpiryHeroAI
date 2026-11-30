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
import java.util.Comparator;
import javax.swing.*;

public class ExpiryAlertsPanel extends RoundedPanel {
    private FoodItem[] alerts = new FoodItem[0];
    private int alertsCount = 0;
    private int currentIndex = 0;

    private final JLabel counterLabel = new JLabel("0 / 0");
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
            if (currentIndex < alertsCount - 1) {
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

    public void updateAlerts(FoodItem[] foods) {
        alerts = new FoodItem[foods.length];
        alertsCount = 0;
        for (FoodItem food : foods) {
            String status = food.getStatus();
            if ("Expired".equals(status) || "Expiring Soon".equals(status)) {
                alerts[alertsCount++] = food;
            }
        }
        java.util.Arrays.sort(alerts, 0, alertsCount, Comparator.comparing(FoodItem::getExpiryDate));
        if (currentIndex >= alertsCount) {
            currentIndex = Math.max(0, alertsCount - 1);
        }
        showCurrentAlert();
    }

    private void showCurrentAlert() {
        if (alertsCount == 0) {
            counterLabel.setText("0 / 0");
            messageLabel.setText(InventoryLanguage.pick("No urgent expiry alerts.","Tiada amaran luput segera.","没有紧急到期提醒。","அவசர காலாவதி எச்சரிக்கைகள் இல்லை."));
            messageLabel.setForeground(Theme.DARK_GREEN);
            detailArea.setText(InventoryLanguage.pick("Your food inventory has no items requiring attention.","Tiada makanan yang memerlukan perhatian.","库存中没有需要注意的食物。","கவனம் தேவைப்படும் உணவு இல்லை."));
        } else {
            FoodItem food = alerts[currentIndex];
            long days = ChronoUnit.DAYS.between(LocalDate.now(), food.getExpiryDate());
            String name = food.getName();
            if (days < 0) {
                messageLabel.setText(InventoryLanguage.pick(name + " expired " + Math.abs(days) + " day(s) ago!",name+" telah luput "+Math.abs(days)+" hari lalu!",name+" 已过期 "+Math.abs(days)+" 天！",name+" காலாவதியாகி "+Math.abs(days)+" நாட்கள்!"));
                messageLabel.setForeground(Theme.RED);
                detailArea.setText(InventoryLanguage.pick("Review the date label and follow food-safety guidance.","Semak label tarikh dan ikuti panduan keselamatan makanan.","请检查日期标签并遵循食品安全指南。","தேதி லேபிளைச் சரிபார்த்து உணவுப் பாதுகாப்பு வழிகாட்டுதலைப் பின்பற்றவும்."));
            } else if (days == 0) {
                messageLabel.setText(InventoryLanguage.pick(name + " expires today!",name+" luput hari ini!",name+" 今天到期！",name+" இன்று காலாவதியாகிறது!"));
                messageLabel.setForeground(Theme.ORANGE);
                detailArea.setText(InventoryLanguage.pick("Check its condition and use it today if safe.","Semak keadaan dan gunakan hari ini jika selamat.","检查食物状况，安全的话今天使用。","நிலையைச் சரிபார்த்து பாதுகாப்பாக இருந்தால் இன்று பயன்படுத்தவும்."));
            } else {
                messageLabel.setText(InventoryLanguage.pick(name + " expires in " + days + " day(s)!",name+" akan luput dalam "+days+" hari!",name+" 将在 "+days+" 天后到期！",name+" இன்னும் "+days+" நாட்களில் காலாவதியாகும்!"));
                messageLabel.setForeground(Theme.ORANGE);
                detailArea.setText(InventoryLanguage.pick("Plan to use it soon to reduce food waste.","Rancang untuk menggunakannya segera bagi mengurangkan pembaziran.","计划尽快使用以减少食物浪费。","உணவு வீணாவதைக் குறைக்க விரைவில் பயன்படுத்த திட்டமிடுங்கள்."));
            }
            counterLabel.setText((currentIndex + 1) + " / " + alertsCount);
        }
        previousButton.setEnabled(currentIndex > 0 && alertsCount != 0);
        nextButton.setEnabled(currentIndex < alertsCount - 1);
        InventoryLanguage.font(messageLabel,messageLabel.getText());
        InventoryLanguage.font(detailArea,detailArea.getText());
        revalidate();
        repaint();
    }
}



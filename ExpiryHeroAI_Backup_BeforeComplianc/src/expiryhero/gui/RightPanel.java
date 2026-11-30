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
import java.util.List;
import javax.swing.*;
import expiryhero.model.FoodItem;
public class RightPanel extends JPanel {
    private final ExpiryAlertsPanel alerts = new ExpiryAlertsPanel();
    private final FoodStatusChartPanel chart = new FoodStatusChartPanel();
    private final FoodSavingTipPanel tips = new FoodSavingTipPanel();
    public RightPanel() {
    super(new GridBagLayout());
    setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();

    gbc.gridx = 0;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.BOTH;

    // Expiry Alerts
    gbc.gridy = 0;
    gbc.weighty = 0.35;
    gbc.insets = new Insets(0, 0, 12, 0);
    add(alerts, gbc);

    // Food Status Overview
    gbc.gridy = 1;
    gbc.weighty = 0.25;
    gbc.insets = new Insets(0, 0, 12, 0);
    add(chart, gbc);

    // AI Food-Saving Tip
    gbc.gridy = 2;
    gbc.weighty = 0.40;
    gbc.insets = new Insets(0, 0, 0, 0);
    add(tips, gbc);
}
    public void updateAlerts(List<FoodItem> foods) { alerts.updateAlerts(foods); }
    public void updateChart(List<FoodItem> foods) { chart.updateChart(foods); }
    public void updateTips(List<FoodItem> foods) { tips.updateTips(foods); }
}



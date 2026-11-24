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
    public RightPanel() { super(new GridLayout(3,1,0,15)); setOpaque(false); add(alerts); add(chart); add(tips); }
    public void updateAlerts(List<FoodItem> foods) { alerts.updateAlerts(foods); }
    public void updateChart(List<FoodItem> foods) { chart.updateChart(foods); }
    public void updateTips(List<FoodItem> foods) { tips.updateTips(foods); }
}



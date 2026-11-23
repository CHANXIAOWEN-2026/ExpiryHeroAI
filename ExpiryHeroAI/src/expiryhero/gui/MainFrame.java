/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.gui;
/**
 *
 * @author 404 Error
 */
import expiryhero.model.FoodItem;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final ArrayList<FoodItem> foods = new ArrayList<>();
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final FoodFormPanel foodFormPanel = new FoodFormPanel();
    private final InventoryPanel inventoryPanel = new InventoryPanel();

    public MainFrame() {
        setTitle("ExpiryHero AI | Smart Food Waste Management");
        setSize(1350, 780);
        setMinimumSize(new Dimension(1150, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        setContentPane(mainPanel);

        JLabel title = new JLabel("ExpiryHero AI | Smart Food Waste Management",
                SwingConstants.CENTER);
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.DARK_GREEN);
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(Theme.BACKGROUND);
        JPanel topSection = new JPanel(new BorderLayout(10, 15));
        topSection.setBackground(Theme.BACKGROUND);
        topSection.add(dashboardPanel, BorderLayout.NORTH);
        topSection.add(foodFormPanel, BorderLayout.CENTER);
        contentPanel.add(topSection, BorderLayout.NORTH);
        contentPanel.add(inventoryPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        mainPanel.add(new SidebarPanel(this, inventoryPanel::focusTable), BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttons.setBackground(Theme.BACKGROUND);
        JButton add = makeButton("Add Food", Theme.GREEN);
        JButton remove = makeButton("Remove Food", Theme.RED);
        JButton check = makeButton("Check Expiry", Theme.BLUE);
        add.addActionListener(e -> addFood());
        remove.addActionListener(e -> removeFood());
        check.addActionListener(e -> checkExpiry());
        buttons.add(add);
        buttons.add(remove);
        buttons.add(check);
        mainPanel.add(buttons, BorderLayout.SOUTH);

        loadSampleData();
    }

    private JButton makeButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(Theme.BUTTON_FONT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(160, 42));
        return button;
    }

    private void loadSampleData() {
        foods.add(new FoodItem("Milk", 2, LocalDate.now().plusDays(2)));
        foods.add(new FoodItem("Bread", 1, LocalDate.now().minusDays(1)));
        foods.add(new FoodItem("Apple", 5, LocalDate.now().plusDays(7)));
        refreshTable();
    }

    private void refreshTable() {
        inventoryPanel.showFoods(foods);
        int fresh = 0, soon = 0, expired = 0;
        for (FoodItem food : foods) {
            switch (food.getStatus()) {
                case "Expired": expired++; break;
                case "Expiring Soon": soon++; break;
                case "Fresh": fresh++; break;
            }
        }
        dashboardPanel.updateCounts(foods.size(), fresh, soon, expired);
    }

    private void addFood() {
        try {
            String name = foodFormPanel.getFoodName();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Food name cannot be empty.");
            }
            int quantity = Integer.parseInt(foodFormPanel.getQuantityText());
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero.");
            }
            LocalDate expiryDate = LocalDate.parse(foodFormPanel.getExpiryText());
            foods.add(new FoodItem(name, quantity, expiryDate));
            refreshTable();
            foodFormPanel.clearFields();
            JOptionPane.showMessageDialog(this, "Food added successfully!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid whole number for quantity.");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please use YYYY-MM-DD for expiry date.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void removeFood() {
        int row = inventoryPanel.getSelectedModelRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a food item to remove.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove this food?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        foods.remove(row);
        refreshTable();
        JOptionPane.showMessageDialog(this, "Food removed successfully!");
    }

    private void checkExpiry() {
        refreshTable();
        int fresh = 0, soon = 0, expired = 0;
        for (FoodItem food : foods) {
            switch (food.getStatus()) {
                case "Expired": expired++; break;
                case "Expiring Soon": soon++; break;
                default: fresh++; break;
            }
        }
        JOptionPane.showMessageDialog(this,
                "Expiry Check Results\n\nExpired: " + expired
                + "\nExpiring Soon: " + soon + "\nFresh: " + fresh);
    }
}


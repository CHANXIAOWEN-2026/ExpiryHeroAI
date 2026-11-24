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
import expiryhero.model.InventoryManager;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {

    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private InventoryManager inventory;

    public MainFrame() {

        inventory = new InventoryManager();

        setTitle("ExpiryHero AI");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel(
            "ExpiryHero AI - Food Waste Reduction",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        String[] columns = {
            "Food Name", "Quantity", "Expiry Date", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        inventoryTable = new JTable(tableModel);
        add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        // Buttons
        JButton addButton = new JButton("Add Food");
        JButton searchButton = new JButton("Search Food");
        JButton updateButton = new JButton("Update Quantity");
        JButton deleteButton = new JButton("Delete Food");
        JButton checkButton = new JButton("Check Expiry Status");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5));

        buttonPanel.add(addButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(checkButton);

        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addFood());
        searchButton.addActionListener(e -> searchFood());
        updateButton.addActionListener(e -> updateFood());
        deleteButton.addActionListener(e -> deleteFood());

        checkButton.addActionListener(e -> {
            refreshTable();

            JOptionPane.showMessageDialog(
                this, "Expiry status has been updated."
            );
        });

        loadSampleData();
    }

    // Load sample food
    private void loadSampleData() {

        inventory.addFood(new FoodItem(
            "Milk", 2, LocalDate.now().plusDays(2)
        ));

        inventory.addFood(new FoodItem(
            "Bread", 1, LocalDate.now().minusDays(1)
        ));

        inventory.addFood(new FoodItem(
            "Apple", 5, LocalDate.now().plusDays(7)
        ));

        refreshTable();
    }

    // Refresh table
    private void refreshTable() {

        tableModel.setRowCount(0);

        for (int i = 0; i < inventory.getCount(); i++) {

            FoodItem food = inventory.getFoodAt(i);

            tableModel.addRow(new Object[]{
                food.getName(),
                food.getQuantity(),
                food.getExpiryDate(),
                food.getStatus()
            });
        }
    }

    // Validate quantity
    private int getValidQuantity(String input) {

        if (input == null || input.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Quantity cannot be empty."
            );

            return -1;
        }

        try {

            int quantity = Integer.parseInt(input.trim());

            if (quantity <= 0) {

                JOptionPane.showMessageDialog(
                    this, "Quantity must be greater than 0."
                );

                return -1;
            }

            return quantity;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Please enter a valid whole number."
            );

            return -1;
        }
    }

    // Add food
    private void addFood() {

        String name = JOptionPane.showInputDialog(
            this, "Enter food name:"
        );

        if (name == null) {
            return;
        }

        if (name.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Food name cannot be empty."
            );

            return;
        }

        String quantityInput = JOptionPane.showInputDialog(
            this, "Enter quantity:"
        );

        if (quantityInput == null) {
            return;
        }

        int quantity = getValidQuantity(quantityInput);

        if (quantity == -1) {
            return;
        }

        String dateInput = JOptionPane.showInputDialog(
            this, "Enter expiry date (YYYY-MM-DD):"
        );

        if (dateInput == null) {
            return;
        }

        try {

            LocalDate expiryDate = LocalDate.parse(dateInput.trim());

            FoodItem food = new FoodItem(
                name.trim(), quantity, expiryDate
            );

            if (inventory.addFood(food)) {

                refreshTable();

                JOptionPane.showMessageDialog(
                    this, "Food added successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this, "Inventory is full!"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Invalid date. Use YYYY-MM-DD."
            );
        }
    }

    // Search food
    private void searchFood() {

        String name = JOptionPane.showInputDialog(
            this, "Enter food name:"
        );

        if (name == null) {
            return;
        }

        if (name.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Food name cannot be empty."
            );

            return;
        }

        boolean nameExists = false;

        for (int i = 0; i < inventory.getCount(); i++) {

            FoodItem food = inventory.getFoodAt(i);

            if (food.getName().equalsIgnoreCase(name.trim())) {
                nameExists = true;
                break;
            }
        }

        if (!nameExists) {

            JOptionPane.showMessageDialog(
                this, "Food not found."
            );

            return;
        }

        String dateInput = JOptionPane.showInputDialog(
            this, "Enter expiry date (YYYY-MM-DD):"
        );

        if (dateInput == null) {
            return;
        }

        try {

            LocalDate expiryDate = LocalDate.parse(dateInput.trim());

            FoodItem food = inventory.searchFood(
                name.trim(), expiryDate
            );

            if (food != null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Food found!\n"
                    + "Name: " + food.getName() + "\n"
                    + "Quantity: " + food.getQuantity() + "\n"
                    + "Expiry Date: " + food.getExpiryDate() + "\n"
                    + "Status: " + food.getStatus()
                );

            } else {

                JOptionPane.showMessageDialog(
                    this, "Food not found."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Invalid date. Use YYYY-MM-DD."
            );
        }
    }

    // Update quantity
    private void updateFood() {

        String name = JOptionPane.showInputDialog(
            this, "Enter food name:"
        );

        if (name == null) {
            return;
        }

        if (name.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Food name cannot be empty."
            );

            return;
        }

        boolean nameExists = false;

        for (int i = 0; i < inventory.getCount(); i++) {

            FoodItem food = inventory.getFoodAt(i);

            if (food.getName().equalsIgnoreCase(name.trim())) {
                nameExists = true;
                break;
            }
        }

        if (!nameExists) {

            JOptionPane.showMessageDialog(
                this, "Food not found."
            );

            return;
        }

        String dateInput = JOptionPane.showInputDialog(
            this, "Enter expiry date (YYYY-MM-DD):"
        );

        if (dateInput == null) {
            return;
        }

        try {

            LocalDate expiryDate = LocalDate.parse(dateInput.trim());

            FoodItem existingFood = inventory.searchFood(
                name.trim(), expiryDate
            );

            if (existingFood == null) {

                JOptionPane.showMessageDialog(
                    this, "Food not found for this expiry date."
                );

                return;
            }

            String quantityInput = JOptionPane.showInputDialog(
                this, "Enter new quantity:"
            );

            if (quantityInput == null) {
                return;
            }

            int quantity = getValidQuantity(quantityInput);

            if (quantity == -1) {
                return;
            }

            if (inventory.updateQuantity(
                    name.trim(), expiryDate, quantity)) {

                refreshTable();

                JOptionPane.showMessageDialog(
                    this, "Quantity updated successfully!"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Invalid date. Use YYYY-MM-DD."
            );
        }
    }

    // Delete food
    private void deleteFood() {

        String name = JOptionPane.showInputDialog(
            this, "Enter food name:"
        );

        if (name == null) {
            return;
        }

        if (name.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Food name cannot be empty."
            );

            return;
        }

        // Check whether food name exists
        boolean nameExists = false;

        for (int i = 0; i < inventory.getCount(); i++) {

            FoodItem food = inventory.getFoodAt(i);

            if (food.getName().equalsIgnoreCase(name.trim())) {
                nameExists = true;
                break;
            }
        }

        if (!nameExists) {

            JOptionPane.showMessageDialog(
                this, "Food not found."
            );

            return;
        }

        // Ask for expiry date
        String dateInput = JOptionPane.showInputDialog(
            this, "Enter expiry date (YYYY-MM-DD):"
        );

        if (dateInput == null) {
            return;
        }

        try {

            LocalDate expiryDate = LocalDate.parse(dateInput.trim());

            // Check exact food record
            FoodItem existingFood = inventory.searchFood(
                name.trim(), expiryDate
            );

            if (existingFood == null) {

                JOptionPane.showMessageDialog(
                    this, "Food not found for this expiry date."
                );

                return;
            }

            // Delete food
            if (inventory.deleteFood(name.trim(), expiryDate)) {

                refreshTable();

                JOptionPane.showMessageDialog(
                    this, "Food deleted successfully!"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Invalid date. Use YYYY-MM-DD."
            );
        }
    }
}
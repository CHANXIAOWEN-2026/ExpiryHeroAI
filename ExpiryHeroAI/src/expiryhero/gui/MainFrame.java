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
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {

    private JTextField nameField;
    private JTextField quantityField;
    private JTextField expiryField;

    private JTable inventoryTable;
    private DefaultTableModel tableModel;

    private ArrayList<FoodItem> foods;

    public MainFrame() {

        foods = new ArrayList<>();

        setTitle("ExpiryHero AI");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Application title
        JLabel title = new JLabel(
            "ExpiryHero AI - Food Waste Reduction",
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        // Main content
        JPanel contentPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        // Food input section
        JPanel inputPanel = new JPanel(
            new GridLayout(2, 3, 10, 5)
        );

        nameField = new JTextField();
        quantityField = new JTextField();
        expiryField = new JTextField();

        inputPanel.add(new JLabel("Food Name:"));
        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(new JLabel("Expiry Date (YYYY-MM-DD):"));

        inputPanel.add(nameField);
        inputPanel.add(quantityField);
        inputPanel.add(expiryField);

        contentPanel.add(inputPanel, BorderLayout.NORTH);

        // Inventory table
        String[] columns = {
            "Food Name", "Quantity",
            "Expiry Date", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        inventoryTable = new JTable(tableModel);

        contentPanel.add(
            new JScrollPane(inventoryTable),
            BorderLayout.CENTER
        );

        add(contentPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(
            new FlowLayout()
        );

        JButton addButton = new JButton("Add Food");
        JButton removeButton = new JButton("Remove Food");
        JButton checkButton = new JButton("Check Expiry");

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(checkButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addFood());
        removeButton.addActionListener(e -> removeFood());
        checkButton.addActionListener(e -> checkExpiry());

        loadSampleData();
    }

    private void loadSampleData() {

        foods.add(new FoodItem("Milk", 2,
                LocalDate.now().plusDays(2)));

        foods.add(new FoodItem("Bread", 1,
                LocalDate.now().minusDays(1)));

        foods.add(new FoodItem("Apple", 5,
                LocalDate.now().plusDays(7)));

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (FoodItem food : foods) {
            tableModel.addRow(new Object[]{
                food.getName(),
                food.getQuantity(),
                food.getExpiryDate(),
                food.getStatus()
            });
        }
    }

    private void addFood() {

        try {
            String name = nameField.getText().trim();

            if (name.isEmpty()) {
                throw new IllegalArgumentException(
                    "Food name cannot be empty.");
            }

            int quantity = Integer.parseInt(
                quantityField.getText().trim());

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
            }

            LocalDate expiryDate = LocalDate.parse(
                expiryField.getText().trim());

            foods.add(new FoodItem(
                name, quantity, expiryDate));

            refreshTable();

            nameField.setText("");
            quantityField.setText("");
            expiryField.setText("");

            JOptionPane.showMessageDialog(
                this, "Food added successfully!");

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                "Please enter a valid whole number for quantity.");

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(this,
                "Please use YYYY-MM-DD for expiry date.");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                ex.getMessage());
        }
    }

    private void removeFood() {

        int row = inventoryTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a food item to remove.");
            return;
        }

        int modelRow = inventoryTable.convertRowIndexToModel(row);
        foods.remove(modelRow);
        refreshTable();

        JOptionPane.showMessageDialog(this,
            "Food removed successfully!");
    }

    private void checkExpiry() {

        int expiredCount = 0;
        int soonCount = 0;

        for (FoodItem food : foods) {

            if (food.getStatus().equals("Expired")) {
                expiredCount++;

            } else if (food.getStatus()
                    .equals("Expiring Soon")) {
                soonCount++;
            }
        }

        JOptionPane.showMessageDialog(this,
            "Expired items: " + expiredCount
            + "\nExpiring soon: " + soonCount);
    }
}

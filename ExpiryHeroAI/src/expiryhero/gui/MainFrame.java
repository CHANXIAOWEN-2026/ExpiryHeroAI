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
import java.awt.Font;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {

    private JTable inventoryTable;
    private DefaultTableModel tableModel;

    public MainFrame() {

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

        add(new JScrollPane(inventoryTable),
            BorderLayout.CENTER);

        JButton checkButton =
            new JButton("Check Expiry Status");

        checkButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this,
                "Expiry status is shown in the table."
            );
        });

        add(checkButton, BorderLayout.SOUTH);

        loadSampleData();
    }

    private void loadSampleData() {

        FoodItem[] foods = {
            new FoodItem("Milk", 2,
                LocalDate.now().plusDays(2)),

            new FoodItem("Bread", 1,
                LocalDate.now().minusDays(1)),

            new FoodItem("Apple", 5,
                LocalDate.now().plusDays(7))
        };

        for (FoodItem food : foods) {

            tableModel.addRow(new Object[]{
                food.getName(),
                food.getQuantity(),
                food.getExpiryDate(),
                food.getStatus()
            });
        }
    }
}
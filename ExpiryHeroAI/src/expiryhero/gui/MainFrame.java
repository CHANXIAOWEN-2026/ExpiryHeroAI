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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {

    private JTextField nameField;
    private JTextField quantityField;
    private JTextField expiryField;

    private JTable inventoryTable;
    private DefaultTableModel tableModel;

    private ArrayList<FoodItem> foods;

    // Live dashboard counters
    private JLabel totalCountLabel;
    private JLabel freshCountLabel;
    private JLabel soonCountLabel;
    private JLabel expiredCountLabel;

    // Modern ExpiryHero AI colour palette
    private final Color GREEN = new Color(22, 137, 79);
    private final Color RED = new Color(220, 53, 69);
    private final Color ORANGE = new Color(245, 158, 11);
    private final Color BLUE = new Color(37, 99, 190);
    private final Color BACKGROUND = new Color(242, 249, 245);

    private final Color DARK_GREEN = new Color(5, 82, 54);
    private final Color LIGHT_GREEN = new Color(226, 246, 232);
    private final Color LIGHT_BLUE = new Color(228, 243, 255);
    private final Color LIGHT_ORANGE = new Color(255, 245, 222);
    private final Color LIGHT_RED = new Color(255, 233, 235);

    public MainFrame() {

        foods = new ArrayList<>();

        // Window settings
        setTitle("ExpiryHero AI | Smart Food Waste Management");
        setSize(1050, 720);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(
                new BorderLayout(15, 15)
        );

        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        setContentPane(mainPanel);

        // Application title
        JLabel title = new JLabel(
                "ExpiryHero AI | Smart Food Waste Management",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(27, 105, 65));
        title.setBorder(
                BorderFactory.createEmptyBorder(5, 0, 10, 0)
        );

        mainPanel.add(title, BorderLayout.NORTH);

        // Central content
        JPanel contentPanel = new JPanel(
                new BorderLayout(15, 15)
        );

        contentPanel.setBackground(BACKGROUND);

        // Dashboard counters
        JPanel dashboardPanel = new JPanel(
                new GridLayout(1, 4, 15, 0)
        );

        dashboardPanel.setBackground(BACKGROUND);

        totalCountLabel = new JLabel("0");
        freshCountLabel = new JLabel("0");
        soonCountLabel = new JLabel("0");
        expiredCountLabel = new JLabel("0");

        dashboardPanel.add(
                createCounterCard(
                        "TOTAL FOOD",
                        totalCountLabel,
                        BLUE
                )
        );
        
        dashboardPanel.add(
                createCounterCard(
                        "FRESH",
                        freshCountLabel,
                        GREEN
                )
        );

        dashboardPanel.add(
                createCounterCard(
                        "EXPIRING SOON",
                        soonCountLabel,
                        ORANGE
                )
        );

        dashboardPanel.add(
                createCounterCard(
                        "EXPIRED",
                        expiredCountLabel,
                        RED
                )
        );

        // Food input panel
        JPanel inputPanel = new JPanel(
                new GridLayout(2, 3, 12, 8)
        );

        inputPanel.setBackground(Color.WHITE);

        inputPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                BorderFactory.createLineBorder(
                                        new Color(200, 225, 210)
                                ),
                                " Food Information "
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        nameField = new JTextField();
        quantityField = new JTextField();
        expiryField = new JTextField();

        styleTextField(nameField);
        styleTextField(quantityField);
        styleTextField(expiryField);

        inputPanel.add(new JLabel("Food Name:"));
        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(
                new JLabel("Expiry Date (YYYY-MM-DD):")
        );

        inputPanel.add(nameField);
        inputPanel.add(quantityField);
        inputPanel.add(expiryField);

        // Top section
        JPanel topSection = new JPanel(
                new BorderLayout(10, 15)
        );

        topSection.setBackground(BACKGROUND);
        topSection.add(
                dashboardPanel, BorderLayout.NORTH
        );
        topSection.add(
                inputPanel, BorderLayout.CENTER
        );

        contentPanel.add(
                topSection, BorderLayout.NORTH
        );

        // Inventory table
        String[] columns = {
            "Food Name",
            "Quantity",
            "Expiry Date",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        inventoryTable = new JTable(tableModel);

        inventoryTable.setRowHeight(35);
        inventoryTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        inventoryTable.setBackground(Color.WHITE);
        inventoryTable.setForeground(
                new Color(50, 60, 55)
        );

        inventoryTable.setSelectionBackground(
                new Color(210, 235, 220)
        );

        inventoryTable.setSelectionForeground(Color.BLACK);
        inventoryTable.setGridColor(
                new Color(225, 235, 228)
        );

        inventoryTable.setShowVerticalLines(false);
        inventoryTable.setFillsViewportHeight(true);

        inventoryTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // Table header
        inventoryTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        inventoryTable.getTableHeader().setBackground(GREEN);
        inventoryTable.getTableHeader().setForeground(Color.WHITE);
        inventoryTable.getTableHeader().setOpaque(true);

        inventoryTable.getTableHeader().setPreferredSize(
                new Dimension(0, 40)
        );

        // Colour-code food status
        inventoryTable.getColumnModel().getColumn(3)
                .setCellRenderer(
                        new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column
                );

                String status = value == null
                        ? "" : value.toString();

                setFont(
                        new Font("Segoe UI", Font.BOLD, 13)
                );

                if (isSelected) {
                    setForeground(Color.BLACK);
                } else {
                    switch (status) {
                        case "Expired":
                            setForeground(RED);
                            break;

                        case "Expiring Soon":
                            setForeground(ORANGE);
                            break;

                        case "Fresh":
                            setForeground(GREEN);
                            break;

                        default:
                            setForeground(Color.DARK_GRAY);
                    }
                }

                return this;
            }
        });

        JScrollPane scrollPane =
                new JScrollPane(inventoryTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(200, 225, 210)
                )
        );

        contentPanel.add(
                scrollPane, BorderLayout.CENTER
        );

        mainPanel.add(
                contentPanel, BorderLayout.CENTER
        );

        // Action buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 20, 5)
        );

        buttonPanel.setBackground(BACKGROUND);

        JButton addButton = new JButton("Add Food");
        JButton removeButton = new JButton("Remove Food");
        JButton checkButton = new JButton("Check Expiry");

        styleButton(addButton, GREEN);
        styleButton(removeButton, RED);
        styleButton(checkButton, BLUE);

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(checkButton);

        mainPanel.add(
                buttonPanel, BorderLayout.SOUTH
        );

        // Button actions
        addButton.addActionListener(e -> addFood());
        removeButton.addActionListener(e -> removeFood());
        checkButton.addActionListener(e -> checkExpiry());

        // Load initial sample foods
        loadSampleData();
    }

    // Modern rounded dashboard counter card
    private JPanel createCounterCard(String title, JLabel countLabel, Color colour) {
        Color pastel;
        String icon;

        switch (title) {
            case "TOTAL FOOD":
                pastel = LIGHT_BLUE;
                icon = "\u25A3";
                break;
            case "FRESH":
                pastel = LIGHT_GREEN;
                icon = "\u2713";
                break;
            case "EXPIRING SOON":
                pastel = LIGHT_ORANGE;
                icon = "\u23F0";
                break;
            default:
                pastel = LIGHT_RED;
                icon = "!";
                break;
        }

        RoundedPanel card = new RoundedPanel(pastel, 22);
        card.setLayout(new BorderLayout(10, 0));
        card.setPreferredSize(new Dimension(200, 125));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
        iconLabel.setForeground(colour);
        iconLabel.setPreferredSize(new Dimension(40, 60));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(DARK_GREEN);

        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        countLabel.setForeground(colour);

        textPanel.add(heading);
        textPanel.add(countLabel);
        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    // Style text fields
    private void styleTextField(JTextField field) {

        field.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        field.setBackground(Color.WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(200, 220, 205)
                        ),
                        BorderFactory.createEmptyBorder(
                                7, 8, 7, 8
                        )
                )
        );
    }

    // Style buttons
    private void styleButton(
            JButton button, Color colour) {

        button.setBackground(colour);
        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setPreferredSize(
                new Dimension(160, 42)
        );
    }

    // Sample food data
    private void loadSampleData() {

        foods.add(new FoodItem(
                "Milk", 2,
                LocalDate.now().plusDays(2)
        ));

        foods.add(new FoodItem(
                "Bread", 1,
                LocalDate.now().minusDays(1)
        ));

        foods.add(new FoodItem(
                "Apple", 5,
                LocalDate.now().plusDays(7)
        ));

        refreshTable();
    }

    // Refresh table and counters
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

        updateCounters();
    }

    // Automatically update dashboard
    
    private void updateCounters() {

        int total = foods.size();
        int fresh = 0;
        int expired = 0;
        int soon = 0;

        for (FoodItem food : foods) {

            String status = food.getStatus();

            if (status.equals("Expired")) {
                expired++;

            } else if (status.equals("Expiring Soon")) {
                soon++;

            } else if (status.equals("Fresh")) {
                fresh++;
            }
        }

        totalCountLabel.setText(String.valueOf(total));
        freshCountLabel.setText(String.valueOf(fresh));
        soonCountLabel.setText(String.valueOf(soon));
        expiredCountLabel.setText(String.valueOf(expired));
    }

    // Add food
    private void addFood() {

        try {

            String name = nameField.getText().trim();

            if (name.isEmpty()) {
                throw new IllegalArgumentException(
                        "Food name cannot be empty."
                );
            }

            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be greater than zero."
                );
            }

            LocalDate expiryDate = LocalDate.parse(
                    expiryField.getText().trim()
            );

            foods.add(new FoodItem(
                    name, quantity, expiryDate
            ));

            refreshTable();

            nameField.setText("");
            quantityField.setText("");
            expiryField.setText("");

            JOptionPane.showMessageDialog(
                    this,
                    "Food added successfully!"
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid whole number for quantity."
            );

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please use YYYY-MM-DD for expiry date."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );
        }
    }

    // Remove food
    private void removeFood() {

        int row = inventoryTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a food item to remove."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove this food?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow =
                inventoryTable.convertRowIndexToModel(row);

        foods.remove(modelRow);

        refreshTable();

        JOptionPane.showMessageDialog(
                this,
                "Food removed successfully!"
        );
    }

    // Check food expiry
    private void checkExpiry() {

        refreshTable();

        int expired = 0;
        int soon = 0;
        int fresh = 0;

        for (FoodItem food : foods) {

            String status = food.getStatus();

            switch (status) {
                case "Expired":
                    expired++;
                    break;

                case "Expiring Soon":
                    soon++;
                    break;

                default:
                    fresh++;
                    break;
            }
        }

        JOptionPane.showMessageDialog(
                this,
                "Expiry Check Results\n\n"
                + "Expired: " + expired + "\n"
                + "Expiring Soon: " + soon + "\n"
                + "Fresh: " + fresh
        );
    }
    // Draws rounded pastel backgrounds for the dashboard cards.
    private static class RoundedPanel extends JPanel {
        private final Color backgroundColor;
        private final int cornerRadius;

        RoundedPanel(Color backgroundColor, int cornerRadius) {
            this.backgroundColor = backgroundColor;
            this.cornerRadius = cornerRadius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                    cornerRadius, cornerRadius);
            g2.dispose();
        }
    }
}
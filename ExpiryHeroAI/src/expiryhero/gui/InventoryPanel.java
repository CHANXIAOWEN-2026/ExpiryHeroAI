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
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

public class InventoryPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable inventoryTable;

    public InventoryPanel() {
        super(new BorderLayout());
        String[] columns = {"Food Name", "Quantity", "Expiry Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.setRowHeight(35);
        inventoryTable.setFont(Theme.BODY_FONT);
        inventoryTable.setBackground(Color.WHITE);
        inventoryTable.setForeground(Theme.TEXT);
        inventoryTable.setSelectionBackground(new Color(210,235,220));
        inventoryTable.setSelectionForeground(Color.BLACK);
        inventoryTable.setShowVerticalLines(false);
        inventoryTable.setFillsViewportHeight(true);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.getTableHeader().setFont(Theme.BUTTON_FONT);
        inventoryTable.getTableHeader().setBackground(Theme.GREEN);
        inventoryTable.getTableHeader().setForeground(Color.WHITE);
        inventoryTable.getTableHeader().setOpaque(true);
        inventoryTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        inventoryTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value == null ? "" : value.toString();
                setFont(Theme.BUTTON_FONT);
                if (!isSelected) {
                    if ("Expired".equals(status)) setForeground(Theme.RED);
                    else if ("Expiring Soon".equals(status)) setForeground(Theme.ORANGE);
                    else if ("Fresh".equals(status)) setForeground(Theme.GREEN);
                    else setForeground(Theme.TEXT);
                }
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(inventoryTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);
    }

    public void showFoods(List<FoodItem> foods) {
        tableModel.setRowCount(0);
        for (FoodItem food : foods) {
            tableModel.addRow(new Object[] {
                    food.getName(), food.getQuantity(), food.getExpiryDate(), food.getStatus()
            });
        }
    }

    public int getSelectedModelRow() {
        int viewRow = inventoryTable.getSelectedRow();
        return viewRow < 0 ? -1 : inventoryTable.convertRowIndexToModel(viewRow);
    }

    public void focusTable() { inventoryTable.requestFocusInWindow(); }
}





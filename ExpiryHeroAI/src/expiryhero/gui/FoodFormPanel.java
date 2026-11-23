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
import javax.swing.*;

public class FoodFormPanel extends JPanel {
    private final JTextField nameField = new JTextField();
    private final JTextField quantityField = new JTextField();
    private final JTextField expiryField = new JTextField();

    public FoodFormPanel() {
        super(new GridLayout(2, 3, 12, 8));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(Theme.BORDER), " Food Information "),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        styleField(nameField);
        styleField(quantityField);
        styleField(expiryField);
        add(new JLabel("Food Name:"));
        add(new JLabel("Quantity:"));
        add(new JLabel("Expiry Date (YYYY-MM-DD):"));
        add(nameField);
        add(quantityField);
        add(expiryField);
    }

    private void styleField(JTextField field) {
        field.setFont(Theme.BODY_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(7, 8, 7, 8)));
    }

    public String getFoodName() { return nameField.getText().trim(); }
    public String getQuantityText() { return quantityField.getText().trim(); }
    public String getExpiryText() { return expiryField.getText().trim(); }
    public void clearFields() {
        nameField.setText("");
        quantityField.setText("");
        expiryField.setText("");
    }
}

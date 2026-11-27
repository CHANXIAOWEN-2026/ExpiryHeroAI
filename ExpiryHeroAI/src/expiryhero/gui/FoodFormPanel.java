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
import javax.swing.border.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public class FoodFormPanel extends JPanel {
    private final JTextField nameField = new JTextField();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JTextField expiryField = new JTextField();
    private static final Color ACCENT = new Color(24, 139, 83);
    private static final Color MUTED = new Color(101, 126, 113);
    private static final Color LINE = new Color(205, 229, 214);

    public FoodFormPanel() {
        super(new BorderLayout());
        setOpaque(false);
        RoundedPanel card = new RoundedPanel(Color.WHITE, 24);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 16, 20));

        JPanel headingRow = new JPanel(new BorderLayout(12, 0));
        headingRow.setOpaque(false);
        JLabel icon = new JLabel("+", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 25));
        icon.setForeground(ACCENT);
        icon.setOpaque(true);
        icon.setBackground(new Color(223, 245, 231));
        icon.setPreferredSize(new Dimension(42, 42));
        icon.setBorder(BorderFactory.createLineBorder(new Color(223, 245, 231), 1));
        headingRow.add(icon, BorderLayout.WEST);

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Add New Food");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Theme.DARK_GREEN);
        JLabel subtitle = new JLabel("Track your groceries and reduce food waste.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);
        headingText.add(title);
        headingText.add(Box.createVerticalStrut(2));
        headingText.add(subtitle);
        headingRow.add(headingText, BorderLayout.CENTER);
        card.add(headingRow, BorderLayout.NORTH);

        styleField(nameField);
        styleField(expiryField);
        nameField.setToolTipText("Example: Fresh Milk");
        expiryField.setToolTipText("Enter YYYY-MM-DD or choose from calendar");

        quantitySpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        quantitySpinner.setPreferredSize(new Dimension(100, 42));
        quantitySpinner.setBorder(new CompoundBorder(
                new RoundedBorder(18, LINE),
                BorderFactory.createEmptyBorder(1, 5, 1, 3)));
        if (quantitySpinner.getEditor() instanceof JSpinner.DefaultEditor) {
            JFormattedTextField input = ((JSpinner.DefaultEditor) quantitySpinner.getEditor()).getTextField();
            input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            input.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 5));
        }

        JButton calendarButton = new RoundedButton("Choose Date");
        calendarButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        calendarButton.setForeground(Theme.DARK_GREEN);
        calendarButton.setBackground(new Color(223, 245, 231));
        calendarButton.setFocusPainted(false);
        calendarButton.setOpaque(false);
        calendarButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        calendarButton.setPreferredSize(new Dimension(128, 42));
        calendarButton.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        calendarButton.setToolTipText("Open calendar to select an expiry date");
        calendarButton.addActionListener(e -> showCalendar(calendarButton));

        JPanel dateInput = new JPanel(new BorderLayout(8, 0));
        dateInput.setOpaque(false);
        dateInput.add(expiryField, BorderLayout.CENTER);
        dateInput.add(calendarButton, BorderLayout.EAST);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weighty = 0;
        gbc.gridx = 0;
        gbc.weightx = 1.8;
        gbc.insets = new Insets(0, 0, 0, 14);
        fields.add(fieldGroup("Food Name", "e.g. Milk, Bread, Apples", nameField), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        fields.add(fieldGroup("Quantity", "Number of items", quantitySpinner), gbc);
        gbc.gridx = 2;
        gbc.weightx = 2.1;
        gbc.insets = new Insets(0, 0, 0, 0);
        fields.add(fieldGroup("Expiry Date", "Type YYYY-MM-DD or use calendar", dateInput), gbc);
        card.add(fields, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    private JPanel fieldGroup(String labelText, String hint, JComponent field) {
        JPanel group = new JPanel(new BorderLayout(0, 5));
        group.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(Theme.DARK_GREEN);
        JLabel helper = new JLabel(hint);
        helper.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        helper.setForeground(MUTED);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        group.add(helper, BorderLayout.SOUTH);
        return group;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(145, 42));
        field.setBackground(Color.WHITE);
        field.setForeground(Theme.TEXT);
        field.setBorder(new CompoundBorder(
                new RoundedBorder(18, LINE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    private void showCalendar(JButton anchor) {
        LocalDate initial;
        try {
            initial = LocalDate.parse(expiryField.getText().trim());
        } catch (DateTimeParseException ex) {
            initial = LocalDate.now();
        }
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(LINE));
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        popup.add(content);
        YearMonth[] displayed = {YearMonth.from(initial)};
        Runnable[] redraw = new Runnable[1];
        redraw[0] = () -> {
            content.removeAll();
            JPanel navigation = new JPanel(new BorderLayout());
            navigation.setOpaque(false);
            JButton previous = new JButton("<");
            JButton next = new JButton(">");
            JLabel monthTitle = new JLabel(
                    displayed[0].getMonth().toString() + " " + displayed[0].getYear(),
                    SwingConstants.CENTER);
            monthTitle.setFont(Theme.HEADING_FONT);
            previous.addActionListener(e -> {
                displayed[0] = displayed[0].minusMonths(1);
                redraw[0].run();
            });
            next.addActionListener(e -> {
                displayed[0] = displayed[0].plusMonths(1);
                redraw[0].run();
            });
            navigation.add(previous, BorderLayout.WEST);
            navigation.add(monthTitle, BorderLayout.CENTER);
            navigation.add(next, BorderLayout.EAST);
            content.add(navigation, BorderLayout.NORTH);
            JPanel days = new JPanel(new GridLayout(0, 7, 3, 3));
            days.setOpaque(false);
            for (String dayName : new String[]{"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"}) {
                JLabel header = new JLabel(dayName, SwingConstants.CENTER);
                header.setFont(new Font("Segoe UI", Font.BOLD, 11));
                days.add(header);
            }
            int blanks = displayed[0].atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < blanks; i++) days.add(new JLabel(""));
            for (int day = 1; day <= displayed[0].lengthOfMonth(); day++) {
                LocalDate date = displayed[0].atDay(day);
                JButton dayButton = new JButton(Integer.toString(day));
                dayButton.setMargin(new Insets(3, 3, 3, 3));
                dayButton.setPreferredSize(new Dimension(36, 32));
                dayButton.setFocusPainted(false);
                if (date.equals(LocalDate.now())) dayButton.setBackground(Theme.LIGHT_GREEN);
                dayButton.addActionListener(e -> {
                    expiryField.setText(date.toString());
                    popup.setVisible(false);
                });
                days.add(dayButton);
            }
            content.add(days, BorderLayout.CENTER);
            content.revalidate();
            content.repaint();
            popup.pack();
        };
        redraw[0].run();
        popup.show(anchor, 0, anchor.getHeight());
    }

    // Existing MainFrame integration methods — preserved.
    public String getFoodName() { return nameField.getText().trim(); }
    public String getQuantityText() {
        try {
            quantitySpinner.commitEdit();
        } catch (java.text.ParseException ex) {
            return "invalid";
        }
        return quantitySpinner.getValue().toString();
    }
    public String getExpiryText() { return expiryField.getText().trim(); }
    public void clearFields() {
        nameField.setText("");
        quantitySpinner.setValue(1);
        expiryField.setText("");
    }

    // Rounded outline for text fields and quantity spinner.
    private static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(2, 2, 2, 2);
            return insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g,
                                int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(x + 1, y + 1, width - 3, height - 3,
                             radius, radius);
            g2.dispose();
        }
    }

    // Custom-painted calendar button with genuinely rounded corners.
    private static class RoundedButton extends JButton {
        RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed()
                    ? new Color(190, 231, 205)
                    : getModel().isRollover()
                        ? new Color(208, 240, 220)
                        : new Color(223, 245, 231));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(LINE);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

}


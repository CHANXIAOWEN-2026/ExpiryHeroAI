package expiryhero;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** xw: the two kitchen screens share the same objects as the Scanner menu. */
public class ExpiryHeroGUI implements ActionListener {
    private final ExpiryHeroAI app;
    private final JFrame frame = new JFrame("ExpiryHero AI");
    private final DefaultTableModel rows = new DefaultTableModel();
    private final JTable table = new JTable(rows);
    private final JTextField search = new JTextField(16);
    private final JTextArea output = new JTextArea("Open Inventory to add a grocery lot, or choose a dashboard tool.");
    private final JLabel totals = new JLabel(), status = new JLabel(" ");

    public static void open(ExpiryHeroAI app) {
        new ExpiryHeroGUI(app);
    }

    private ExpiryHeroGUI(ExpiryHeroAI app) {
        this.app = app;
        frame.add(new JLabel("Welcome to ExpiryHero AI!"), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboard());
        tabs.addTab("Inventory", inventoryPanel());
        frame.add(tabs, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.setSize(850, 550);
        frame.setMinimumSize(new Dimension(680, 440));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        refresh();
        frame.setVisible(true);
    }

    private JPanel dashboard() {
        JPanel panel = new JPanel(new BorderLayout(8, 12));
        panel.add(totals, BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(0, 3, 6, 6));
        addButtons(actions, new String[]{"Weekly report", "Export report", "About / SDGs", "Meal idea (AI)",
                "Waste advice (AI)", "Learning progress", "Kitchen challenge"});
        panel.add(actions, BorderLayout.SOUTH);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    private JPanel inventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Find a lot"));
        filter.add(search);
        search.setActionCommand("Search");
        search.addActionListener(this);
        addButtons(filter, new String[]{"Search", "Show all", "Storage tip"});
        panel.add(filter, BorderLayout.NORTH);
        String[] columns = {"ID", "Grocery", "Type", "Category", "Quantity", "Printed date", "RM / unit", "Status"};
        int columnCount = columns.length;
        for (int i = 0; i < columnCount; i++) rows.addColumn(columns[i]);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel actions = new JPanel(new GridLayout(1, 0, 6, 0));
        addButtons(actions, new String[]{"Add lot", "Edit lot", "Delete lot", "Record use", "Record waste"});
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    /** Every button registers this same listener. Its label is the action command. */
    private void addButtons(JPanel panel, String[] names) {
        int count = names.length;
        for (int i = 0; i < count; i++) {
            JButton button = new JButton(names[i]);
            button.addActionListener(this);
            if (names[i].endsWith("(AI)")) button.setToolTipText("ILMU connection timeout 5 s; response timeout 15 s.");
            panel.add(button);
        }
    }

    /** Rebuild the table in date order; use the manager's own search rules. */
    private void refresh() {
        rows.setRowCount(0);
        GroceryItem[] stock = app.inventory.sortedItems();
        int count = stock.length, soon = 0, past = 0;
        for (int i = 0; i < count; i++) {
            GroceryItem item = stock[i];
            String state = item.getExpiryStatus();
            if (state.equals("Expiring Soon")) soon++;
            if (state.equals("Past Date")) past++;
            if (app.inventory.matches(item, search.getText())) {
                Object[] row = {item.getId(), item.getName(), item.getType(), item.getCategory(),
                        item.getQuantity(), item.getExpiryDate(), item.priceText(), state};
                int cellCount = row.length;
                if (cellCount != rows.getColumnCount()) throw new IllegalStateException("Inventory column count mismatch.");
                rows.addRow(row);
            }
        }
        totals.setText("Kitchen stock    " + count + " lots     |     " + soon + " expiring soon     |     " + past + " past date");
        status.setText(rows.getRowCount() + " of " + count + " lots shown in Inventory");
    }

    private GroceryItem selected() {
        int row = table.getSelectedRow();
        if (row < 0) throw new InvalidInputException("Select a lot in the inventory table first.");
        return app.inventory.findItem(ConsoleApp.integer(rows.getValueAt(row, 0).toString()));
    }

    /** Preserve the student's entries when a field is invalid. */
    private void editForm(String action, GroceryItem item) throws IOException {
        boolean adding = item == null;
        String[] labels = {"Grocery name", "Category", "Type (Fresh / Packaged / Frozen)",
                "Quantity (units)", "Printed date (YYYY-MM-DD)", "Price per unit (RM)"};
        String[] values = {"", "", "Fresh", "1", DateHelper.today(), "0.00"};
        int id;
        if (adding) id = app.inventory.nextId();
        else {
            id = item.getId();
            values = new String[]{item.getName(), item.getCategory(), item.getType(),
                    Integer.toString(item.getQuantity()), item.getExpiryDate(), item.priceText()};
        }
        int count = labels.length;
        JTextField[] fields = new JTextField[count];
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        for (int i = 0; i < count; i++) {
            fields[i] = new JTextField(values[i], 18);
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
        }
        while (JOptionPane.showConfirmDialog(frame, form, action + " #" + id, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                saveLot(id, adding, fields);
                return;
            } catch (InvalidInputException ex) { JOptionPane.showMessageDialog(frame, ex.getMessage()); }
        }
    }

    private void saveLot(int id, boolean adding, JTextField[] fields) throws IOException {
        GroceryItem change = InventoryManager.makeItem(fields[2].getText().trim(), id,
                fields[0].getText(), fields[1].getText(), ConsoleApp.integer(fields[3].getText()),
                fields[4].getText().trim(), ConsoleApp.decimal(fields[5].getText()));
        if (adding) {
            if (!app.inventory.addItem(change)) throw new InvalidInputException("Cannot add this lot. Check capacity and ID.");
        } else app.inventory.editItem(change);
        search.setText("");
        refresh();
        status.setText("Saved lot #" + id);
    }

    private void changeStock(String action) throws IOException {
        GroceryItem item = selected();
        if (action.equals("Delete lot")) {
            int answer = JOptionPane.showConfirmDialog(frame, "Remove " + item.getName() + " without recording use or waste?",
                    "Delete lot #" + item.getId(), JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
            app.inventory.deleteItem(item.getId());
        } else {
            String quantity = JOptionPane.showInputDialog(frame, item.getName() + " has " + item.getQuantity()
                    + " units. How many?", action, JOptionPane.QUESTION_MESSAGE);
            if (quantity == null) return;
            app.waste.record(item.getId(), ConsoleApp.integer(quantity), action.equals("Record waste"));
        }
        refresh();
        status.setText(action + " saved for lot #" + item.getId());
    }

    public void actionPerformed(ActionEvent event) {
        String action = event.getActionCommand();
        try {
            switch (action) {
                case "Search": refresh(); break;
                case "Show all": search.setText(""); refresh(); break;
                case "Add lot": editForm(action, null); break;
                case "Edit lot": editForm(action, selected()); break;
                case "Storage tip": JOptionPane.showMessageDialog(frame, selected().getStorageTip(), action, JOptionPane.INFORMATION_MESSAGE); break;
                case "Delete lot": case "Record use": case "Record waste": changeStock(action); break;
                case "Weekly report": output.setText(app.waste.weeklyReport()); break;
                case "Export report": output.setText("Saved report.txt in the working folder.\n\n" + app.waste.exportReport()); break;
                case "Meal idea (AI)": output.setText(app.meals.recipe()); break;
                case "Waste advice (AI)": output.setText(app.meals.wasteAdvice()); break;
                case "Kitchen challenge":
                    String question = app.newQuestion();
                    output.setText(question);
                    String choice = JOptionPane.showInputDialog(frame, question, action, JOptionPane.QUESTION_MESSAGE);
                    if (choice != null) output.setText(question + "\n\n" + app.answer(ConsoleApp.integer(choice)));
                    break;
                case "Learning progress": output.setText(app.score()); break;
                case "About / SDGs": output.setText(ConsoleApp.about()); break;
            }
            output.setCaretPosition(0);
        } catch (IOException | InvalidInputException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Check this action", JOptionPane.WARNING_MESSAGE);
        }
    }
}

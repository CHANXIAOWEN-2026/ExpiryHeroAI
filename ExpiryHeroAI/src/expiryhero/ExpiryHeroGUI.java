package expiryhero;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Module owner: xw. The dashboard and the inventory table use the console's kitchen. */
public class ExpiryHeroGUI implements ActionListener {
    private final ExpiryHeroAI app;
    private final JFrame frame = new JFrame("ExpiryHero AI");
    private final JTabbedPane tabs = new JTabbedPane();
    private final DefaultTableModel rows = new DefaultTableModel();
    private final JTable table = new JTable(rows);
    private final JTextField search = new JTextField(16);
    private final JTextArea output = new JTextArea();
    private final JLabel totals = new JLabel();
    private final JLabel status = new JLabel(" ");

    /** Console choice 13 hands over its existing kitchen object. */
    public static void open(ExpiryHeroAI app) {
        new ExpiryHeroGUI(app);
    }

    /** Create the two tabs, display the stock and open the window. */
    private ExpiryHeroGUI(ExpiryHeroAI app) {
        this.app = app;
        frame.add(new JLabel("Welcome to ExpiryHero AI!"), BorderLayout.NORTH);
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

    /** The dashboard shows stock totals and displays the result of the last tool used. */
    private JPanel dashboard() {
        JPanel panel = new JPanel(new BorderLayout(8, 12));
        panel.add(totals, BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(0, 3, 6, 6));
        String[] names = {"Weekly report", "Export report", "About / SDGs", "Meal idea (AI)",
                "Waste advice (AI)", "Learning progress", "Kitchen challenge", "Load demo kitchen"};
        addButtons(actions, names);
        panel.add(actions, BorderLayout.SOUTH);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setText("Open Inventory to add a grocery lot, or choose a dashboard tool.");
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    /** The table is read-only. Stock changes go through the validated forms below it. */
    private JPanel inventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Find a lot"));
        filter.add(search);
        search.setActionCommand("Search");
        search.addActionListener(this);
        addButtons(filter, new String[]{"Search", "Show all", "Storage tip"});
        panel.add(filter, BorderLayout.NORTH);

        String[] columns = {"ID", "Grocery", "Type", "Category", "Quantity", "Printed date",
                "RM / unit", "Status"};
        int columnCount = columns.length;
        for (int i = 0; i < columnCount; i++) {
            rows.addColumn(columns[i]);
        }
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 0, 6, 0));
        String[] buttons = {"Add lot", "Edit lot", "Delete lot", "Record use", "Record waste"};
        addButtons(actions, buttons);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    /** All buttons call one listener. Swing supplies the button label as its action command. */
    private void addButtons(JPanel panel, String[] names) {
        int buttonCount = names.length;
        for (int i = 0; i < buttonCount; i++) {
            JButton button = new JButton(names[i]);
            button.addActionListener(this);
            if (names[i].endsWith("(AI)")) {
                button.setToolTipText("ILMU connection timeout 5 s; response timeout 15 s.");
            }
            panel.add(button);
        }
    }

    /** Show the same totals as the console and list matching lots in date order. */
    private void refresh() {
        rows.setRowCount(0);
        GroceryItem[] stock = app.inventory.sortedItems();
        int lotCount = stock.length;
        for (int i = 0; i < lotCount; i++) {
            GroceryItem item = stock[i];
            if (app.inventory.matches(item, search.getText())) {
                addRow(item, item.getExpiryStatus());
            }
        }
        totals.setText(ConsoleApp.kitchenSummary(app.inventory));
        status.setText(rows.getRowCount() + " of " + lotCount + " lots shown in Inventory");
    }

    /** Write one grocery into the eight displayed columns. */
    private void addRow(GroceryItem item, String state) {
        Object[] row = {item.getId(), item.getName(), item.getType(), item.getCategory(),
                GroceryItem.unitsText(item.getQuantity()), item.getExpiryDate(),
                item.priceText(), state};
        int cellCount = row.length;
        if (cellCount != rows.getColumnCount()) {
            throw new IllegalStateException("Inventory column count mismatch.");
        }
        rows.addRow(row);
    }

    /** The ID stays the same when searching or sorting changes a lot's row number. */
    private GroceryItem selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new InvalidInputException("Select a lot in the inventory table first.");
        }
        String idText = rows.getValueAt(row, 0).toString();
        return app.inventory.findItem(ConsoleApp.integer(idText));
    }

    /** Prefill the six fields from the selected lot, or use defaults when adding. */
    private void editForm(String action, GroceryItem item) throws IOException {
        boolean adding = item == null;
        int id;
        String[] values = {"", "", "Fresh", "1", DateHelper.today(), "0.00"};
        if (adding) {
            id = app.inventory.nextId();
        } else {
            id = item.getId();
            values[0] = item.getName();
            values[1] = item.getCategory();
            values[2] = item.getType();
            values[3] = Integer.toString(item.getQuantity());
            values[4] = item.getExpiryDate();
            values[5] = item.priceText();
        }
        int fieldCount = values.length;
        JTextField[] fields = new JTextField[fieldCount];
        JPanel form = formPanel(values, fields);
        String title = action + " #" + id;
        confirmForm(form, title, id, adding, fields);
    }

    /** Pair each visible field label with its editable value. */
    private JPanel formPanel(String[] values, JTextField[] fields) {
        String[] labels = {"Grocery name", "Category", "Type (Fresh / Packaged / Frozen)",
                "Quantity (units)", "Printed date (YYYY-MM-DD)", "Price per unit (RM)"};
        int fieldCount = labels.length;
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        for (int i = 0; i < fieldCount; i++) {
            fields[i] = new JTextField(values[i], 18);
            JLabel label = new JLabel(labels[i]);
            label.setLabelFor(fields[i]);
            form.add(label);
            form.add(fields[i]);
        }
        return form;
    }

    /** An invalid number or date reopens the same fields so the user can correct them. */
    private void confirmForm(JPanel form, String title, int id, boolean adding,
            JTextField[] fields) throws IOException {
        while (true) {
            int response = JOptionPane.showConfirmDialog(frame, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (response != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                saveLot(id, adding, fields);
                return;
            } catch (InvalidInputException error) {
                showProblem("Check your input: " + error.getMessage());
            }
        }
    }

    /** Reuse the same parsing and inventory checks as the console. */
    private void saveLot(int id, boolean adding, JTextField[] fields) throws IOException {
        String name = fields[0].getText();
        String category = fields[1].getText();
        String type = fields[2].getText().trim();
        int quantity = ConsoleApp.integer(fields[3].getText());
        String date = fields[4].getText().trim();
        double price = ConsoleApp.decimal(fields[5].getText());
        GroceryItem change = InventoryManager.makeItem(type, id, name, category,
                quantity, date, price);
        if (adding) {
            if (!app.inventory.addItem(change)) {
                throw new InvalidInputException("Cannot add lot. Check its ID and capacity.");
            }
        } else {
            app.inventory.editItem(change);
        }
        search.setText("");
        refresh();
        status.setText("Saved lot #" + id);
    }

    /** Delete corrects an inventory entry. Record use and Record waste log food movements. */
    private void changeStock(String action) throws IOException {
        GroceryItem item = selected();
        if (action.equals("Delete lot")) {
            String confirm = "Remove " + item.getName() + " without recording use or waste?";
            int response = JOptionPane.showConfirmDialog(frame, confirm, "Delete lot #"
                    + item.getId(), JOptionPane.YES_NO_OPTION);
            if (response != JOptionPane.YES_OPTION) {
                return;
            }
            app.inventory.deleteItem(item.getId());
        } else {
            String prompt = item.getName() + " has " + GroceryItem.unitsText(item.getQuantity())
                    + ". How many?";
            String input = JOptionPane.showInputDialog(frame, prompt, action,
                    JOptionPane.QUESTION_MESSAGE);
            if (input == null) {
                return;
            }
            int quantity = ConsoleApp.integer(input);
            boolean wasted = action.equals("Record waste");
            app.waste.record(item.getId(), quantity, wasted);
        }
        refresh();
        status.setText(action + " saved for lot #" + item.getId());
    }

    /** The inventory tab routes editing, searching and stock movement buttons. */
    private void inventoryAction(String action) throws IOException {
        switch (action) {
            case "Search":
                refresh();
                break;
            case "Show all":
                search.setText("");
                refresh();
                break;
            case "Add lot":
                editForm(action, null);
                break;
            case "Edit lot":
                editForm(action, selected());
                break;
            case "Storage tip":
                String tip = selected().getStorageTip();
                JOptionPane.showMessageDialog(frame, tip, action, JOptionPane.INFORMATION_MESSAGE);
                break;
            case "Delete lot":
            case "Record use":
            case "Record waste":
                changeStock(action);
                break;
            default:
                throw new InvalidInputException("Unknown inventory action.");
        }
    }

    /** Dashboard buttons display a report, AI response, challenge, score or project summary. */
    private void dashboardAction(String action) throws IOException {
        switch (action) {
            case "Weekly report":
                output.setText(app.waste.weeklyReport());
                break;
            case "Export report":
                String report = app.waste.exportReport();
                output.setText("Saved report.txt in the working folder.\n\n" + report);
                break;
            case "Meal idea (AI)":
                output.setText(app.recipe.run());
                break;
            case "Waste advice (AI)":
                output.setText(app.wasteAdvice.run());
                break;
            case "Kitchen challenge":
                practise();
                break;
            case "Learning progress":
                output.setText(app.learning.score());
                break;
            case "About / SDGs":
                output.setText(ConsoleApp.about());
                break;
            case "Load demo kitchen":
                output.setText(app.loadDemoKitchen());
                search.setText("");
                refresh();
                break;
            default:
                throw new InvalidInputException("Unknown dashboard action.");
        }
        output.setCaretPosition(0);
    }

    /** Cancel leaves this question unscored. Only a submitted answer changes progress. */
    private void practise() throws IOException {
        String question = app.learning.newQuestion();
        output.setText(question);
        String choice = JOptionPane.showInputDialog(frame, question, "Kitchen challenge",
                JOptionPane.QUESTION_MESSAGE);
        if (choice != null) {
            int number = ConsoleApp.integer(choice);
            output.setText(question + "\n\n" + app.learning.answer(number));
        }
    }

    private void showProblem(String message) {
        JOptionPane.showMessageDialog(frame, message, "Check this action",
                JOptionPane.WARNING_MESSAGE);
    }

    /** Swing sends every button click and the search field's Enter key to this listener. */
    @Override
    public void actionPerformed(ActionEvent event) {
        String action = event.getActionCommand();
        try {
            if (tabs.getSelectedIndex() == 0) {
                dashboardAction(action);
            } else {
                inventoryAction(action);
            }
        } catch (IOException error) {
            refresh();
            showProblem("File error: " + error.getMessage());
        } catch (InvalidInputException error) {
            showProblem("Check your input: " + error.getMessage());
        }
    }
}

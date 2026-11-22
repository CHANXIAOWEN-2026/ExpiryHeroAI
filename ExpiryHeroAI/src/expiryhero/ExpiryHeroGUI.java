package expiryhero;

import java.awt.*;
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
        frame.add(header(), BorderLayout.NORTH);
        tabs.addTab("Dashboard", dashboard());
        tabs.addTab("Inventory", inventoryPanel());
        frame.add(tabs, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.setSize(1000, 650);
        frame.setMinimumSize(new Dimension(760, 500));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        refresh();
        frame.setVisible(true);
    }

    /** Keep the kitchen name, sharing goal and live stock count above both tabs. */
    private JPanel header() {
        JPanel band = new JPanel(new BorderLayout(12, 4));
        band.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        band.setBackground(new Color(32, 75, 61));
        JLabel title = new JLabel("ExpiryHero AI");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel tagline = new JLabel("Use food in time. Share what you can.");
        title.setForeground(Color.WHITE);
        tagline.setForeground(Color.WHITE);
        totals.setForeground(Color.WHITE);
        band.add(title, BorderLayout.CENTER);
        band.add(tagline, BorderLayout.SOUTH);
        band.add(totals, BorderLayout.EAST);
        return band;
    }

    /** Put related actions together and show their results directly underneath. */
    private JPanel dashboard() {
        JPanel panel = new JPanel(new BorderLayout(8, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 8, 12));
        JPanel actions = new JPanel(new GridLayout(1, 3, 10, 0));
        actions.add(buttonGroup("Community kitchen", new String[]{"Load demo kitchen",
            "Meal idea (AI)", "Share food with community"}));
        actions.add(buttonGroup("Waste and reports", new String[]{"Weekly report", "Export report",
            "Waste advice (AI)"}));
        actions.add(buttonGroup("Learning", new String[]{"Kitchen challenge", "Learning progress",
            "About / SDGs"}));
        panel.add(actions, BorderLayout.NORTH);
        // Use one built-in reading font for both grocery rows and longer results.
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        output.setFont(table.getFont());
        output.setMargin(new Insets(10, 12, 10, 12));
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setText("Open Inventory to add a grocery lot, or choose a dashboard tool.");
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    /** A titled Swing panel keeps each group of buttons together at any window size. */
    private JPanel buttonGroup(String title, String[] names) {
        JPanel group = new JPanel(new GridLayout(0, 1, 0, 4));
        group.setBorder(BorderFactory.createTitledBorder(title));
        addButtons(group, names);
        return group;
    }

    /** The table is read-only. Stock changes go through the validated forms below it. */
    private JPanel inventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Find a lot"));
        filter.add(search);
        search.setActionCommand("Search");
        search.addActionListener(this);
        addButtons(filter, new String[]{"Search", "Show all", "Storage tip"});
        panel.add(filter, BorderLayout.NORTH);

        rows.setColumnIdentifiers(new String[]{"ID", "Grocery", "Type", "Category", "Quantity",
            "Printed date", "RM / unit", "Status"});
        // Text and colour show the date status, including when the row is selected.
        table.getColumn("Status").setCellRenderer(new StatusCellRenderer());
        table.getColumn("ID").setMaxWidth(55);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 0, 6, 0));
        addButtons(actions, new String[]{"Add lot", "Edit lot", "Delete lot", "Record use",
            "Record waste"});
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
    private void addRow(GroceryItem lot, String state) {
        rows.addRow(new Object[]{lot.getId(), lot.getName(), lot.getType(), lot.getCategory(),
            GroceryItem.unitsText(lot.getQuantity()), lot.getExpiryDate(), lot.priceText(), state});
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
        int id = app.inventory.nextId();
        String[] values = {"", "", "Fresh", "1", DateHelper.today(), "0.00"};
        if (!adding) {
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
        confirmForm(form, action + " #" + id, id, adding, fields);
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
                output.setText("Saved report.txt in the working folder.\n\n"
                        + app.waste.exportReport());
                break;
            case "Meal idea (AI)":
                output.setText(app.recipe.run());
                break;
            case "Share food with community":
                // Preparing a draft is optional; cancelling here writes no files.
                int audience = JOptionPane.showOptionDialog(frame, "Who will receive the draft?",
                        action, JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                        null, new String[]{"Roommates", "Community group", "Cancel"}, "Roommates");
                if (audience == 0 || audience == 1) {
                    app.share.setAudience(audience + 1);
                    output.setText(app.share.run());
                }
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
        // The dashboard result replaces a previous inventory confirmation.
        status.setText(" ");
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

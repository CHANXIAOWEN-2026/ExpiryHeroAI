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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

/** Inventory display with search, status filter and earliest-expiry sorting. */
public class InventoryPanel extends JPanel {
    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField = new JTextField(13);
    private final JComboBox<String> statusFilter = new JComboBox<>(
            new String[]{"All Status", "Fresh", "Expiring Soon", "Expired"});

    private final JComboBox<String> languageFilter = new JComboBox<>(
            new String[]{"Match selected language", "All ingredients"});

    private void configureLanguageFilter() {
        ModernDropdown.apply(languageFilter);
        languageFilter.setPreferredSize(new Dimension(270, 38));
        languageFilter.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText("All ingredients".equals(value)
                        ? InventoryLanguage.pick("All ingredients", "Semua bahan", "所有食材", "அனைத்து உணவுப் பொருட்கள்")
                        : InventoryLanguage.pick("Match selected language", "Padankan bahasa dipilih", "匹配所选语言", "தேர்ந்தெடுத்த மொழியுடன் பொருந்தும்"));
                ModernDropdown.cell(this, index, selected);
                return this;
            }
        });
    }

    private boolean matchesSelectedLanguage(String foodName) {
        return languageFilter.getSelectedIndex() == 1
                || expiryheroai.RecipeFeature.matchesLanguage(foodName,
                        InventoryLanguage.pick("en", "ms", "zh", "ta"));
    }

    public InventoryPanel() {
        super(new BorderLayout());
        setOpaque(false);

        RoundedSurface card = new RoundedSurface(Color.WHITE, 24);
        card.setLayout(new BorderLayout(0, 9));
        card.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        add(card, BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        JLabel title = new JLabel("\u2261  Food Inventory");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Theme.DARK_GREEN);
        header.add(title, BorderLayout.NORTH);

        JPanel tools = new JPanel(new GridBagLayout());
        tools.setOpaque(false);
        searchField.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        searchField.setToolTipText("Search by food name");
        searchField.setPreferredSize(new Dimension(190, 38));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new RoundOutline(14, new Color(185, 214, 197)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        statusFilter.setFont(Theme.BODY_FONT);
        statusFilter.setPreferredSize(new Dimension(145, 38));
        ModernDropdown.apply(statusFilter);
        GridBagConstraints tool = new GridBagConstraints();
        tool.gridy = 0;
        tool.insets = new Insets(0, 0, 0, 8);
        tool.fill = GridBagConstraints.HORIZONTAL;
        tools.add(new JLabel("Search:"), tool);
        tool.weightx = 1;
        tools.add(searchField, tool);
        tool.weightx = 0.65;
        tools.add(statusFilter, tool);
        header.add(tools, BorderLayout.CENTER);
        configureLanguageFilter();
        tool.weightx = 1;
        tool.insets = new Insets(0, 0, 0, 0);
        tools.add(languageFilter, tool);
        card.add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Food Name", "Quantity", "Expiry Date", "Status", "Days Left"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                return column == 1 ? Integer.class : String.class;
            }
        };
        table = new JTable(model);
        table.setFont(Theme.BODY_FONT);
        table.setRowHeight(38);
        table.setPreferredScrollableViewportSize(new Dimension(500, 192));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(187, 221, 251));
        table.setSelectionForeground(Theme.DARK_GREEN);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBackground(new Color(18, 133, 81));
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setOpaque(true);
        tableHeader.setReorderingAllowed(false);
        tableHeader.setPreferredSize(new Dimension(0, 40));
        tableHeader.setDefaultRenderer(new HeaderRenderer(tableHeader.getDefaultRenderer()));

        table.setDefaultRenderer(Object.class, new FoodCellRenderer());
        table.setDefaultRenderer(Integer.class, new FoodCellRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusBadgeRenderer());

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        // ISO dates sort naturally; earliest date (most urgent) appears first.
        sorter.toggleSortOrder(2);
        sorter.sort();
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { updateFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { updateFilter(); }
        });
        statusFilter.addActionListener(e -> updateFilter());
        languageFilter.addActionListener(e -> updateFilter());

        JScrollPane scroll = new JScrollPane(table);
        styleScrollBar(scroll);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(222, 235, 226)));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setMinimumSize(new Dimension(0, 0));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        card.add(scroll, BorderLayout.CENTER);
    }

    public void refreshLanguage(){
        String[] names={"Food Name","Quantity","Expiry Date","Status","Days Left"};
        for(int i=0;i<names.length;i++)table.getColumnModel().getColumn(i).setHeaderValue(InventoryLanguage.t(names[i]));
        statusFilter.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                JLabel l=(JLabel)super.getListCellRendererComponent(list,value,index,selected,focus);
                l.setText(InventoryLanguage.t(l.getText()));ModernDropdown.cell(l,index,selected);return l;
            }
        });
        languageFilter.repaint();
        updateFilter();
        statusFilter.setFont(Theme.displayFont(InventoryLanguage.t("All Status")+InventoryLanguage.t("Expiring Soon"),Font.PLAIN,13));table.getTableHeader().repaint();table.repaint();statusFilter.repaint();
    }
    private void updateFilter() {
        final String query = searchField.getText().trim().toLowerCase();
        final String status = (String) statusFilter.getSelectedItem();
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String foodName = String.valueOf(entry.getValue(0)).toLowerCase();
                String foodStatus = String.valueOf(entry.getValue(3));
                return matchesSelectedLanguage(String.valueOf(entry.getValue(0)))
                        && foodName.contains(query)
                        && ("All Status".equals(status) || foodStatus.equals(status));
            }
        });
    }

    public void showFoods(FoodItem[] foods) {
        model.setRowCount(0);
        LocalDate today = LocalDate.now();
        for (FoodItem food : foods) {
            long days = ChronoUnit.DAYS.between(today, food.getExpiryDate());
            String daysText = days < 0 ? "Expired" : days == 0 ? "Today"
                    : days == 1 ? "1 day" : days + " days";
            model.addRow(new Object[]{food.getName(), food.getQuantity(),
                    food.getExpiryDate().toString(), food.getStatus(), daysText});
        }
        updateFilter();
    }

    // Preserve original model index for MainFrame.removeFood(), even after sorting/filtering.
    public int getSelectedModelRow() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    public void focusTable() {
        table.requestFocusInWindow();
        if (table.getRowCount() > 0) table.setRowSelectionInterval(0, 0);
    }

    private static Color rowBackground(String status) {
        if ("Expired".equals(status)) return new Color(255, 238, 239);
        if ("Expiring Soon".equals(status)) return new Color(255, 249, 231);
        return new Color(225, 249, 234);
    }

    private static Color statusColor(String status) {
        if ("Expired".equals(status)) return new Color(178, 34, 48);
        if ("Expiring Soon".equals(status)) return new Color(157, 93, 0);
        return new Color(10, 116, 65);
    }

    private static class FoodCellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int viewRow, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, viewRow, column);
            int modelRow = table.convertRowIndexToModel(viewRow);
            String status = String.valueOf(table.getModel().getValueAt(modelRow, 3));
            setBackground(selected ? table.getSelectionBackground() : rowBackground(status));
            setForeground((column == 4 && !selected) ? statusColor(status) : Theme.TEXT);
            setFont(Theme.displayFont(String.valueOf(value), column == 4 ? Font.BOLD : Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(0, 13, 0, 8));
            if(column==4){setText(InventoryLanguage.t(String.valueOf(value)));setFont(Theme.displayFont(getText(),Font.BOLD,13));}
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    private static class StatusBadgeRenderer extends JPanel implements TableCellRenderer {
        private final JLabel badge = new JLabel("", SwingConstants.CENTER);
        StatusBadgeRenderer() {
            super(new GridBagLayout());
            setOpaque(true);
            badge.setOpaque(false);
            badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
            badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            add(badge);
        }
        @Override public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int viewRow, int column) {
            String status = String.valueOf(value);
            setBackground(selected ? table.getSelectionBackground() : rowBackground(status));
            badge.setText(InventoryLanguage.t(status));
            badge.setFont(Theme.displayFont(badge.getText(),Font.BOLD,12));
            badge.setForeground(statusColor(status));
            if ("Expired".equals(status)) badge.setBackground(new Color(255, 197, 203));
            else if ("Expiring Soon".equals(status)) badge.setBackground(new Color(255, 231, 167));
            else badge.setBackground(new Color(193, 241, 207));
            badge.setUI(new RoundedBadgeUI());
            return this;
        }
    }

    private static class RoundedBadgeUI extends javax.swing.plaf.basic.BasicLabelUI {
        @Override public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.getBackground());
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
            g2.dispose();
            super.paint(g, c);
        }
    }

    private static class HeaderRenderer implements TableCellRenderer {
        private final TableCellRenderer delegate;
        HeaderRenderer(TableCellRenderer delegate) { this.delegate = delegate; }
        @Override public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            Component c = delegate.getTableCellRendererComponent(table, value, selected, focused, row, column);
            if (c instanceof JComponent) {
                JComponent jc = (JComponent) c;
                jc.setOpaque(true);
                jc.setBackground(new Color(18, 133, 81));
                jc.setForeground(Color.WHITE);
                jc.setFont(Theme.displayFont(String.valueOf(value),Font.BOLD,13));
                if (jc instanceof JLabel) ((JLabel) jc).setHorizontalAlignment(SwingConstants.CENTER);
            }
            return c;
        }
    }

    private static class RoundedSurface extends JPanel {
        private final Color fill;
        private final int radius;
        RoundedSurface(Color fill, int radius) { this.fill = fill; this.radius = radius; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(213, 230, 219));
            g2.fillRoundRect(1, 2, getWidth()-2, getHeight()-2, radius, radius);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-3, radius, radius);
            g2.dispose();
        }
    }

    private static class RoundOutline extends javax.swing.border.AbstractBorder {
        private final int radius;
        private final Color color;
        RoundOutline(int radius, Color color) { this.radius = radius; this.color = color; }
        @Override public Insets getBorderInsets(Component c) { return new Insets(2, 2, 2, 2); }
        @Override public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(2, 2, 2, 2); return insets;
        }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
            g2.dispose();
        }
    }
    private static void styleScrollBar(JScrollPane scrollPane) {

    JScrollBar bar = scrollPane.getVerticalScrollBar();

    bar.setPreferredSize(new Dimension(8, 0));
    bar.setUnitIncrement(16);
    bar.setOpaque(false);

    bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {

        @Override
        protected void paintTrack(Graphics g,
                JComponent c, Rectangle bounds) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(242, 245, 243));

            g2.fillRoundRect(
                bounds.x, bounds.y,
                bounds.width, bounds.height, 8, 8
            );

            g2.dispose();
        }

        @Override
        protected void paintThumb(Graphics g,
                JComponent c, Rectangle bounds) {

            if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (isDragging || isThumbRollover()) {
                g2.setColor(new Color(140, 155, 148));
            } else {
                g2.setColor(new Color(184, 197, 190));
            }

            g2.fillRoundRect(
                bounds.x, bounds.y,
                bounds.width, bounds.height, 8, 8
            );

            g2.dispose();
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return invisibleButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return invisibleButton();
        }

        private JButton invisibleButton() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);

            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);

            return button;
        }
    });
    }
}
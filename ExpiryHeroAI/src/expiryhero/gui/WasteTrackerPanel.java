package expiryhero.gui;

import expiryhero.model.FoodItem;
import expiryhero.model.InventoryManager;
import waste.*;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class WasteTrackerPanel extends JPanel {
    private final InventoryManager inventory;
    private final Runnable inventoryChanged;
    private final WasteTracker tracker = new WasteTracker();
    private final JComboBox<FoodItem> foods = new JComboBox<>();
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JComboBox<String> reason = new JComboBox<>(new String[]{"EXPIRED", "SPOILED", "LEFTOVER"});
    private final JTextField price = new JTextField("0.00", 10);
    private final JLabel[] totals = new JLabel[4];
    private final JTextArea analysis = new JTextArea(6, 30);
    private final DefaultTableModel history = new DefaultTableModel(new String[]{"Date", "Food", "Quantity", "Type", "Reason", "Loss (RM)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public WasteTrackerPanel(InventoryManager inventory, Runnable inventoryChanged) {
        this.inventory = inventory;
        this.inventoryChanged = inventoryChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(242,249,245));
        setBorder(BorderFactory.createEmptyBorder(12,0,12,14));
        JPanel top = new JPanel(new BorderLayout(0,12));
        top.setOpaque(false);
        JLabel heading = new JLabel("Food Waste Tracker");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(new Color(5,82,54));
        top.add(heading, BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridLayout(1,4,10,0));
        cards.setOpaque(false);
        String[] names = {"Food Consumed", "Food Wasted", "Waste Rate", "Money Lost"};
        Color[] colors = {new Color(226,246,232),new Color(255,233,235),new Color(255,245,222),new Color(237,228,250)};
        for (int i=0;i<4;i++) {
            JPanel card = new JPanel(new GridLayout(2,1,0,5));
            card.setBackground(colors[i]);
            card.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
            card.add(new JLabel(names[i]));
            totals[i] = new JLabel("0");
            totals[i].setFont(new Font("Segoe UI",Font.BOLD,26));
            card.add(totals[i]); cards.add(card);
        }
        top.add(cards,BorderLayout.CENTER); add(top,BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(12,12)); body.setOpaque(false);
        JPanel form = new JPanel(new GridLayout(0,2,8,8));
        form.setBackground(Color.WHITE); form.setBorder(BorderFactory.createTitledBorder("Record Food Usage"));
        foods.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                super.getListCellRendererComponent(list,value,index,selected,focus);
                if(value instanceof FoodItem) { FoodItem f=(FoodItem)value; setText(f.getName()+" | "+f.getExpiryDate()+" | Available: "+f.getQuantity()); }
                return this;
            }
        });
        form.add(new JLabel("Food batch")); form.add(foods);
        form.add(new JLabel("Quantity")); form.add(quantity);
        form.add(new JLabel("Waste reason")); form.add(reason);
        form.add(new JLabel("Unit price (RM, waste only)")); form.add(price);
        JButton used = new JButton("Record Used"), wasted = new JButton("Record Waste");
        used.setBackground(new Color(22,137,79)); used.setForeground(Color.WHITE);
        wasted.setBackground(new Color(220,53,69)); wasted.setForeground(Color.WHITE);
        used.addActionListener(e -> record(false)); wasted.addActionListener(e -> record(true));
        form.add(used); form.add(wasted); body.add(form,BorderLayout.NORTH);
        JTable table = new JTable(history); table.setRowHeight(28); table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createTitledBorder("Usage & Waste History"));
        body.add(scroll,BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(8,8)); bottom.setOpaque(false);
        analysis.setEditable(false); analysis.setBackground(new Color(228,243,255));
        analysis.setFont(new Font("Segoe UI",Font.PLAIN,14));
        bottom.add(new JScrollPane(analysis),BorderLayout.CENTER);
        JButton report = new JButton("View Waste Report");
        report.addActionListener(e -> JOptionPane.showMessageDialog(this,tracker.generateReport(),"Waste Report",JOptionPane.INFORMATION_MESSAGE));
        bottom.add(report,BorderLayout.SOUTH); body.add(bottom,BorderLayout.SOUTH);
        add(body,BorderLayout.CENTER); refresh();
    }

    public void refresh() {
        foods.removeAllItems();
        for(int i=0;i<inventory.getCount();i++) foods.addItem(inventory.getFoodAt(i));
        quantity.setValue(1);
        totals[0].setText(String.valueOf(tracker.getTotalQuantityByType("USED")));
        totals[1].setText(String.valueOf(tracker.getTotalQuantityByType("WASTED")));
        totals[2].setText(String.format("%.1f%%",tracker.getWasteRate()));
        totals[3].setText(String.format("RM %.2f",tracker.getTotalWasteCost()));
        history.setRowCount(0);
        for(int i=0;i<tracker.getCount();i++) {
            UsageRecord r=tracker.getRecord(i);
            WastedRecord w=r instanceof WastedRecord?(WastedRecord)r:null;
            history.addRow(new Object[]{r.getDate(),r.getFoodName(),r.getQuantity(),r.getType(),w==null?"-":w.getReason(),w==null?"-":String.format("%.2f",w.getPrice()*w.getQuantity())});
        }
        analysis.setText("Waste Analysis\nMost wasted food: "+tracker.getMostWastedFood()+"\nExpired: "+tracker.getWasteQuantityByReason("EXPIRED")+"\nSpoiled: "+tracker.getWasteQuantityByReason("SPOILED")+"\nLeftover: "+tracker.getWasteQuantityByReason("LEFTOVER"));
    }

    private void record(boolean wasted) {
        try {
            FoodItem selected=(FoodItem)foods.getSelectedItem();
            if(selected==null) throw new IllegalArgumentException("Select a food batch first.");
            quantity.commitEdit();
            int amount=(Integer)quantity.getValue();
            FoodItem current=inventory.searchFood(selected.getName(),selected.getExpiryDate());
            if(current==null || amount<=0 || amount>current.getQuantity()) throw new IllegalArgumentException("Quantity must be between 1 and available stock.");
            long total=(long)tracker.getTotalQuantityByType("USED")+tracker.getTotalQuantityByType("WASTED")+amount;
            if(total>Integer.MAX_VALUE) throw new IllegalArgumentException("Usage total is too large.");
            double unitPrice=wasted?Double.parseDouble(price.getText().trim()):0;
            if(!Double.isFinite(unitPrice)||unitPrice<0||!Double.isFinite(tracker.getTotalWasteCost()+unitPrice*amount)) throw new IllegalArgumentException("Enter a valid non-negative unit price.");
            String date=LocalDate.now().toString();
            UsageRecord r=wasted?new WastedRecord(current.getName(),amount,date,unitPrice,(String)reason.getSelectedItem()):new UsedRecord(current.getName(),amount,date);
            if(current.getName()==null || current.getName().trim().isEmpty()) throw new IllegalArgumentException("Invalid food name.");
            int remaining=current.getQuantity()-amount;
            boolean ok=remaining==0?inventory.deleteFood(current.getName(),current.getExpiryDate()):inventory.updateQuantity(current.getName(),current.getExpiryDate(),remaining);
            if(!ok) throw new IllegalArgumentException("Inventory update failed.");
            tracker.addRecord(r);
            inventoryChanged.run(); refresh();
            JOptionPane.showMessageDialog(this,wasted?"Waste recorded.":"Consumption recorded.");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this,ex.getMessage(),"Cannot record",JOptionPane.WARNING_MESSAGE); }
    }
}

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
    private final java.util.IdentityHashMap<UsageRecord, LocalDate> batchDates = new java.util.IdentityHashMap<>();
    private final java.nio.file.Path historyFile = java.nio.file.Paths.get("data", "waste_history.txt").toAbsolutePath();
    private boolean historyReady;

    private final JComboBox<FoodItem> foods = new JComboBox<>();
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JComboBox<String> reason = new JComboBox<>(new String[]{"EXPIRED", "SPOILED", "LEFTOVER"});
    private final JTextField price = new JTextField("0.00", 10);
    private JComboBox<String> historyFilter;
    private final JLabel[] totals = new JLabel[4];
    private final JLabel most = new JLabel("None");
    private final WasteChart chart = new WasteChart();
    private final DefaultTableModel history = new DefaultTableModel(new String[]{"Date", "Food", "Quantity", "Type", "Reason", "Loss (RM)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public WasteTrackerPanel(InventoryManager inventory, Runnable inventoryChanged) {
        this.inventory = inventory;
        this.inventoryChanged = inventoryChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12,0,12,14));
        JPanel top = transparent(new BorderLayout(0,12));
        RoundedPanel header = new RoundedPanel(Theme.LIGHT_GREEN,26) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D p=(Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(new Color(22,137,79,35));
                p.fillOval(getWidth()-160,-60,150,150);
                p.fillOval(getWidth()-95,15,85,65); p.dispose();
            }
        };
        header.setLayout(new GridLayout(2,1));
        header.setBorder(BorderFactory.createEmptyBorder(10,20,12,20));
        header.add(label("Food Waste Tracker",28,Theme.DARK_GREEN,true));
        header.add(label("Track food usage, reduce waste and save money.",13,Theme.DARK_GREEN,false));
        top.add(header,BorderLayout.NORTH);
        JPanel cards = transparent(new GridLayout(1,4,10,0));
        String[] names={"Food Consumed","Food Wasted","Waste Rate","Money Lost"};
        String[] symbols={"*","×","%","$"};
        String[] notes={"Units consumed","Units wasted","Of recorded usage","Estimated loss"};
        Color purple=new Color(128,84,179), amber=new Color(160,105,0);
        Color[] accents={Theme.GREEN,Theme.RED,amber,purple};
        Color[] colors={Theme.LIGHT_GREEN,Theme.LIGHT_RED,Theme.LIGHT_ORANGE,new Color(237,228,250)};
        for(int i=0;i<4;i++) {
            RoundedPanel card=panel(colors[i],12);
            card.setLayout(new BorderLayout(5,5));
            JPanel title=transparent(new BorderLayout());
            title.add(label(names[i],14,accents[i],true),BorderLayout.CENTER);
            title.add(label(symbols[i],18,accents[i],true),BorderLayout.EAST);
            card.add(title,BorderLayout.NORTH);
            totals[i]=label("0",27,accents[i],true);
            card.add(totals[i],BorderLayout.CENTER);
            card.add(label(notes[i],12,accents[i],false),BorderLayout.SOUTH);
            cards.add(card);
        }
        top.add(cards,BorderLayout.CENTER); add(top,BorderLayout.NORTH);
        JPanel body=transparent(new BorderLayout(12,0));
        JPanel left=transparent(new BorderLayout(0,12));
        RoundedPanel form=panel(Color.WHITE,14);
        form.setLayout(new BorderLayout(0,8));
        form.add(label("Record Food Usage",18,Theme.DARK_GREEN,true),BorderLayout.NORTH);
        foods.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                super.getListCellRendererComponent(list,value,index,selected,focus);
                if(value instanceof FoodItem) { FoodItem f=(FoodItem)value; setText(f.getName()+" | "+f.getExpiryDate()+" | "+InventoryLanguage.t("Available: ")+f.getQuantity()); InventoryLanguage.font(this,getText()); }
                ModernDropdown.cell(this,index,selected); return this;
            }
        });
        JPanel fields=transparent(new GridLayout(2,2,10,6));
        fields.add(field("Food batch",foods)); fields.add(field("Quantity",quantity));
        fields.add(field("Waste reason",reason)); fields.add(field("Unit price (RM, waste only)",price));
        form.add(fields,BorderLayout.CENTER);
        JPanel actions=transparent(new GridLayout(1,2,10,0));
        JButton used=button("+ Record Used",Theme.GREEN), wasted=button("×  Record Waste",Theme.RED);
        used.addActionListener(e->record(false)); wasted.addActionListener(e->record(true));
        actions.add(used); actions.add(wasted); form.add(actions,BorderLayout.SOUTH);
        left.add(form,BorderLayout.NORTH);
        RoundedPanel historyPanel=panel(Color.WHITE,12);
        historyPanel.setLayout(new BorderLayout(0,8));
        JPanel historyTop=transparent(new BorderLayout(0,6));
        historyTop.add(label("Usage & Waste History",18,Theme.DARK_GREEN,true),BorderLayout.NORTH);
        JPanel tools=transparent(new BorderLayout(8,0));
        JComboBox<String> filter=new JComboBox<>(new String[]{"All Records","Used","Wasted"});
        historyFilter=filter; filter.setRenderer(translatedCombo(false)); reason.setRenderer(translatedCombo(true));
        ModernDropdown.apply(foods); ModernDropdown.apply(reason); ModernDropdown.apply(filter);
        JButton remove=button("# Remove Record",Theme.RED);
        filter.setPreferredSize(new Dimension(195,38));
        filter.setFont(Theme.BODY_FONT);
        remove.setPreferredSize(new Dimension(Math.max(180, remove.getFontMetrics(remove.getFont()).stringWidth(remove.getText())+40),38));
        tools.add(filter,BorderLayout.WEST); tools.add(remove,BorderLayout.EAST);
        historyTop.add(tools,BorderLayout.SOUTH); historyPanel.add(historyTop,BorderLayout.NORTH);
        JTable table=new JTable(history) {
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer,int row,int column) {
                Component c=super.prepareRenderer(renderer,row,column);
                boolean used="USED".equals(getModel().getValueAt(convertRowIndexToModel(row),3));
                c.setBackground(isRowSelected(row)?new Color(187,221,251):used?new Color(225,249,234):new Color(255,238,239));
                c.setForeground(isRowSelected(row)?new Color(23,76,133):convertColumnIndexToModel(column)==3?(used?Theme.GREEN:Theme.RED):Theme.TEXT);
                if(c instanceof JComponent) ((JComponent)c).setOpaque(true);
                return c;
            }
        };
        table.setRowHeight(38);
        table.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean focus,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,focus,r,c);
                setBorder(BorderFactory.createEmptyBorder(0,13,0,8));
                setHorizontalAlignment(LEFT); setFont(Theme.BODY_FONT); if(t.convertColumnIndexToModel(c)==4) setText(reasonText(String.valueOf(v))); InventoryLanguage.font(this,getText()); return this;
            }
        }); table.setFillsViewportHeight(true);
        table.setFont(Theme.BODY_FONT); table.setShowVerticalLines(false); table.setGridColor(Theme.BORDER);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(187,221,251));
        javax.swing.table.TableRowSorter<DefaultTableModel> sorter=new javax.swing.table.TableRowSorter<>(history);
        table.setRowSorter(sorter);
        filter.addActionListener(e->{int i=filter.getSelectedIndex(); sorter.setRowFilter(i==0?null:RowFilter.regexFilter(i==1?"^USED$":"^WASTED$",3)); table.clearSelection();});
        remove.addActionListener(e->removeRecord(table));
        table.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean focus,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,focus,r,c); setBackground(Theme.GREEN); setForeground(Color.WHITE); setFont(Theme.BUTTON_FONT); setText(InventoryLanguage.t(String.valueOf(v))); InventoryLanguage.font(this,getText()); setHorizontalAlignment(CENTER); return this;
            }
        });
        table.getTableHeader().setPreferredSize(new Dimension(0,34));
        table.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean focus,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,focus,r,c);
                setText(InventoryLanguage.t("USED".equals(v)?"Used":"Wasted")); putClientProperty("used", "USED".equals(v));
                setHorizontalAlignment(CENTER); setFont(Theme.BUTTON_FONT); InventoryLanguage.font(this,getText());
                setBorder(BorderFactory.createEmptyBorder()); return this;
            }
            @Override protected void paintComponent(Graphics g){
                Graphics2D p=(Graphics2D)g.create();
                p.setColor(getBackground()); p.fillRect(0,0,getWidth(),getHeight());
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                boolean used=Boolean.TRUE.equals(getClientProperty("used"));
                p.setFont(getFont()); FontMetrics fm=p.getFontMetrics();
                int w=Math.max(0,Math.min(getWidth()-6,fm.stringWidth(getText())+22));
                int h=Math.min(26,getHeight());
                p.setColor(used?new Color(193,241,207):new Color(255,197,203));
                p.fillRoundRect((getWidth()-w)/2,(getHeight()-h)/2,w,h,20,20);
                p.setColor(used?new Color(10,116,65):new Color(178,34,48));
                p.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()-fm.getHeight())/2+fm.getAscent());
                p.dispose();
            }
        });
        JScrollPane scroll=new JScrollPane(table); scroll.setBorder(BorderFactory.createEmptyBorder()); scroll.getViewport().setBackground(Color.WHITE); styleScrollBar(scroll);
        historyPanel.add(scroll,BorderLayout.CENTER); left.add(historyPanel,BorderLayout.CENTER); body.add(left,BorderLayout.CENTER);
        JPanel right=transparent(new BorderLayout(0,10)); right.setPreferredSize(new Dimension(280,0));
        RoundedPanel analysisPanel=panel(Theme.LIGHT_BLUE,14); analysisPanel.setLayout(new BorderLayout(0,4));
        analysisPanel.add(label("Waste Analysis",18,Theme.BLUE,true),BorderLayout.NORTH); analysisPanel.add(chart,BorderLayout.CENTER);
        right.add(analysisPanel,BorderLayout.CENTER);
        JPanel lower=transparent(new GridLayout(2,1,0,10));
        RoundedPanel mostPanel=panel(Theme.LIGHT_ORANGE,12); mostPanel.setLayout(new GridLayout(2,1));
        mostPanel.add(label("Most Wasted Food",15,amber,true)); most.setFont(Theme.HEADING_FONT); most.setForeground(amber); mostPanel.add(most); lower.add(mostPanel);
        RoundedPanel reportPanel=panel(new Color(237,228,250),12); reportPanel.setLayout(new BorderLayout(0,6)); reportPanel.add(label("Waste Report",16,purple,true),BorderLayout.NORTH);
        JButton report=button("View Waste Report",purple); report.addActionListener(e->JOptionPane.showMessageDialog(this,translatedReport(),InventoryLanguage.t("Waste Report"),JOptionPane.INFORMATION_MESSAGE)); reportPanel.add(report,BorderLayout.CENTER); lower.add(reportPanel);
        right.add(lower,BorderLayout.SOUTH); body.add(right,BorderLayout.EAST); add(body,BorderLayout.CENTER); loadHistory(); refresh();
    }
    public void refreshLanguage(){
        InventoryLanguage.apply(this);
        reason.setFont(Theme.displayFont(reasonText("EXPIRED")+reasonText("SPOILED")+reasonText("LEFTOVER"),Font.PLAIN,14));
        historyFilter.setFont(Theme.displayFont(InventoryLanguage.t("All Records")+InventoryLanguage.t("Used")+InventoryLanguage.t("Wasted"),Font.PLAIN,14));
        foods.setFont(new Font(Font.DIALOG,Font.PLAIN,14));
        reason.repaint(); historyFilter.repaint(); foods.repaint(); revalidate(); repaint();
    }
    private String reasonText(String v){switch(v.toUpperCase(java.util.Locale.ROOT)){case "EXPIRED":return InventoryLanguage.t("Expired");case "SPOILED":return InventoryLanguage.t("Spoiled");case "LEFTOVER":return InventoryLanguage.t("Leftover");default:return v;}}
    private ListCellRenderer<? super String> translatedCombo(boolean reasons){return new DefaultListCellRenderer(){@Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){super.getListCellRendererComponent(list,value,index,selected,focus);String v=value==null?"":value.toString();setText(reasons?reasonText(v):InventoryLanguage.t(v));ModernDropdown.cell(this,index,selected);return this;}};}
    private String translatedReport(){StringBuilder b=new StringBuilder();b.append(InventoryLanguage.t("Waste Report")).append("\n");String[] keys={"Records","Used items","Wasted items","Waste Rate","Total waste cost","Most Wasted Food"};Object[] values={tracker.getCount(),tracker.getTotalQuantityByType("USED"),tracker.getTotalQuantityByType("WASTED"),String.format("%.1f%%",tracker.getWasteRate()),String.format("RM %.2f",tracker.getTotalWasteCost()),most.getText()};for(int i=0;i<keys.length;i++)b.append(InventoryLanguage.t(keys[i])).append(": ").append(values[i]).append("\n");b.append(InventoryLanguage.t("Waste by reason")).append(":\n");for(String r:new String[]{"EXPIRED","SPOILED","LEFTOVER"})b.append(reasonText(r)).append(": ").append(tracker.getWasteQuantityByReason(r)).append("\n");return b.toString();}
    private JPanel transparent(LayoutManager layout){ JPanel p=new JPanel(layout); p.setOpaque(false); return p; }
    private RoundedPanel panel(Color color,int padding){ RoundedPanel p=new RoundedPanel(color,24); p.setBorder(BorderFactory.createEmptyBorder(padding,padding,padding+4,padding)); return p; }
    private JLabel label(String text,int size,Color color,boolean bold){ JLabel l=new JLabel(text); l.setFont(new Font("Segoe UI",bold?Font.BOLD:Font.PLAIN,size)); l.setForeground(color); return l; }
    private JPanel field(String name,JComponent input){ JPanel p=transparent(new BorderLayout(0,3)); p.add(label(name,13,Theme.TEXT,true),BorderLayout.NORTH); input.setFont(Theme.BODY_FONT); input.setBackground(Color.WHITE); input.setBorder(BorderFactory.createLineBorder(Theme.BORDER)); input.setPreferredSize(new Dimension(100,32)); p.add(input,BorderLayout.CENTER); return p; }
    private JButton button(String text,Color color){ JButton b=new JButton(text){ @Override protected void paintComponent(Graphics g){ Graphics2D p=(Graphics2D)g.create(); p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); p.setColor(getModel().isPressed()?color.darker():getModel().isRollover()?color.brighter():color); p.fillRoundRect(0,0,getWidth(),getHeight(),18,18); p.dispose(); super.paintComponent(g); }}; b.setFont(Theme.BUTTON_FONT); b.setForeground(Color.WHITE); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setPreferredSize(new Dimension(120,38)); return b; }
    private class WasteChart extends JPanel {
        WasteChart(){setOpaque(false); setPreferredSize(new Dimension(220,190));}
        @Override protected void paintComponent(Graphics g){ super.paintComponent(g); Graphics2D p=(Graphics2D)g.create(); p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            String[] names={"Expired","Spoiled","Leftover"}; Color[] colors={Theme.RED,Theme.ORANGE,Theme.GREEN}; int[] values=new int[3]; int total=0; for(int i=0;i<3;i++){values[i]=tracker.getWasteQuantityByReason(names[i]); total+=values[i];}
            int d=Math.max(0,Math.min(150,Math.min(getWidth()-20,getHeight()-76))); int x=(getWidth()-d)/2; int y=4;
            p.setColor(new Color(205,222,235)); p.fillOval(x,y,d,d); int start=90; int cumulative=0; for(int i=0;i<3;i++){if(total>0){int next=(int)Math.round(360.0*(cumulative+values[i])/total); int extent=next-(int)Math.round(360.0*cumulative/total); p.setColor(colors[i]); p.fillArc(x,y,d,d,start,-extent); start-=extent; cumulative+=values[i];}}
            int hole=d*65/100; p.setColor(Theme.LIGHT_BLUE); p.fillOval(x+(d-hole)/2,y+(d-hole)/2,hole,hole); if(d>=60){p.setColor(Theme.BLUE); p.setFont(new Font("Segoe UI",Font.BOLD,22)); String n=String.valueOf(total); p.drawString(n,(getWidth()-p.getFontMetrics().stringWidth(n))/2,y+d/2+5);}
            p.setFont(Theme.BODY_FONT); for(int i=0;i<3;i++){int ly=y+d+18+i*19; p.setColor(colors[i]); p.fillOval(5,ly-10,10,10); p.setColor(Theme.TEXT); String name=InventoryLanguage.t(names[i]); p.setFont(Theme.displayFont(name,Font.PLAIN,12)); p.drawString(name,22,ly); String v=String.valueOf(values[i]); p.drawString(v,getWidth()-p.getFontMetrics().stringWidth(v)-5,ly);} p.dispose();
        }
    }

    public WasteTracker snapshotWaste() throws InvalidRecordException {
        WasteTracker copy = new WasteTracker();
        for (int i=0; i<tracker.getCount(); i++) copy.addRecord(tracker.getRecord(i));
        return copy;
    }

    private void loadHistory() {
        try {
            FileManager.loadHistory(tracker, batchDates, historyFile);
            historyReady = true;

        } catch (DataFileException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage()+"\nOriginal history preserved. Waste changes are disabled until the file is repaired.", "History load failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    public void reloadRecords(){clearRecords();historyReady=false;loadHistory();refresh();}
    public boolean isHistoryReady() { return historyReady; }
    public void clearRecords(){while(tracker.getCount()>0)tracker.removeRecord(tracker.getCount()-1);batchDates.clear();}
    public void writeHistory(java.nio.file.Path target) throws DataFileException {
        if (!historyReady) throw new DataFileException("History unavailable");
        FileManager.saveHistory(tracker, batchDates, target);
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
        most.setText(tracker.getCount()==0 || tracker.getTotalQuantityByType("WASTED")==0 ? InventoryLanguage.t("None") : tracker.getMostWastedFood()); InventoryLanguage.font(most,most.getText());
        chart.repaint();
    }

    private void removeRecord(JTable table) {
        if (!historyReady) { JOptionPane.showMessageDialog(this,InventoryLanguage.t("Waste history is unavailable.")); return; }
        int row=table.getSelectedRow();
        if(row<0){ JOptionPane.showMessageDialog(this,InventoryLanguage.t("Select a record first.")); return; }
        int index=table.convertRowIndexToModel(row);
        UsageRecord r=tracker.getRecord(index);
        LocalDate expiry=batchDates.get(r);
        if(expiry==null){ JOptionPane.showMessageDialog(this,InventoryLanguage.t("Original batch date is unavailable.")); return; }
        if(JOptionPane.showConfirmDialog(this,String.format(InventoryLanguage.pick("Remove this record and restore %d unit(s) of %s to inventory?","Padam rekod dan pulihkan %d unit %s ke inventori?","删除记录并将 %d 件 %s 恢复到库存？","பதிவை நீக்கி %d அலகு %s இருப்பில் சேர்க்கவா?"),r.getQuantity(),r.getFoodName()),InventoryLanguage.t("Undo record"),JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        FoodItem existing=inventory.searchFood(r.getFoodName(),expiry);
        if(existing!=null && (long)existing.getQuantity()+r.getQuantity()>Integer.MAX_VALUE){ JOptionPane.showMessageDialog(this,InventoryLanguage.t("Inventory quantity would be too large.")); return; }
        if(!inventory.addFood(new FoodItem(r.getFoodName(),r.getQuantity(),expiry))){ JOptionPane.showMessageDialog(this,InventoryLanguage.t("Inventory is full. Record was not removed.")); return; }
        tracker.removeRecord(index);
        batchDates.remove(r);
        inventoryChanged.run(); refresh();
    }

    public void recordCooked(FoodItem[] batches, int[] amounts) throws InvalidRecordException {
        recordUsedBatches(batches,amounts,null);
    }
    public void recordDonation(FoodItem[] batches,int[] amounts,String recipient) throws InvalidRecordException {
        if(recipient==null||recipient.trim().isEmpty()) throw new IllegalArgumentException("Recipient required");
        recordUsedBatches(batches,amounts,recipient);
    }
    private void recordUsedBatches(FoodItem[] batches,int[] amounts,String recipient) throws InvalidRecordException {
        String donationId=java.util.UUID.randomUUID().toString();
        if (!historyReady) throw new InvalidRecordException(InventoryLanguage.t("Waste history is unavailable."));
        if(batches.length!=amounts.length) throw new IllegalArgumentException("Invalid quantities.");
        java.util.Set<FoodItem> seen=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<FoodItem,Boolean>());
        java.util.List<UsageRecord> records=new java.util.ArrayList<>();
        long total=(long)tracker.getTotalQuantityByType("USED")+tracker.getTotalQuantityByType("WASTED");
        for(int i=0;i<batches.length;i++){
            FoodItem f=batches[i]; int n=amounts[i];
            if(f==null || inventory.searchFood(f.getName(),f.getExpiryDate())!=f || !seen.add(f) || n<0 || n>f.getQuantity() || "Expired".equals(f.getStatus())) throw new IllegalArgumentException("Stock changed. Please regenerate.");
            if(n>0){total+=n; records.add(recipient==null?new UsedRecord(f.getName(),n,LocalDate.now().toString()):new waste.DonationRecord(f.getName(),n,LocalDate.now().toString(),recipient,donationId,f.getDaysUntilExpiry()<=3));}
        }
        if(records.isEmpty()) throw new IllegalArgumentException("Confirm at least one consumed unit.");
        if(total>Integer.MAX_VALUE) throw new IllegalArgumentException(InventoryLanguage.t("Usage total is too large."));
        int start=tracker.getCount();
        try{for(UsageRecord r:records)tracker.addRecord(r);}catch(InvalidRecordException ex){while(tracker.getCount()>start)tracker.removeRecord(tracker.getCount()-1);throw ex;}
        int j=0;
        for(int i=0;i<batches.length;i++){
            if(amounts[i]==0)continue;
            FoodItem f=batches[i]; int remaining=f.getQuantity()-amounts[i];
            batchDates.put(records.get(j++),f.getExpiryDate());
            if(remaining==0)inventory.deleteFood(f.getName(),f.getExpiryDate());
            else inventory.updateQuantity(f.getName(),f.getExpiryDate(),remaining);
        }
        inventoryChanged.run(); refresh();
    }

    private void record(boolean wasted) {
        try {
            if (!historyReady) throw new IllegalArgumentException(InventoryLanguage.t("Waste history is unavailable."));
            FoodItem selected=(FoodItem)foods.getSelectedItem();
            if(selected==null) throw new IllegalArgumentException(InventoryLanguage.t("Select a food batch first."));
            quantity.commitEdit();
            int amount=(Integer)quantity.getValue();
            FoodItem current=inventory.searchFood(selected.getName(),selected.getExpiryDate());
            if(current==null || amount<=0 || amount>current.getQuantity()) throw new IllegalArgumentException(InventoryLanguage.t("Quantity must be between 1 and available stock."));
            long total=(long)tracker.getTotalQuantityByType("USED")+tracker.getTotalQuantityByType("WASTED")+amount;
            if(total>Integer.MAX_VALUE) throw new IllegalArgumentException(InventoryLanguage.t("Usage total is too large."));
            double unitPrice=wasted?Double.parseDouble(price.getText().trim()):0;
            if(!Double.isFinite(unitPrice)||unitPrice<0||!Double.isFinite(tracker.getTotalWasteCost()+unitPrice*amount)) throw new IllegalArgumentException(InventoryLanguage.t("Enter a valid non-negative unit price."));
            String date=LocalDate.now().toString();
            UsageRecord r=wasted?new WastedRecord(current.getName(),amount,date,unitPrice,(String)reason.getSelectedItem()):new UsedRecord(current.getName(),amount,date);
            if(current.getName()==null || current.getName().trim().isEmpty()) throw new IllegalArgumentException(InventoryLanguage.t("Invalid food name."));
            int remaining=current.getQuantity()-amount;
            boolean ok=remaining==0?inventory.deleteFood(current.getName(),current.getExpiryDate()):inventory.updateQuantity(current.getName(),current.getExpiryDate(),remaining);
            if(!ok) throw new IllegalArgumentException(InventoryLanguage.t("Inventory update failed."));
            tracker.addRecord(r);
            batchDates.put(r,current.getExpiryDate());
 inventoryChanged.run(); refresh();
            JOptionPane.showMessageDialog(this,InventoryLanguage.t(wasted?"Waste recorded.":"Consumption recorded."));
        } catch (Exception ex) { JOptionPane.showMessageDialog(this,InventoryLanguage.t(ex.getMessage()),InventoryLanguage.t("Cannot record"),JOptionPane.WARNING_MESSAGE); }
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
package expiryhero.gui;
import waste.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.util.Locale;
import expiryheroai.RecipeArrays.Unique;

public final class CommunityImpactPanel extends JPanel {
    private final WasteTrackerPanel waste;
    private boolean allIngredients = true;
    private static final Color PURPLE = new Color(128,84,179);
    public CommunityImpactPanel(WasteTrackerPanel waste) {
        this.waste = waste;
        setLayout(new BorderLayout(12,12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12,0,12,14));
    }
    private static String tr(String en,String ms,String zh,String ta){return InventoryLanguage.pick(en,ms,zh,ta);}
    static String pageTitle(){return tr("Community Impact","Impak Komuniti","社区贡献","சமூக தாக்கம்");}
    private JLabel label(String text,int size,Color color){JLabel l=new JLabel(text);l.setFont(Theme.displayFont(text,Font.BOLD,size));l.setForeground(color);return l;}
    public void refresh(){
        removeAll();
        JPanel top=new JPanel(new BorderLayout(0,12));top.setOpaque(false);
        RoundedPanel header=new RoundedPanel(new Color(255,243,212),24){ @Override protected void paintComponent(Graphics g){super.paintComponent(g); Graphics2D q=(Graphics2D)g.create(); q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); q.clip(new java.awt.geom.RoundRectangle2D.Double(0,0,getWidth()-2,Math.max(0,getHeight()-4),24,24)); q.setColor(new Color(190,145,45,45)); q.fillOval(getWidth()-160,-65,180,180); q.fillOval(getWidth()-85,30,100,100); q.dispose();} };header.setLayout(new GridLayout(2,1));header.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        header.add(label(pageTitle(),28,new Color(152,112,29)));
        header.add(label(tr("Share more. Waste less. Make a difference.","Kongsi lebih. Kurangkan pembaziran.","多分享，少浪费，创造改变。","அதிகம் பகிருங்கள். வீணாவதை குறையுங்கள்."),14,new Color(152,112,29)));top.add(header,BorderLayout.NORTH);
        JPanel filterRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));filterRow.setOpaque(false);
        filterRow.add(label(tr("Ingredient language","Bahasa bahan","食材语言","உணவுப் பொருள் மொழி"),14,Theme.TEXT));
        JComboBox<String> filter=new JComboBox<>(new String[]{tr("Match selected language","Padankan bahasa dipilih","匹配所选语言","தேர்ந்தெடுத்த மொழியுடன் பொருந்தும்"),tr("All ingredients","Semua bahan","所有食材","அனைத்து உணவுப் பொருட்கள்")});
        ModernDropdown.apply(filter);
        filter.setRenderer(new DefaultListCellRenderer(){@Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){super.getListCellRendererComponent(list,value,index,selected,focus);ModernDropdown.cell(this,index,selected);return this;}});
        filter.setSelectedIndex(allIngredients?1:0);
        filter.setPreferredSize(new Dimension(270,36));
        filter.addActionListener(e->{allIngredients=filter.getSelectedIndex()==1;refresh();});
        filterRow.add(filter);top.add(filterRow,BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);
        long units=0,soon=0; Unique<String> recipients=new Unique<>(),events=new Unique<>();
        DefaultTableModel model=new DefaultTableModel(new String[]{tr("Date","Tarikh","日期","தேதி"),tr("Organisation","Organisasi","机构","அமைப்பு"),tr("Food","Makanan","食物","உணவு"),tr("Units","Unit","数量","அலகுகள்")},0){public boolean isCellEditable(int r,int c){return false;} public Class<?> getColumnClass(int c){return c==3?Integer.class:Object.class;}};
        try {
            WasteTracker tracker=waste.snapshotWaste();
            for(int i=tracker.getCount()-1;i>=0;i--){UsageRecord r=tracker.getRecord(i);if(!(r instanceof DonationRecord))continue;DonationRecord d=(DonationRecord)r;if(!allIngredients && !expiryheroai.RecipeFeature.matchesLanguage(d.getFoodName(),tr("en","ms","zh","ta")))continue;units+=d.getQuantity();if(d.nearExpiry)soon+=d.getQuantity();recipients.add(d.recipient.trim().toLowerCase(Locale.ROOT));events.add(d.donationId);model.addRow(new Object[]{d.getDate(),d.recipient,d.getFoodName(),d.getQuantity()});}
        } catch(Exception ex){add(label(tr("Donation history unavailable.","Sejarah derma tidak tersedia.","捐赠记录不可用。","நன்கொடை வரலாறு கிடைக்கவில்லை."),16,Theme.RED),BorderLayout.CENTER);revalidate();repaint();return;}
        JPanel cards=new JPanel(new GridLayout(2,2,10,10));cards.setOpaque(false);
        String[] names={tr("Food units donated","Unit makanan didermakan","捐赠食物数量","நன்கொடை உணவு அலகுகள்"),tr("Organisations supported","Organisasi disokong","受助机构","ஆதரிக்கப்பட்ட அமைப்புகள்"),tr("Donation events","Acara derma","捐赠次数","நன்கொடை நிகழ்வுகள்"),tr("Near-expiry units donated","Unit hampir luput didermakan","捐赠临期食物数量","காலாவதியாகும் உணவு அலகுகள்")};
        long[] values={units,recipients.size(),events.size(),soon};Color[] bg={Theme.LIGHT_GREEN,new Color(237,228,250),Theme.LIGHT_BLUE,Theme.LIGHT_ORANGE};Color[] fg={Theme.GREEN,PURPLE,Theme.BLUE,new Color(160,105,0)};
        for(int i=0;i<4;i++){RoundedPanel card=new RoundedPanel(bg[i],20);card.setLayout(new BorderLayout(0,6));card.setBorder(BorderFactory.createEmptyBorder(14,18,14,18));card.add(label(Long.toString(values[i]),30,fg[i]),BorderLayout.NORTH);card.add(label(names[i],14,fg[i]),BorderLayout.CENTER);cards.add(card);}top.add(cards,BorderLayout.CENTER);
        RoundedPanel history=new RoundedPanel(Color.WHITE,20);history.setLayout(new BorderLayout(0,10));history.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));history.add(label(tr("Donation History","Sejarah Derma","捐赠记录","நன்கொடை வரலாறு"),20,PURPLE),BorderLayout.NORTH);
        JTable table = new JTable(model) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D p = (Graphics2D) g.create();
                    p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    String message = allIngredients ? tr("No donations recorded yet.", "Belum ada derma direkodkan.", "尚无捐赠记录。", "இன்னும் நன்கொடைகள் இல்லை.") : tr("No matching donations.","Tiada derma yang sepadan.","没有匹配的捐赠记录。","பொருந்தும் நன்கொடைகள் இல்லை.");
                    p.setFont(Theme.displayFont(message, Font.PLAIN, 15));
                    p.setColor(new Color(105, 120, 110));
                    FontMetrics fm = p.getFontMetrics();
                    p.drawString(message, Math.max(8, (getWidth()-fm.stringWidth(message))/2), Math.max(fm.getAscent()+8, getHeight()/2));
                    p.dispose();
                }
            }
        };
        table.setRowHeight(42);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(220, 235, 250));
        table.setSelectionForeground(Theme.DARK_GREEN);
        table.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                boolean quantity = t.convertColumnIndexToModel(col) == 3;
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                setHorizontalAlignment(quantity ? SwingConstants.CENTER : SwingConstants.LEFT);
                setFont(Theme.displayFont(String.valueOf(value), quantity ? Font.BOLD : Font.PLAIN, 14));
                setBackground(selected ? t.getSelectionBackground() : row % 2 == 0 ? Color.WHITE : new Color(240,248,242));
                setForeground(selected ? t.getSelectionForeground() : quantity ? Theme.GREEN : Theme.TEXT);
                setToolTipText(value == null ? null : value.toString());
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cells);
        table.setDefaultRenderer(Integer.class, cells);
        JTableHeader th = table.getTableHeader();
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 42));
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setOpaque(true);
                setBackground(new Color(230,219,255));
                setForeground(new Color(101,66,152));
                setFont(Theme.displayFont(String.valueOf(value), Font.BOLD, 14));
                setHorizontalAlignment(col == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0,14,0,14));
                setIcon(null);
                if (t.getRowSorter() != null) for (RowSorter.SortKey key : t.getRowSorter().getSortKeys()) {
                    if (key.getColumn() == t.convertColumnIndexToModel(col)) {
                        setText(String.valueOf(value) + (key.getSortOrder() == SortOrder.ASCENDING ? " \u2191" : key.getSortOrder() == SortOrder.DESCENDING ? " \u2193" : ""));
                        break;
                    }
                }
                return this;
            }
        });
        int[] widths = {150, 340, 240, 90};
        for (int i=0; i<widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        history.add(scroll, BorderLayout.CENTER);
        JTextArea note=new JTextArea(tr("Recorded donations only. Earlier USED records cannot be identified as donations.","Hanya derma direkodkan. Rekod USED lama tidak dapat dikenal pasti sebagai derma.","仅统计已记录的捐赠。早期 USED 记录无法识别为捐赠。","பதிவு செய்த நன்கொடைகள் மட்டும். பழைய USED பதிவுகளை அடையாளம் காண முடியாது."));note.setFont(Theme.displayFont(note.getText(),Font.PLAIN,12));note.setEditable(false);note.setOpaque(false);note.setLineWrap(true);note.setWrapStyleWord(true);note.setRows(2);history.add(note,BorderLayout.SOUTH);add(history,BorderLayout.CENTER);revalidate();repaint();
    }
}
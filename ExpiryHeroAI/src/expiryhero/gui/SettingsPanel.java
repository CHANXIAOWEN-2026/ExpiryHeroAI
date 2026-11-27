package expiryhero.gui;
import expiryhero.settings.*;
import java.awt.*;
import java.io.IOException;
import javax.swing.*;
public final class SettingsPanel extends JPanel {
    private final AppSettings settings=new AppSettings();
    private final LanguageManager lang=new LanguageManager(settings);
    private final JLabel title=new JLabel(), subtitle=new JLabel(), general=new JLabel(), language=new JLabel(), note=new JLabel(), about=new JLabel(), version=new JLabel();
    private final JComboBox<String> selector=new JComboBox<>(new String[]{"English","Bahasa Melayu","简体中文","தமிழ்"});
    private java.util.function.BooleanSupplier resetAction=()->false;
    private boolean changing;
    public void onReset(java.util.function.BooleanSupplier action){resetAction=action;}
    private final String[] codes={"en","ms","zh","ta"};
    public String getLanguage(){return settings.getLanguage();}
    private Runnable languageChanged=()->{};
    public void onLanguageChange(Runnable action){languageChanged=action;}
    public SettingsPanel(){
        setLayout(new BorderLayout(0,12));setBackground(Theme.BACKGROUND);setBorder(BorderFactory.createEmptyBorder(12,0,12,14));
        RoundedPanel header=new RoundedPanel(Theme.LIGHT_GREEN,26);header.setLayout(new GridLayout(2,1));header.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));title.setFont(Theme.TITLE_FONT);title.setForeground(Theme.DARK_GREEN);subtitle.setFont(Theme.BODY_FONT);header.add(title);header.add(subtitle);add(header,BorderLayout.NORTH);
        JPanel stack=new JPanel();stack.setOpaque(false);stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        RoundedPanel prefs=card();prefs.add(general);prefs.add(Box.createVerticalStrut(14));JPanel line=new JPanel(new BorderLayout(12,0));line.setOpaque(false);line.add(language,BorderLayout.CENTER);modernCombo();selector.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                JLabel label=(JLabel)super.getListCellRendererComponent(list,value,index,selected,focus);
                label.setFont(Theme.displayFont(label.getText(),Font.PLAIN,15));
                label.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));
                label.setBackground(selected?new Color(237,228,250):new Color(248,245,252));
                label.setForeground(Theme.TEXT);
                return label;
            }
        });selector.setPreferredSize(new Dimension(240,44));line.add(selector,BorderLayout.EAST);prefs.add(line);prefs.add(Box.createVerticalStrut(10));prefs.add(note);stack.add(prefs);stack.add(Box.createVerticalStrut(12));
        RoundedPanel info=card();info.add(about);info.add(Box.createVerticalStrut(10));info.add(version);info.add(new JLabel("WIX1002 FOP Hackathon 2026"));stack.add(info);stack.add(Box.createVerticalGlue());
        JScrollPane scroll=new JScrollPane(stack);scroll.setBorder(null);scroll.getViewport().setBackground(Theme.BACKGROUND);add(scroll,BorderLayout.CENTER);
        try{settings.load();}catch(IOException|IllegalArgumentException ex){selector.setEnabled(false);JOptionPane.showMessageDialog(this,"Cannot load language preferences: "+ex.getMessage());}
        selector.setSelectedIndex(java.util.Arrays.asList(codes).indexOf(settings.getLanguage()));refreshLanguage();
        selector.addActionListener(e->{
            if(changing || selector.getSelectedIndex()<0)return;
            String v=codes[selector.getSelectedIndex()], old=settings.getLanguage();
            if(v.equals(old))return;
            changing=true;
            try {
                String[] options={InventoryLanguage.pick("Keep Records","Kekalkan Rekod","保留记录","பதிவுகளை வைத்திரு"),InventoryLanguage.pick("Start Fresh","Mula Semula","清空记录","புதிதாக தொடங்கு"),InventoryLanguage.pick("Cancel","Batal","取消","ரத்து")};
                JLabel msg=new JLabel(InventoryLanguage.pick("Keep records or back up and clear all food and waste records?","Kekalkan rekod atau sandarkan dan kosongkan semua rekod makanan dan sisa?","保留记录，还是备份并清空所有食物和浪费记录？","பதிவுகளை வைத்திருக்கவா அல்லது காப்புப்பிரதி எடுத்து அனைத்தையும் அழிக்கவா?"));
                InventoryLanguage.font(msg,msg.getText());
                int choice=JOptionPane.showOptionDialog(this,msg,InventoryLanguage.pick("Change Display Language","Tukar Bahasa Paparan","更改显示语言","காட்சி மொழியை மாற்று"),JOptionPane.DEFAULT_OPTION,JOptionPane.WARNING_MESSAGE,null,options,options[0]);
                if(choice==0 || (choice==1 && resetAction.getAsBoolean())) settings.setLanguage(v);
            }catch(IOException ex){JOptionPane.showMessageDialog(this,InventoryLanguage.pick("Cannot save language.","Bahasa tidak dapat disimpan.","无法保存语言。","மொழியை சேமிக்க முடியவில்லை."));}
            finally {selector.setSelectedIndex(java.util.Arrays.asList(codes).indexOf(settings.getLanguage()));refreshLanguage();changing=false; if(!old.equals(settings.getLanguage())) languageChanged.run();}
        });
    }
    private void modernCombo(){
        selector.setFont(Theme.BODY_FONT);
        selector.setForeground(Theme.TEXT);
        selector.setBackground(new Color(248,245,252));
        selector.setOpaque(false);
        selector.setBorder(BorderFactory.createEmptyBorder(2,9,2,5));
        selector.setUI(new javax.swing.plaf.basic.BasicComboBoxUI(){
            @Override public void paint(Graphics g,JComponent comp){
                Graphics2D p=(Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(new Color(248,245,252));
                p.fillRoundRect(0,0,comp.getWidth()-1,comp.getHeight()-1,14,14);
                p.setColor(comp.hasFocus()?new Color(128,84,179):new Color(224,212,239));
                p.drawRoundRect(0,0,comp.getWidth()-1,comp.getHeight()-1,14,14);
                p.dispose();super.paint(g,comp);
            }
            @Override public void paintCurrentValueBackground(Graphics g,Rectangle bounds,boolean focus){}
            @Override protected JButton createArrowButton(){
                JButton b=new JButton("\u25BE");
                b.setForeground(new Color(128,84,179));
                b.setFont(new Font(Font.DIALOG,Font.BOLD,16));
                b.setBorderPainted(false);b.setContentAreaFilled(false);b.setFocusPainted(false);
                return b;
            }
        });
    }
    private RoundedPanel card(){RoundedPanel p=new RoundedPanel(Color.WHITE,24);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,240));return p;}
    private void refreshLanguage(){Object selected=selector.getSelectedItem();if(selected!=null){selector.setFont(Theme.displayFont(selected.toString(),Font.PLAIN,15));selector.revalidate();selector.repaint();}JLabel[] labels={title,subtitle,general,language,note,about,version};String[] keys={"title","subtitle","general","language","note","about","version"};for(int i=0;i<labels.length;i++){labels[i].setText(lang.text(keys[i]));labels[i].setFont(Theme.displayFont(labels[i].getText(),i==0||i==2||i==5?Font.BOLD:Font.PLAIN,i==0?26:i==2||i==5?18:14));}revalidate();repaint();}
}

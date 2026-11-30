package expiryhero.gui;
import expiryhero.settings.*;
import java.awt.*;
import java.io.IOException;
import javax.swing.*;
public final class SettingsPanel extends JPanel {
    private final AppSettings settings=new AppSettings();
    private APISettingsPanel apiPanel;
    private final JLabel dataTitle=new JLabel(), dataNote=new JLabel();
    private final JButton backupButton=dataButton(new Color(128,84,179),Color.WHITE), restoreButton=dataButton(new Color(39,134,90),Color.WHITE), resetButton=dataButton(new Color(252,231,231),new Color(181,45,64));
    private Runnable backupAction=()->{}, restoreAction=()->{};
    public void onBackup(Runnable r){backupAction=r;}
    public void onRestore(Runnable r){restoreAction=r;}
    private void refreshDataLanguage(){
        dataTitle.setText(alertText("Data Management","Pengurusan Data","数据管理","தரவு மேலாண்மை"));
        dataNote.setText(alertText("Back up food records only; API keys and preferences are excluded.","Sandarkan rekod makanan sahaja; kunci API dan keutamaan dikecualikan.","仅备份食物记录，不包含 API 密钥和偏好设置。","உணவுப் பதிவுகள் மட்டும்; API விசை மற்றும் விருப்பங்கள் சேர்க்கப்படாது."));
        backupButton.setText(alertText("Backup","Sandaran","备份","காப்புப்பிரதி"));restoreButton.setText(alertText("Restore","Pulihkan","恢复","மீட்டமை"));resetButton.setText(alertText("Reset Records","Tetapkan Semula Rekod","清空记录","பதிவுகளை அழி"));
        for(JComponent c:new JComponent[]{dataTitle,dataNote,backupButton,restoreButton,resetButton}){String t=c instanceof JLabel?((JLabel)c).getText():((JButton)c).getText();c.setFont(Theme.displayFont(t,c==dataTitle||c instanceof JButton?Font.BOLD:Font.PLAIN,c==dataTitle?18:14));}
    }
    private final LanguageManager lang=new LanguageManager(settings);
    private final JLabel title=new JLabel(), subtitle=new JLabel(), general=new JLabel(), language=new JLabel(), note=new JLabel(), about=new JLabel(), version=new JLabel();
    private final JComboBox<String> selector=new JComboBox<>(new String[]{"English","Bahasa Melayu","简体中文","தமிழ்"});
    private java.util.function.BooleanSupplier resetAction=()->false;
    private boolean changing;
    private final JLabel alertTitle=new JLabel(), alertNote=new JLabel();
    private final JComboBox<Integer> alertDays=new JComboBox<>(new Integer[]{1,3,5,7,14});
    private Runnable expiryChanged=()->{};
    private java.util.function.BooleanSupplier expiryAllowed=()->true;
    public void onExpiryChange(Runnable action){expiryChanged=action;}
    public void allowExpiryChange(java.util.function.BooleanSupplier check){expiryAllowed=check;}
    private String alertText(String en,String ms,String zh,String ta){
        switch(settings.getLanguage()){case "ms":return ms;case "zh":return zh;case "ta":return ta;default:return en;}
    }
    private void refreshAlertLanguage(){
        alertTitle.setText(alertText("Expiry Alert Preferences","Keutamaan Amaran Luput","到期提醒设置","காலாவதி எச்சரிக்கை அமைப்புகள்"));
        alertNote.setText(alertText("Notify me before food expires (days)","Maklumkan sebelum makanan luput (hari)","食物到期前提醒（天）","உணவு காலாவதியாகும் முன் நினைவூட்டல் (நாட்கள்)"));
        alertTitle.setFont(Theme.displayFont(alertTitle.getText(),Font.BOLD,18));
        alertNote.setFont(Theme.displayFont(alertNote.getText(),Font.PLAIN,14));
        alertDays.setFont(Theme.displayFont(alertText("14 days","14 hari","14 天","14 நாட்கள்"),Font.PLAIN,15));
        alertDays.revalidate();
        alertDays.repaint();
    }
    public void onReset(java.util.function.BooleanSupplier action){resetAction=action;}
    private final String[] codes={"en","ms","zh","ta"};
    private int languageIndex(){for(int i=0;i<codes.length;i++) if(codes[i].equals(settings.getLanguage())) return i; return -1;}
    public String getLanguage(){return settings.getLanguage();}
    private Runnable languageChanged=()->{};
    public void onLanguageChange(Runnable action){languageChanged=action;}
    public SettingsPanel(){
        try{settings.load();}catch(IOException|IllegalArgumentException ex){selector.setEnabled(false);alertDays.setEnabled(false);JOptionPane.showMessageDialog(this,"Cannot load preferences. Existing file preserved.");}
        setLayout(new BorderLayout(0,12));setBackground(Theme.BACKGROUND);setBorder(BorderFactory.createEmptyBorder(12,0,12,14));
        RoundedPanel header=new RoundedPanel(new Color(225,240,252),26){ @Override protected void paintComponent(Graphics g){super.paintComponent(g); Graphics2D q=(Graphics2D)g.create(); q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); q.clip(new java.awt.geom.RoundRectangle2D.Double(0,0,getWidth()-2,Math.max(0,getHeight()-4),26,26)); q.setColor(new Color(70,135,190,45)); q.fillOval(getWidth()-160,-65,180,180); q.fillOval(getWidth()-85,30,100,100); q.dispose();} };header.setLayout(new GridLayout(2,1));header.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));title.setFont(Theme.TITLE_FONT);title.setForeground(new Color(50,106,155));subtitle.setForeground(new Color(50,106,155));subtitle.setFont(Theme.BODY_FONT);header.add(title);header.add(subtitle);add(header,BorderLayout.NORTH);
        JPanel stack=new JPanel();stack.setOpaque(false);stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        RoundedPanel prefs=card();general.setAlignmentX(Component.LEFT_ALIGNMENT); note.setAlignmentX(Component.LEFT_ALIGNMENT); prefs.add(general);prefs.add(Box.createVerticalStrut(14));JPanel line=new JPanel(new BorderLayout(12,0));line.setOpaque(false);line.add(language,BorderLayout.CENTER);modernCombo(selector);selector.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                JLabel label=(JLabel)super.getListCellRendererComponent(list,value,index,selected,focus);
                label.setFont(Theme.displayFont(label.getText(),Font.PLAIN,15));
                label.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));
                label.setBackground(selected?new Color(237,228,250):new Color(248,245,252));
                label.setForeground(Theme.TEXT);
                return label;
            }
        });selector.setPreferredSize(new Dimension(240,44));line.add(selector,BorderLayout.EAST);line.setAlignmentX(Component.LEFT_ALIGNMENT); prefs.add(line);prefs.add(Box.createVerticalStrut(10));prefs.add(note);stack.add(prefs);stack.add(Box.createVerticalStrut(12));
        RoundedPanel alerts=card(); alertTitle.setAlignmentX(Component.LEFT_ALIGNMENT); alerts.add(alertTitle); alerts.add(Box.createVerticalStrut(12));
        JPanel alertLine=new JPanel(new BorderLayout(12,0)); alertLine.setOpaque(false);
        alertLine.add(alertNote,BorderLayout.CENTER); modernCombo(alertDays); alertDays.setPreferredSize(new Dimension(240,44));
        alertDays.setSelectedItem(ExpiryPreferences.getAlertDays());
        alertDays.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                JLabel l=(JLabel)super.getListCellRendererComponent(list,value,index,selected,focus);
                l.setText(value+" "+alertText("day(s)","hari","天","நாட்கள்"));
                l.setFont(Theme.displayFont(l.getText(),Font.PLAIN,15)); l.setBorder(BorderFactory.createEmptyBorder(6,10,6,10)); l.setBackground(selected?new Color(237,228,250):new Color(248,245,252)); l.setForeground(Theme.TEXT); return l;
            }
        });
        alertLine.add(alertDays,BorderLayout.EAST); alertLine.setAlignmentX(Component.LEFT_ALIGNMENT); alerts.add(alertLine); stack.add(alerts); stack.add(Box.createVerticalStrut(12));
        alertDays.addActionListener(e->{
            Integer value=(Integer)alertDays.getSelectedItem();
            if(value==null||value==ExpiryPreferences.getAlertDays())return;
            if(!expiryAllowed.getAsBoolean()){
                alertDays.setSelectedItem(ExpiryPreferences.getAlertDays());
                JLabel msg=new JLabel(alertText("Wait for AI generation to finish.","Tunggu penjanaan AI selesai.","请等待 AI 生成完成。","AI உருவாக்கம் முடியும் வரை காத்திருக்கவும்."));
                msg.setFont(Theme.displayFont(msg.getText(),Font.PLAIN,14));
                JOptionPane.showMessageDialog(this,msg);return;
            }
            try { settings.setExpiryAlertDays(value); }
            catch(IOException|IllegalArgumentException ex){
                alertDays.setSelectedItem(ExpiryPreferences.getAlertDays());
                JLabel msg=new JLabel(alertText("Cannot save expiry preference.","Keutamaan luput tidak dapat disimpan.","无法保存到期提醒设置。","காலாவதி விருப்பத்தை சேமிக்க முடியவில்லை."));
                msg.setFont(Theme.displayFont(msg.getText(),Font.PLAIN,14));
                JOptionPane.showMessageDialog(this,msg);return;
            }
            expiryChanged.run();
        });
        apiPanel=new APISettingsPanel(settings::getLanguage);stack.add(apiPanel);stack.add(Box.createVerticalStrut(12));
        RoundedPanel data=card();dataTitle.setAlignmentX(Component.LEFT_ALIGNMENT);dataNote.setAlignmentX(Component.LEFT_ALIGNMENT);data.add(dataTitle);data.add(Box.createVerticalStrut(10));data.add(dataNote);JPanel actions=new JPanel(new GridLayout(1,3,8,0));actions.setOpaque(false);actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        for(JButton b:new JButton[]{backupButton,restoreButton,resetButton}){actions.add(b);}data.add(Box.createVerticalStrut(10));data.add(actions);stack.add(data);stack.add(Box.createVerticalStrut(12));
        backupButton.addActionListener(e->backupAction.run());restoreButton.addActionListener(e->restoreAction.run());resetButton.addActionListener(e->{if(JOptionPane.showConfirmDialog(this,alertText("Back up and clear all records?","Sandarkan dan kosongkan semua rekod?","备份并清空所有记录？","காப்புப்பிரதி எடுத்து பதிவுகளை அழிக்கவா?"),dataTitle.getText(),JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)resetAction.getAsBoolean();});
        RoundedPanel info=card();info.add(about);info.add(Box.createVerticalStrut(10));info.add(version);info.add(new JLabel("WIX1002 FOP Hackathon 2026"));stack.add(info);stack.add(Box.createVerticalGlue());
        JScrollPane scroll=new JScrollPane(stack);scroll.setBorder(null);scroll.getViewport().setBackground(Theme.BACKGROUND);styleScroll(scroll);add(scroll,BorderLayout.CENTER);
        
        selector.setSelectedIndex(languageIndex());refreshLanguage();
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
            finally {selector.setSelectedIndex(languageIndex());refreshLanguage();changing=false; if(!old.equals(settings.getLanguage())) languageChanged.run();}
        });
    }
    private void modernCombo(JComboBox<?> selector){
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
            @Override public void paintCurrentValue(Graphics g,Rectangle bounds,boolean focus){
                // BasicComboBoxUI normally overwrites the renderer font with the combo font.
                @SuppressWarnings("unchecked")
                ListCellRenderer<Object> renderer=(ListCellRenderer<Object>)comboBox.getRenderer();
                Component c=renderer.getListCellRendererComponent(listBox,comboBox.getSelectedItem(),-1,false,false);
                if(c instanceof JLabel){JLabel label=(JLabel)c; label.setFont(Theme.displayFont(label.getText(),Font.PLAIN,15)); label.setOpaque(false);}
                currentValuePane.paintComponent(g,c,comboBox,bounds.x,bounds.y,bounds.width,bounds.height,true);
            }
            @Override public void paintCurrentValueBackground(Graphics g,Rectangle bounds,boolean focus){}
            @Override protected JButton createArrowButton(){
                JButton b=new JButton(){
                    @Override protected void paintComponent(Graphics g){
                        Graphics2D q=(Graphics2D)g.create(); q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        q.setColor(new Color(128,84,179)); q.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                        int x=getWidth()/2,y=getHeight()/2; q.drawLine(x-4,y-2,x,y+2); q.drawLine(x,y+2,x+4,y-2); q.dispose();
                    }
                };
                b.setForeground(new Color(128,84,179));
                
                b.setBorderPainted(false);b.setContentAreaFilled(false);b.setFocusPainted(false);
                return b;
            }
        });
    }
    private RoundedPanel card(){RoundedPanel p=new RoundedPanel(Color.WHITE,24);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,240));return p;}
    private void refreshLanguage(){refreshDataLanguage();refreshAlertLanguage();if(apiPanel!=null)apiPanel.refreshLanguage();Object selected=selector.getSelectedItem();if(selected!=null){selector.setFont(Theme.displayFont(selected.toString(),Font.PLAIN,15));selector.revalidate();selector.repaint();}JLabel[] labels={title,subtitle,general,language,note,about,version};String[] keys={"title","subtitle","general","language","note","about","version"};for(int i=0;i<labels.length;i++){labels[i].setText(i==4?alertText("Changes the display language throughout the application.","Menukar bahasa paparan seluruh aplikasi.","更改整个应用程序的显示语言。","பயன்பாடு முழுவதும் காட்சி மொழியை மாற்றுகிறது."):lang.text(keys[i]));labels[i].setFont(Theme.displayFont(labels[i].getText(),i==0||i==2||i==5?Font.BOLD:Font.PLAIN,i==0?26:i==2||i==5?18:14));}revalidate();repaint();}

    private static JButton dataButton(Color bg, Color fg) {
        JButton b = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D p=(Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(!isEnabled()?new Color(220,220,220):getModel().isPressed()?bg.darker():bg);
                p.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                if(hasFocus()){p.setColor(fg);p.drawRoundRect(3,3,getWidth()-7,getHeight()-7,12,12);}
                p.dispose();super.paintComponent(g);
            }
        };
        b.setForeground(fg);b.setBackground(bg);b.setOpaque(false);b.setContentAreaFilled(false);
        b.setBorderPainted(false);b.setFocusPainted(false);b.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        b.setPreferredSize(new Dimension(150,40));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;
    }
    private static void styleScroll(JScrollPane scroll) {
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        JScrollBar bar=scroll.getVerticalScrollBar();bar.setUnitIncrement(18);bar.setPreferredSize(new Dimension(12,0));
        bar.setOpaque(false);bar.setBorder(null);
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI(){
            @Override protected JButton createDecreaseButton(int orientation){return emptyButton();}
            @Override protected JButton createIncreaseButton(int orientation){return emptyButton();}
            private JButton emptyButton(){JButton b=new JButton();Dimension d=new Dimension(0,0);b.setPreferredSize(d);b.setMinimumSize(d);b.setMaximumSize(d);b.setFocusable(false);return b;}
            @Override protected Dimension getMinimumThumbSize(){return new Dimension(8,32);}
            @Override protected void paintTrack(Graphics g,JComponent c,Rectangle r){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(new Color(237,228,250));p.fillRoundRect(r.x+2,r.y+2,Math.max(0,r.width-4),Math.max(0,r.height-4),8,8);p.dispose();}
            @Override protected void paintThumb(Graphics g,JComponent c,Rectangle r){if(r.isEmpty()||!c.isEnabled())return;Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(isDragging?new Color(128,84,179):isThumbRollover()?new Color(161,126,202):new Color(188,161,222));p.fillRoundRect(r.x+2,r.y+2,Math.max(0,r.width-4),Math.max(0,r.height-4),8,8);p.dispose();}
        });
    }
}

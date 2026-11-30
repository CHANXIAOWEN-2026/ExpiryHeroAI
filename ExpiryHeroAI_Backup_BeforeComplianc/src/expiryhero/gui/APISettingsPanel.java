package expiryhero.gui;
import expiryheroai.*;
import java.awt.*;
import java.util.Arrays;
import java.util.function.Supplier;
import javax.swing.*;
final class APISettingsPanel extends RoundedPanel {
    private final Supplier<String> language;
    private final JLabel title=new JLabel(), label=new JLabel(), status=new JLabel(), note=new JLabel(), modelLabel=new JLabel();
    private final JPasswordField key=new JPasswordField(24){
        @Override protected void paintComponent(Graphics g){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(new Color(248,245,252));p.fillRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);p.setColor(new Color(224,212,239));p.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);p.dispose();super.paintComponent(g);}
    };
    private final JButton show=rounded(new Color(237,228,250),new Color(101,66,152)), save=rounded(new Color(128,84,179),Color.WHITE), test=rounded(new Color(39,134,90),Color.WHITE), remove=rounded(new Color(252,231,231),new Color(181,45,64));
    private final char mask=key.getEchoChar();
    private boolean busy, visible;
    private String model="ilmu-mini-v3.3";
    private int state=0;
    APISettingsPanel(Supplier<String> language){
        super(Color.WHITE,24);this.language=language;
        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));setBorder(BorderFactory.createEmptyBorder(20,20,20,20));setAlignmentX(Component.LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE,360));
        for(JLabel l:new JLabel[]{title,label,status,note,modelLabel})l.setAlignmentX(Component.LEFT_ALIGNMENT); key.setOpaque(false);key.setBorder(BorderFactory.createEmptyBorder(9,12,9,12));key.setFont(new Font(Font.DIALOG,Font.PLAIN,15));
        add(title);add(Box.createVerticalStrut(12));add(modelLabel);add(Box.createVerticalStrut(8));add(label);add(Box.createVerticalStrut(5));
        JPanel row=new JPanel(new BorderLayout(8,0));row.setOpaque(false);row.setAlignmentX(Component.LEFT_ALIGNMENT);row.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));row.add(key,BorderLayout.CENTER);row.add(show,BorderLayout.EAST);add(row);
        JPanel actions=new JPanel(new GridLayout(1,3,8,0));actions.setOpaque(false);actions.setAlignmentX(Component.LEFT_ALIGNMENT);actions.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));actions.add(save);actions.add(test);actions.add(remove);add(Box.createVerticalStrut(8));add(actions);add(Box.createVerticalStrut(12));add(status);add(Box.createVerticalStrut(6));add(note);
        show.addActionListener(e->{visible=!visible;key.setEchoChar(visible?(char)0:mask);refreshLanguage();});
        save.addActionListener(e->{String v=value();if(v.isEmpty()){state=4;refreshLanguage();return;}try{APIConfig.saveKey(v);state=2;}catch(Exception ex){state=5;}refreshLanguage();});
        remove.addActionListener(e->{JLabel msg=new JLabel(t("Remove the locally stored key?","Buang kunci yang disimpan?","删除本地保存的密钥？","சேமித்த விசையை அகற்றவா?"));InventoryLanguage.font(msg,msg.getText());if(JOptionPane.showConfirmDialog(this,msg,"ILMU",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{APIConfig.saveKey("");key.setText("");visible=false;key.setEchoChar(mask);state=0;}catch(Exception ex){state=5;}refreshLanguage();});
        test.addActionListener(e->{String v=value();if(v.isEmpty()){state=4;refreshLanguage();return;}busy=true;state=6;refreshLanguage();new SwingWorker<Boolean,Void>(){protected Boolean doInBackground(){try{new AIHelper().testConnection(v,model);return true;}catch(AIServiceException ex){return false;}}protected void done(){try{state=get()?7:8;}catch(Exception ex){state=8;}busy=false;refreshLanguage();}}.execute();});
        try{key.setText(APIConfig.read("API_KEY",""));model=APIConfig.read("MODEL",model);state=value().isEmpty()?0:1;}catch(Exception ex){state=5;}refreshLanguage();
    }
    private static JButton rounded(Color bg,Color fg){
        JButton b=new JButton(){@Override protected void paintComponent(Graphics g){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(!isEnabled()?new Color(220,220,220):getModel().isPressed()?bg.darker():bg);p.fillRoundRect(0,0,getWidth(),getHeight(),16,16);p.dispose();super.paintComponent(g);}};
        b.setForeground(fg);b.setContentAreaFilled(false);b.setOpaque(false);b.setBorderPainted(false);b.setFocusPainted(false);b.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;
    }
    private String value(){char[] chars=key.getPassword();try{return new String(chars).trim();}finally{Arrays.fill(chars,'\0');}}
    private String t(String en,String ms,String zh,String ta){switch(language.get()){case "ms":return ms;case "zh":return zh;case "ta":return ta;default:return en;}}
    private void text(JComponent c,String v,int style,int size){if(c instanceof JLabel)((JLabel)c).setText(v);else ((JButton)c).setText(v);c.setFont(Theme.displayFont(v,style,size));}
    void refreshLanguage(){
        text(title,t("AI Configuration","Konfigurasi AI","AI 配置","AI அமைப்பு"),Font.BOLD,18);
        text(label,t("API Key","Kunci API","API 密钥","API விசை"),0,14);
        text(modelLabel,t("Model: ","Model: ","模型：","மாதிரி: ")+model,0,14);
        text(show,visible?t("Hide","Sembunyi","隐藏","மறை"):t("Show","Papar","显示","காட்டு"),1,13);
        text(save,t("Save Key","Simpan Kunci","保存密钥","விசையைச் சேமி"),1,13);
        text(test,t("Test Connection","Uji Sambungan","测试连接","இணைப்பைச் சோதி"),1,13);
        text(remove,t("Remove Key","Buang Kunci","删除密钥","விசையை அகற்று"),1,13);
        String[] messages={t("No saved key","Tiada kunci","未保存密钥","சேமித்த விசை இல்லை"),t("Key configured","Kunci ditetapkan","密钥已配置","விசை அமைக்கப்பட்டது"),t("Key saved","Kunci disimpan","密钥已保存","விசை சேமிக்கப்பட்டது"),"",t("Enter a key first","Masukkan kunci","请先输入密钥","முதலில் விசையை உள்ளிடவும்"),t("Cannot access configuration","Konfigurasi tidak dapat diakses","无法访问配置","அமைப்பை அணுக முடியவில்லை"),t("Testing...","Menguji...","正在测试…","சோதிக்கிறது…"),t("Connection successful","Sambungan berjaya","连接成功","இணைப்பு வெற்றி"),t("Connection failed; check key, model or network","Sambungan gagal; semak kunci, model atau rangkaian","连接失败；检查密钥、模型或网络","இணைப்பு தோல்வி; விசை, மாதிரி அல்லது இணையத்தைச் சரிபார்க்கவும்")};
        text(status,messages[state],Font.BOLD,14); status.setForeground(state==1||state==2||state==7?new Color(18,133,81):state==4||state==5||state==8?new Color(181,45,64):new Color(101,66,152)); note.setForeground(new Color(90,90,90));
        text(note,t("Your API key is stored locally in plaintext. Testing may use credits.","Kunci teks biasa setempat. Ujian mungkin menggunakan kredit.","密钥以本地明文保存。测试可能消耗额度。","விசை உள்ளூரில் எளிய உரையாக சேமிக்கப்படும். சோதனைக்கு கிரெடிட் தேவைப்படலாம்."),0,12);
        key.setEnabled(!busy);show.setEnabled(!busy);save.setEnabled(!busy);test.setEnabled(!busy);remove.setEnabled(!busy);revalidate();repaint();
    }
}

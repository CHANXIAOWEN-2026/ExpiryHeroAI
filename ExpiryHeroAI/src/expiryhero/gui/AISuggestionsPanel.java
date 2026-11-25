package expiryhero.gui;
import expiryhero.model.*;
import expiryheroai.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.*;

public class AISuggestionsPanel extends JPanel {
    private final InventoryManager inventory;
    private final WasteTrackerPanel waste;
    private final Color purple = new Color(128,84,179);
    private final JTextPane result = new JTextPane();
    private JScrollPane responseScroll;
    private String copyText="";
    private final JPanel ingredients = new JPanel();
    private final JButton[] tabs = new JButton[3];
    private final JLabel responseTitle = new JLabel(), sectionTitle = new JLabel();
    private final JLabel modeLabel = new JLabel("Recipe ingredient selection"), audienceLabel = new JLabel("Sharing audience");
    private final JProgressBar progress = new JProgressBar();
    private final JButton regenerate = new JButton("Regenerate");
    private final JLabel status = new JLabel("Ready - online or offline fallback");
    private final JComboBox<String> feature = new JComboBox<>(new String[]{"Recipe Generator", "Waste Advice", "Community Food Sharing"});
    private final JComboBox<String> audience = new JComboBox<>(new String[]{"Roommates", "Community group"});
    private final JComboBox<String> mode = new JComboBox<>(new String[]{"All available ingredients", "Expiring soon only", "Fresh ingredients only"});
    private final JButton generate = new JButton("Generate Suggestions"), copy = new JButton("Copy Response");
    public AISuggestionsPanel(InventoryManager inventory, WasteTrackerPanel waste) {
        this.inventory=inventory; this.waste=waste;
        setLayout(new BorderLayout(12,12)); setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12,0,12,14));
        RoundedPanel header=new RoundedPanel(new Color(237,228,250),26){
            @Override protected void paintComponent(Graphics g){super.paintComponent(g); Graphics2D p=(Graphics2D)g.create(); p.setColor(new Color(128,84,179,30)); p.fillOval(getWidth()-160,-65,180,180); p.fillOval(getWidth()-85,30,100,100); p.dispose();}
        };
        header.setBorder(BorderFactory.createEmptyBorder(16,20,20,20)); header.setLayout(new GridLayout(2,1));
        header.add(label("AI Smart Assistant",28,purple)); header.add(label("Eat smarter. Waste less. Share more. | Powered by ILMU AI",14,purple));
        JPanel top=transparent(new BorderLayout(0,10)); top.add(header,BorderLayout.NORTH);
        JPanel choices=transparent(new GridLayout(1,3,10,0));
        String[] names={"Recipe Generator","Waste Advice","Community Food Sharing"};
        String[] notes={"Cook with what you have","Reduce food waste","Support your community"};
        for(int i=0;i<3;i++){final int index=i; tabs[i]=new JButton("<html><b>"+names[i]+"</b><br>"+notes[i]+"</html>"); tabs[i].setIcon(new FeatureIcon(i)); tabs[i].setIconTextGap(12); tabs[i].setContentAreaFilled(false); tabs[i].setOpaque(false); tabs[i].setUI(new javax.swing.plaf.basic.BasicButtonUI(){@Override public void paint(Graphics g,JComponent c){JButton b=(JButton)c;Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(b.getBackground());p.fillRoundRect(0,0,b.getWidth()-1,b.getHeight()-1,20,20);if(feature.getSelectedIndex()==index){p.setColor(b.getForeground());p.setStroke(new BasicStroke(2));p.drawRoundRect(1,1,b.getWidth()-3,b.getHeight()-3,20,20);}p.dispose();super.paint(g,c);}}); tabs[i].setHorizontalAlignment(SwingConstants.LEFT); tabs[i].setFont(Theme.BODY_FONT); tabs[i].setFocusPainted(false); tabs[i].setPreferredSize(new Dimension(160,66)); tabs[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); tabs[i].addActionListener(e->feature.setSelectedIndex(index)); choices.add(tabs[i]);}
        top.add(choices,BorderLayout.CENTER); add(top,BorderLayout.NORTH);
        RoundedPanel left=panel(Color.WHITE); left.setPreferredSize(new Dimension(300,0)); left.setLayout(new BorderLayout(8,8));
        JPanel controls=transparent(new GridBagLayout()); GridBagConstraints gc=new GridBagConstraints(); gc.gridx=0; gc.weightx=1; gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(0,0,7,0); for(JComponent c:new JComponent[]{modeLabel,mode,audienceLabel,audience,sectionTitle}){gc.gridy++;controls.add(c,gc);}
        mode.setFont(Theme.BODY_FONT); audience.setFont(Theme.BODY_FONT); for(JComboBox<String> c:java.util.Arrays.asList(mode,audience)){c.setBackground(Color.WHITE);c.setPreferredSize(new Dimension(220,36));} sectionTitle.setFont(Theme.HEADING_FONT); sectionTitle.setForeground(Theme.DARK_GREEN);
        left.add(controls,BorderLayout.NORTH); ingredients.setLayout(new BoxLayout(ingredients,BoxLayout.Y_AXIS)); ingredients.setBackground(Color.WHITE);
        JScrollPane ingredientScroll=new JScrollPane(ingredients); ingredientScroll.setBorder(BorderFactory.createEmptyBorder()); ingredientScroll.getVerticalScrollBar().setUnitIncrement(16); left.add(ingredientScroll,BorderLayout.CENTER);
        style(generate,purple); left.add(generate,BorderLayout.SOUTH); add(left,BorderLayout.WEST);
        RoundedPanel right=panel(Color.WHITE); right.setLayout(new BorderLayout(8,8)); JPanel responseTop=transparent(new GridBagLayout()); responseTitle.setFont(new Font("Segoe UI",Font.BOLD,22)); responseTitle.setForeground(purple); GridBagConstraints rc=new GridBagConstraints();rc.gridx=0;rc.gridy=0;rc.weightx=1;rc.fill=GridBagConstraints.HORIZONTAL;rc.insets=new Insets(0,0,5,0);responseTop.add(responseTitle,rc);rc.gridy++;responseTop.add(status,rc); progress.setIndeterminate(false); progress.setVisible(false); rc.gridy++;responseTop.add(progress,rc); right.add(responseTop,BorderLayout.NORTH);
        result.setEditable(false); result.setMargin(new Insets(12,12,12,12)); result.setFont(new Font("Segoe UI",Font.PLAIN,15)); result.setBackground(new Color(250,248,253)); responseScroll=new JScrollPane(result); responseScroll.setBorder(BorderFactory.createEmptyBorder()); right.add(responseScroll,BorderLayout.CENTER);
        JPanel actions=transparent(new FlowLayout(FlowLayout.RIGHT)); style(copy,Theme.GREEN); style(regenerate,purple); actions.add(regenerate); actions.add(copy); right.add(actions,BorderLayout.SOUTH); add(right,BorderLayout.CENTER);
        feature.addActionListener(e->{updateControls();clearResponse();refresh();}); mode.addActionListener(e->{clearResponse();refresh();}); audience.addActionListener(e->clearResponse());
        generate.addActionListener(e->generate()); regenerate.addActionListener(e->generate()); copy.addActionListener(e->{try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(copyText),null);}catch(Exception ex){JOptionPane.showMessageDialog(this,"Could not copy response.");}});
        updateControls(); clearResponse();
        refresh();
    }
    private static class FeatureIcon implements Icon {
        private final int type; FeatureIcon(int type){this.type=type;}
        public int getIconWidth(){return 30;} public int getIconHeight(){return 30;}
        public void paintIcon(Component c,Graphics g,int x,int y){Graphics2D p=(Graphics2D)g.create();p.translate(x,y);p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(c.getForeground());p.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            if(type==0){p.drawOval(5,5,20,20);p.drawOval(9,9,12,12);p.drawLine(2,4,2,26);p.drawLine(28,4,28,26);}
            else if(type==1){p.drawLine(4,25,26,25);p.drawRect(5,15,5,10);p.drawRect(13,10,5,15);p.drawRect(21,4,5,21);}
            else{p.drawOval(5,3,8,8);p.drawOval(17,3,8,8);p.drawArc(1,13,16,15,0,180);p.drawArc(13,13,16,15,0,180);}p.dispose();}
    }
    private RoundedPanel panel(Color c){RoundedPanel p=new RoundedPanel(c,24);p.setBorder(BorderFactory.createEmptyBorder(16,16,20,16));return p;}
    private JLabel label(String s,int size,Color c){JLabel l=new JLabel(s);l.setFont(new Font("Segoe UI",Font.BOLD,size));l.setForeground(c);return l;}
    private JTextArea area(){JTextArea t=new JTextArea();t.setEditable(false);t.setLineWrap(true);t.setWrapStyleWord(true);t.setFont(Theme.BODY_FONT);t.setMargin(new Insets(12,12,12,12));return t;}
    private JPanel transparent(LayoutManager l){JPanel p=new JPanel(l);p.setOpaque(false);return p;}
    private void style(JButton b,Color c){b.setUI(new javax.swing.plaf.basic.BasicButtonUI(){@Override public void paint(Graphics g,JComponent comp){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(!b.isEnabled()?new Color(170,170,170):b.getModel().isPressed()?c.darker():c);p.fillRoundRect(0,0,b.getWidth(),b.getHeight(),20,20);p.dispose();super.paint(g,comp);}});b.setContentAreaFilled(false);b.setBorderPainted(false);b.setOpaque(false);b.setForeground(Color.WHITE);b.setFont(Theme.BUTTON_FONT);b.setFocusPainted(false);b.setPreferredSize(new Dimension(160,42));}
    private FoodItem[] snapshot(){FoodItem[] items=new FoodItem[inventory.getCount()];for(int i=0;i<items.length;i++){FoodItem f=inventory.getFoodAt(i);items[i]=new FoodItem(f.getName(),f.getQuantity(),f.getExpiryDate());}return items;}
    private RecipeFeature.Mode selectedMode(){return RecipeFeature.Mode.values()[mode.getSelectedIndex()];}
    private void clearResponse(){responseScroll.setViewportView(result);status.setText("Ready - response source shown after generation");status.setForeground(purple);result.setText("Click Generate to receive suggestions.\n\nOnline responses are labelled ILMU online. Offline rules are not GenAI.");copy.setEnabled(false);regenerate.setEnabled(false);}
    private void updateControls(){int f=feature.getSelectedIndex();boolean idle=generate.isEnabled();audience.setVisible(f==2);audienceLabel.setVisible(f==2);mode.setVisible(f==0);modeLabel.setVisible(f==0);audience.setEnabled(idle&&f==2);mode.setEnabled(idle&&f==0);generate.setText(new String[]{"Generate Recipe","Generate Advice","Generate Message"}[f]);responseTitle.setText(new String[]{"Generated Recipe","Personalised Waste Advice","Community Sharing Message"}[f]);sectionTitle.setText(new String[]{"Available ingredients","Waste summary - 7 days","Available surplus food"}[f]);Color[] bg={Theme.LIGHT_GREEN,Theme.LIGHT_ORANGE,Theme.LIGHT_BLUE};Color[] fg={Theme.GREEN,new Color(160,105,0),Theme.BLUE};for(int i=0;i<3;i++){tabs[i].setEnabled(idle);tabs[i].setBackground(bg[i]);tabs[i].setForeground(fg[i]);tabs[i].setBorder(BorderFactory.createEmptyBorder(8,12,8,12));}revalidate();repaint();}
    private void tile(String title,String detail,Color bg,Color fg){RoundedPanel p=panel(bg);p.setLayout(new BorderLayout(0,4));p.setBorder(BorderFactory.createEmptyBorder(9,12,12,12));p.add(label(title,14,fg),BorderLayout.NORTH);JTextArea text=area();text.setText(detail);text.setMargin(new Insets(0,0,0,0));text.setOpaque(false);text.setRows(2);p.add(text,BorderLayout.CENTER);p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));ingredients.add(p);ingredients.add(Box.createVerticalStrut(7));}
    public void refresh(){ingredients.removeAll();int f=feature.getSelectedIndex();if(f==1){try{waste.WasteTracker t=waste.snapshotWaste();long used=0,lost=0;double cost=0;java.time.LocalDate today=java.time.LocalDate.now();for(int i=0;i<t.getCount();i++){waste.UsageRecord r=t.getRecord(i);java.time.LocalDate d=java.time.LocalDate.parse(r.getDate());if(d.isBefore(today.minusDays(6))||d.isAfter(today))continue;if(r instanceof waste.WastedRecord){lost+=r.getQuantity();cost+=((waste.WastedRecord)r).getPrice()*r.getQuantity();}else used+=r.getQuantity();}tile("Food consumed",used+" units",Theme.LIGHT_GREEN,Theme.GREEN);tile("Food wasted",lost+" units",Theme.LIGHT_RED,Theme.RED);tile("Estimated loss",String.format("RM %.2f",cost),Theme.LIGHT_ORANGE,new Color(160,105,0));}catch(Exception e){tile("Waste summary unavailable","Check waste records.",Theme.LIGHT_RED,Theme.RED);}}else{FoodItem[] selected=RecipeFeature.eligibleLots(snapshot(),f==2?RecipeFeature.Mode.SOON:selectedMode());int count=0;for(FoodItem item:selected){if(f==2&&count>=3)break;boolean soon="Expiring Soon".equals(item.getStatus());tile(item.getName(),item.getQuantity()+" units | "+item.getDaysUntilExpiry()+" day(s) left\n"+item.getStatus(),soon?Theme.LIGHT_ORANGE:Theme.LIGHT_GREEN,soon?new Color(160,105,0):Theme.GREEN);count++;}if(count==0)tile("No eligible ingredients","Add in-date food to your inventory.",Theme.LIGHT_BLUE,Theme.BLUE);}ingredients.revalidate();ingredients.repaint();}
    private void generate(){
        refresh(); responseScroll.setViewportView(result); final AIFeature task;
        try {switch(feature.getSelectedIndex()){case 1:task=new WasteAdviceFeature(waste.snapshotWaste());break;case 2:ShareMessageFeature share=new ShareMessageFeature(snapshot());share.setAudience(audience.getSelectedIndex()+1);task=share;break;default:task=new RecipeFeature(snapshot(),selectedMode());}}
        catch(Exception ex){status.setText("Cannot prepare data");result.setText(ex.getMessage());return;}
        generate.setEnabled(false);feature.setEnabled(false);audience.setEnabled(false);mode.setEnabled(false);copy.setEnabled(false);regenerate.setEnabled(false);updateControls();progress.setVisible(true);progress.setIndeterminate(true);status.setForeground(purple);status.setText("Generating... please wait");result.setText("Preparing response...");
        new SwingWorker<String,Void>(){protected String doInBackground() throws Exception{return task.run();}protected void done(){try{String text=get();formatResponse(text);copyText=result.getText();if(task instanceof RecipeFeature && text.startsWith("ILMU online")){try{showPlan(((RecipeFeature)task).parsePlan(text.substring(text.indexOf('\n')+1)));}catch(RuntimeException invalid){formatResponse("Structured recipe could not be validated. Regenerate before using quantities.\n\n"+text);copyText=result.getText();}}status.setText(text.split("\\n",2)[0]);copy.setEnabled(true);regenerate.setEnabled(true);status.setForeground(text.startsWith("ILMU online")?Theme.GREEN:new Color(160,105,0));}catch(Exception ex){status.setText("Generation failed");Throwable cause=ex.getCause();result.setText(cause==null?ex.toString():cause.getMessage());}finally{progress.setIndeterminate(false);progress.setVisible(false);result.setCaretPosition(0);generate.setEnabled(true);feature.setEnabled(true);updateControls();}}}.execute();
    }

    private JPanel recipeCard(JPanel parent,String heading,String detail,Color bg,Color fg){
        RoundedPanel card=panel(bg);card.setLayout(new BorderLayout(0,5));card.add(label("<html>"+safe(heading)+"</html>",18,fg),BorderLayout.NORTH);
        JTextArea body=area();body.setText(detail);body.setOpaque(false);body.setMargin(new Insets(0,0,0,0));card.add(body,BorderLayout.CENTER);card.setAlignmentX(Component.LEFT_ALIGNMENT);parent.add(card);parent.add(Box.createVerticalStrut(9));return card;
    }
    private String safe(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
    private void showPlan(RecipePlan p){
        JPanel cards=new JPanel(new GridBagLayout());cards.setBackground(new Color(250,248,253));
        JPanel stack=new JPanel(){@Override public Dimension getPreferredSize(){Dimension d=super.getPreferredSize();d.width=Math.max(100,responseScroll.getViewport().getWidth()-20);return d;}};stack.setOpaque(false);stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        StringBuilder plain=new StringBuilder(p.title+"\n"+p.description+"\n"+p.minutes+" min | "+p.servings+" servings | "+p.difficulty+"\n");
        recipeCard(stack,p.title,p.description+"\n\n"+p.minutes+" min   |   "+p.servings+" servings   |   "+p.difficulty,new Color(237,228,250),purple);
        long priority=0,remaining=0;for(RecipePlan.Usage u:p.usage){if("Expiring Soon".equals(u.food.getStatus()))priority+=u.used;remaining+=u.food.getQuantity()-u.used;}
        recipeCard(stack,"Recipe overview",p.usage.size()+" batches used   |   "+priority+" priority units used   |   "+remaining+" units left in used batches",Theme.LIGHT_BLUE,Theme.BLUE);
        for(RecipePlan.Usage u:p.usage){boolean soon="Expiring Soon".equals(u.food.getStatus());String detail=u.used+" / "+u.food.getQuantity()+" units used | "+(u.food.getQuantity()-u.used)+" remaining if prepared\n"+u.food.getStatus()+" | "+u.food.getExpiryDate();JPanel card=recipeCard(stack,u.food.getName(),detail,soon?Theme.LIGHT_ORANGE:Theme.LIGHT_GREEN,soon?new Color(160,105,0):Theme.GREEN);JProgressBar bar=new JProgressBar(0,u.food.getQuantity());bar.setValue(u.used);bar.setForeground(soon?new Color(210,145,30):Theme.GREEN);card.add(bar,BorderLayout.SOUTH);plain.append("\n").append(u.food.getName()).append(": ").append(detail);}
        int i=0;for(String step:p.steps){recipeCard(stack,"Step "+(++i),step,Color.WHITE,purple);plain.append("\n").append(i).append(". ").append(step);}
        recipeCard(stack,"Food-saving tip",p.tip,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append("\nTip: ").append(p.tip);copyText=plain.toString();
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.NORTH;c.insets=new Insets(8,8,8,8);cards.add(stack,c);c.gridy=1;c.weighty=1;cards.add(Box.createGlue(),c);responseScroll.setViewportView(cards);responseScroll.getViewport().setViewPosition(new Point(0,0));
    }
    private void formatResponse(String text) {
        result.setText("");
        javax.swing.text.StyledDocument doc=result.getStyledDocument();
        try {
            for(String raw:text.split("\\R",-1)) {
                String line=raw.trim();
                boolean heading=line.matches("^#{1,6}\\s+.*");
                if(heading) line=line.replaceFirst("^#{1,6}\\s+", "");
                if(line.matches("^[-*_]{3,}$")) line="────────────────────";
                else line=line.replaceFirst("^[-*+]\\s+", "•  ");
                java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\*\\*(.+?)\\*\\*|__(.+?)__|(?<!\\*)\\*([^*]+)\\*(?!\\*)").matcher(line);
                int pos=0;
                while(m.find()) {
                    appendStyled(doc,line.substring(pos,m.start()),heading,false,heading);
                    String value=m.group(1)!=null?m.group(1):m.group(2)!=null?m.group(2):m.group(3);
                    appendStyled(doc,value,heading||m.group(3)==null,m.group(3)!=null,heading);
                    pos=m.end();
                }
                appendStyled(doc,line.substring(pos)+"\n",heading,false,heading);
            }
        } catch(javax.swing.text.BadLocationException ex) {result.setText(text);}
        result.setCaretPosition(0);
    }
    private void appendStyled(javax.swing.text.StyledDocument doc,String text,boolean bold,boolean italic,boolean heading) throws javax.swing.text.BadLocationException {
        javax.swing.text.SimpleAttributeSet a=new javax.swing.text.SimpleAttributeSet();
        javax.swing.text.StyleConstants.setFontFamily(a,"Segoe UI");
        javax.swing.text.StyleConstants.setFontSize(a,heading?19:15);
        javax.swing.text.StyleConstants.setBold(a,bold);
        javax.swing.text.StyleConstants.setItalic(a,italic);
        javax.swing.text.StyleConstants.setForeground(a,heading?purple:Theme.TEXT);
        doc.insertString(doc.getLength(),text,a);
    }
}

package expiryhero.gui;
import expiryhero.model.*;
import expiryheroai.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class AISuggestionsPanel extends JPanel {
    private final InventoryManager inventory;
    private final WasteTrackerPanel waste;
    private final Color purple = new Color(128,84,179);
    private final JTextPane result = new JTextPane();
    private JScrollPane responseScroll;
    private String copyText="";
    private RecipePlan activePlan;
    private final JButton cooked = new JButton("Mark as Cooked");
    private final JButton saveRecipe = new JButton("Save Recipe");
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
    private final JButton minus = new JButton("-"), plus = new JButton("+");
    private final JSpinner servings = new JSpinner(new SpinnerNumberModel(1,1,20,1));
    private final JComboBox<String> meal = new JComboBox<>(new String[]{"Any meal","Breakfast","Brunch","Lunch","Tea time","Dinner","Supper","Snacks","Dessert","Small treats","Drinks","Other"});
    private final JComboBox<String> cuisine = new JComboBox<>(new String[]{"Any cuisine","Malaysian","Chinese","Malay","Indian","Western","Japanese","Korean","Thai","Italian","Vietnamese","Fusion","Other"});
    private final JComboBox<String> pantry = new JComboBox<>(
    new String[]{
        "Only use what I have",
        "Include basic seasonings",
        "Allow extra groceries"
    }
);
    private final JCheckBox useAll = new JCheckBox("Try to use every available ingredient", true);
    private final JTextArea request = new JTextArea(3,18);
    private final JPanel preferencesPanel = new JPanel(new GridBagLayout());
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
        RoundedPanel left=panel(Color.WHITE); left.setPreferredSize(new Dimension(340,0)); left.setLayout(new BorderLayout(8,8));
        JPanel controls=transparent(new GridBagLayout()); GridBagConstraints gc=new GridBagConstraints(); gc.gridx=0; gc.weightx=1; gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(0,0,7,0); for(JComponent c:new JComponent[]{preferencesPanel,modeLabel,mode,useAll,audienceLabel,audience,sectionTitle}){gc.gridy++;controls.add(c,gc);}
        mode.setFont(Theme.BODY_FONT); audience.setFont(Theme.BODY_FONT); for(JComboBox<String> c:java.util.Arrays.asList(mode,audience)){c.setBackground(Color.WHITE);c.setPreferredSize(new Dimension(220,36));} sectionTitle.setFont(Theme.HEADING_FONT); sectionTitle.setForeground(Theme.DARK_GREEN);
        useAll.setOpaque(false);useAll.setFont(new Font("Segoe UI",Font.PLAIN,12));useAll.setForeground(purple);useAll.setToolTipText("Combine all eligible ingredients when suitable, without using all stock.");useAll.addActionListener(e->clearResponse());
        pantry.setSelectedIndex(1); request.setLineWrap(true);request.setWrapStyleWord(true);request.setFont(Theme.BODY_FONT);
        preferencesPanel.setOpaque(false); GridBagConstraints pc=new GridBagConstraints();pc.gridx=0;pc.gridy=0;pc.weightx=1;pc.fill=GridBagConstraints.HORIZONTAL;pc.insets=new Insets(0,0,8,0);
        JLabel heading=label("Recipe Preferences",19,purple); heading.setBorder(BorderFactory.createEmptyBorder(4,0,8,0)); preferencesPanel.add(heading,pc);
        JPanel servingRow=transparent(new BorderLayout(8,0)); style(minus,purple);style(plus,purple);
        minus.setPreferredSize(new Dimension(42,36));plus.setPreferredSize(new Dimension(42,36));
        minus.setMargin(new Insets(0, 0, 0, 0));
        plus.setMargin(new Insets(0, 0, 0, 0));
        minus.setFont(new Font("Segoe UI", Font.BOLD, 22));
        plus.setFont(new Font("Segoe UI", Font.BOLD, 22));
        minus.addActionListener(e->{int n=(Integer)servings.getValue();if(n>1)servings.setValue(n-1);});plus.addActionListener(e->{int n=(Integer)servings.getValue();if(n<20)servings.setValue(n+1);});
        JLabel count=label("1 person",16,purple);count.setHorizontalAlignment(SwingConstants.CENTER);servings.addChangeListener(e->{int n=(Integer)servings.getValue();count.setText(n+(n==1?" person":" people"));});
        servingRow.add(minus,BorderLayout.WEST);servingRow.add(count,BorderLayout.CENTER);servingRow.add(plus,BorderLayout.EAST);
        for(JComboBox<String> combo:java.util.Arrays.asList(meal,cuisine,pantry,mode,audience)) modernCombo(combo);
        request.setBackground(new Color(248,245,252));request.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));JScrollPane requestScroll=new JScrollPane(request);requestScroll.setBorder(BorderFactory.createLineBorder(new Color(224,212,239)));requestScroll.setPreferredSize(new Dimension(200,78)); styleScrollBar(requestScroll);
        String[] labels={"Number of servings","Meal type","Preferred cuisine","Cooking flexibility","Special requests (optional)"};
        JComponent[] fields={servingRow,meal,cuisine,pantry,requestScroll};
        JTextArea pantryHint = new JTextArea(
        "Allow salt, sugar, oil, sauces and common spices."
    );

    pantryHint.setEditable(false);
    pantryHint.setFocusable(false);
    pantryHint.setOpaque(false);
    pantryHint.setMargin(new Insets(6, 0, 4, 0));
    pantryHint.setLineWrap(true);
    pantryHint.setWrapStyleWord(true);
    pantryHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    pantryHint.setForeground(new Color(117, 101, 139));

    String[] pantryHints = {
        "Use only ingredients from your selected inventory.",
        "Allow salt, sugar, oil, sauces and common spices.",
        "Allow other ingredients that you may need to buy."
    };

    pantry.addActionListener(e -> {
        pantryHint.setText(
            pantryHints[pantry.getSelectedIndex()]
        );
        preferencesPanel.revalidate();
        preferencesPanel.repaint();
    });
    for (int i = 0; i < fields.length; i++) {

        pc.gridy++;
        preferencesPanel.add(
            label(labels[i], 13, Theme.TEXT), pc
        );

        pc.gridy++;
        preferencesPanel.add(fields[i], pc);

        if (fields[i] == pantry) {
            pc.gridy++;
            preferencesPanel.add(pantryHint, pc);
        }
    }
        JPanel leftContent=transparent(new BorderLayout(0,8));leftContent.add(controls,BorderLayout.NORTH); ingredients.setLayout(new BoxLayout(ingredients,BoxLayout.Y_AXIS)); ingredients.setBackground(Color.WHITE);
        leftContent.add(ingredients,BorderLayout.CENTER); JScrollPane leftScroll=new JScrollPane(leftContent);leftScroll.setBorder(BorderFactory.createEmptyBorder());leftScroll.getViewport().setBackground(Color.WHITE);leftScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);leftScroll.getVerticalScrollBar().setUnitIncrement(16);leftScroll.getVerticalScrollBar().setPreferredSize(new Dimension(9,0));left.add(leftScroll,BorderLayout.CENTER); styleScrollBar(leftScroll);
        leftScroll.setViewportBorder(
            BorderFactory.createEmptyBorder(0, 0, 0, 12)
        );
        leftScroll.setBackground(Color.WHITE);
        leftScroll.getViewport().setBackground(Color.WHITE);
        style(generate,purple); left.add(generate,BorderLayout.SOUTH); add(left,BorderLayout.WEST);
        RoundedPanel right=panel(Color.WHITE); right.setLayout(new BorderLayout(8,8)); JPanel responseTop=transparent(new GridBagLayout()); responseTitle.setFont(new Font("Segoe UI",Font.BOLD,22)); responseTitle.setForeground(purple); GridBagConstraints rc=new GridBagConstraints();rc.gridx=0;rc.gridy=0;rc.weightx=1;rc.fill=GridBagConstraints.HORIZONTAL;rc.insets=new Insets(0,0,5,0);responseTop.add(responseTitle,rc);rc.gridy++;responseTop.add(status,rc); progress.setIndeterminate(false); progress.setVisible(false); rc.gridy++;responseTop.add(progress,rc); right.add(responseTop,BorderLayout.NORTH);
        result.setEditable(false); result.setMargin(new Insets(12,12,12,12)); result.setFont(new Font("Segoe UI",Font.PLAIN,15)); result.setBackground(new Color(250,248,253)); responseScroll=new JScrollPane(result); responseScroll.setBorder(BorderFactory.createEmptyBorder()); right.add(responseScroll,BorderLayout.CENTER); styleScrollBar(responseScroll);
        JPanel actions=transparent(new FlowLayout(FlowLayout.RIGHT)); style(copy,Theme.GREEN); style(regenerate,purple); actions.add(regenerate); actions.add(copy); style(saveRecipe,Theme.BLUE); saveRecipe.setEnabled(false); cooked.setEnabled(false); activePlan=null; actions.add(saveRecipe); style(cooked,Theme.DARK_GREEN); cooked.setEnabled(false); actions.add(cooked); cooked.addActionListener(e->confirmCooked()); right.add(actions,BorderLayout.SOUTH); add(right,BorderLayout.CENTER);
        feature.addActionListener(e->{updateControls();clearResponse();refresh();}); mode.addActionListener(e->{clearResponse();refresh();}); audience.addActionListener(e->clearResponse());
        saveRecipe.addActionListener(e->chooseRecipeFormat()); regenerate.addActionListener(e->generate()); generate.addActionListener(e->generate()); copy.addActionListener(e->{try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(copyText),null);}catch(Exception ex){JOptionPane.showMessageDialog(this,"Could not copy response.");}});
        servings.addChangeListener(e->clearResponse());meal.addActionListener(e->clearResponse());cuisine.addActionListener(e->clearResponse());pantry.addActionListener(e->clearResponse());
        request.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void removeUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void changedUpdate(javax.swing.event.DocumentEvent e){clearResponse();}});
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
    private void modernCombo(JComboBox<String> c){
        c.setFont(Theme.BODY_FONT);c.setForeground(Theme.TEXT);c.setBackground(new Color(248,245,252));c.setOpaque(false);c.setPreferredSize(new Dimension(220,38));
        c.setBorder(BorderFactory.createEmptyBorder(2,9,2,5));
        c.setUI(new javax.swing.plaf.basic.BasicComboBoxUI(){
            @Override public void paint(Graphics g,JComponent comp){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(new Color(248,245,252));p.fillRoundRect(0,0,comp.getWidth()-1,comp.getHeight()-1,14,14);p.setColor(new Color(224,212,239));p.drawRoundRect(0,0,comp.getWidth()-1,comp.getHeight()-1,14,14);p.dispose();super.paint(g,comp);}
            @Override public void paintCurrentValueBackground(Graphics g,Rectangle bounds,boolean focus){}
            @Override protected JButton createArrowButton(){JButton b=new JButton("▾");b.setForeground(purple);b.setFont(new Font("Segoe UI",Font.BOLD,16));b.setBorderPainted(false);b.setContentAreaFilled(false);b.setFocusPainted(false);return b;}
        });
    }
    private void style(JButton b,Color c){b.setUI(new javax.swing.plaf.basic.BasicButtonUI(){@Override public void paint(Graphics g,JComponent comp){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(!b.isEnabled()?new Color(170,170,170):b.getModel().isPressed()?c.darker():c);p.fillRoundRect(0,0,b.getWidth(),b.getHeight(),20,20);p.dispose();super.paint(g,comp);}});b.setContentAreaFilled(false);b.setBorderPainted(false);b.setOpaque(false);b.setForeground(Color.WHITE);b.setFont(Theme.BUTTON_FONT);b.setFocusPainted(false);b.setPreferredSize(new Dimension(160,42));}
    private FoodItem[] snapshot(){FoodItem[] items=new FoodItem[inventory.getCount()];for(int i=0;i<items.length;i++){FoodItem f=inventory.getFoodAt(i);items[i]=new FoodItem(f.getName(),f.getQuantity(),f.getExpiryDate());}return items;}
    private RecipeFeature.Mode selectedMode(){return RecipeFeature.Mode.values()[mode.getSelectedIndex()];}
    public boolean isIdle(){return generate.isEnabled();}
    public void resetResponse(){clearResponse();copyText="";}
    private void clearResponse(){saveRecipe.setEnabled(false); cooked.setEnabled(false); activePlan=null;responseScroll.setViewportView(result);status.setText("Ready - response source shown after generation");status.setForeground(purple);result.setText("Click Generate to receive suggestions.\n\nOnline responses are labelled ILMU online. Offline rules are not GenAI.");copy.setEnabled(false);regenerate.setEnabled(false);}
    private void updateControls(){int f=feature.getSelectedIndex();saveRecipe.setVisible(f==0); cooked.setVisible(f==0);boolean idle=generate.isEnabled();preferencesPanel.setVisible(f==0);for(JComponent c:new JComponent[]{servings,minus,plus,meal,cuisine,pantry,request})c.setEnabled(idle&&f==0);audience.setVisible(f==2);audienceLabel.setVisible(f==2);useAll.setVisible(f==0);useAll.setEnabled(idle&&f==0);mode.setVisible(f==0);modeLabel.setVisible(f==0);audience.setEnabled(idle&&f==2);mode.setEnabled(idle&&f==0);generate.setText(new String[]{"Generate Recipe","Generate Advice","Generate Message"}[f]);responseTitle.setText(new String[]{"Generated Recipe","Personalised Waste Advice","Community Sharing Message"}[f]);sectionTitle.setText(new String[]{"Available ingredients","Waste summary - 7 days","Available surplus food"}[f]);Color[] bg={Theme.LIGHT_GREEN,Theme.LIGHT_ORANGE,Theme.LIGHT_BLUE};Color[] fg={Theme.GREEN,new Color(160,105,0),Theme.BLUE};for(int i=0;i<3;i++){tabs[i].setEnabled(idle);tabs[i].setBackground(bg[i]);tabs[i].setForeground(fg[i]);tabs[i].setBorder(BorderFactory.createEmptyBorder(8,12,8,12));}revalidate();repaint();}
    private void tile(String title,String detail,Color bg,Color fg){RoundedPanel p=panel(bg);p.setLayout(new BorderLayout(0,4));p.setBorder(BorderFactory.createEmptyBorder(9,12,12,12));p.add(label(title,14,fg),BorderLayout.NORTH);JTextArea text=area();text.setText(detail);text.setMargin(new Insets(0,0,0,0));text.setOpaque(false);text.setRows(2);p.add(text,BorderLayout.CENTER);p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));ingredients.add(p);ingredients.add(Box.createVerticalStrut(7));}
    public void refresh(){ingredients.removeAll();int f=feature.getSelectedIndex();if(f==1){try{waste.WasteTracker t=waste.snapshotWaste();long used=0,lost=0;double cost=0;java.time.LocalDate today=java.time.LocalDate.now();for(int i=0;i<t.getCount();i++){waste.UsageRecord r=t.getRecord(i);java.time.LocalDate d=java.time.LocalDate.parse(r.getDate());if(d.isBefore(today.minusDays(6))||d.isAfter(today))continue;if(r instanceof waste.WastedRecord){lost+=r.getQuantity();cost+=((waste.WastedRecord)r).getPrice()*r.getQuantity();}else used+=r.getQuantity();}tile("Food consumed",used+" units",Theme.LIGHT_GREEN,Theme.GREEN);tile("Food wasted",lost+" units",Theme.LIGHT_RED,Theme.RED);tile("Estimated loss",String.format("RM %.2f",cost),Theme.LIGHT_ORANGE,new Color(160,105,0));}catch(Exception e){tile("Waste summary unavailable","Check waste records.",Theme.LIGHT_RED,Theme.RED);}}else{FoodItem[] selected=RecipeFeature.eligibleLots(snapshot(),f==2?RecipeFeature.Mode.SOON:selectedMode());int count=0;for(FoodItem item:selected){if(f==2&&count>=3)break;boolean soon="Expiring Soon".equals(item.getStatus());tile(item.getName(),item.getQuantity()+" units | "+item.getDaysUntilExpiry()+" day(s) left\n"+item.getStatus(),soon?Theme.LIGHT_ORANGE:Theme.LIGHT_GREEN,soon?new Color(160,105,0):Theme.GREEN);count++;}if(count==0)tile("No eligible ingredients","Add in-date food to your inventory.",Theme.LIGHT_BLUE,Theme.BLUE);}ingredients.revalidate();ingredients.repaint();}
    private void generate(){
        saveRecipe.setEnabled(false); cooked.setEnabled(false); activePlan=null;
        refresh(); responseScroll.setViewportView(result); final AIFeature task;
        try {switch(feature.getSelectedIndex()){case 1:task=new WasteAdviceFeature(waste.snapshotWaste());break;case 2:ShareMessageFeature share=new ShareMessageFeature(snapshot());share.setAudience(audience.getSelectedIndex()+1);task=share;break;default:servings.commitEdit();task=new RecipeFeature(snapshot(),selectedMode(),new RecipePreferences((Integer)servings.getValue(),(String)meal.getSelectedItem(),(String)cuisine.getSelectedItem(),RecipePreferences.Pantry.values()[pantry.getSelectedIndex()],request.getText()),useAll.isSelected());}}
        catch(Exception ex){status.setText("Cannot prepare data");result.setText(ex.getMessage());return;}
        generate.setEnabled(false);feature.setEnabled(false);audience.setEnabled(false);mode.setEnabled(false);copy.setEnabled(false);regenerate.setEnabled(false);updateControls();progress.setVisible(true);progress.setIndeterminate(true);status.setForeground(purple);status.setText("Generating... please wait");result.setText("Preparing response...");
        new SwingWorker<String,Void>() {
            protected String doInBackground() throws Exception { return task.run(); }
            protected void done() {
                try {
                    String text=get();
                    status.setText(text.split("\\n",2)[0]);
                    status.setForeground(text.startsWith("ILMU online")?Theme.GREEN:new Color(160,105,0));
                    if(task instanceof RecipeFeature && text.startsWith("ILMU online")) {
                        try {
                            RecipePlan plan=((RecipeFeature)task).parsePlan(text.substring(text.indexOf('\n')+1));
                            showPlan(plan); activePlan=plan; cooked.setEnabled(true);
                            copy.setEnabled(true); saveRecipe.setEnabled(true);
                        } catch(RuntimeException invalid) {
                            System.err.println("Recipe validation: "+invalid.getMessage());
                            showRecipeError();
                        }
                    } else {
                        formatResponse(text); copyText=result.getText(); copy.setEnabled(true);
                    }
                } catch(Exception ex) {
                    status.setText("Generation failed");
                    if(task instanceof RecipeFeature) showRecipeError();
                    else result.setText("Unable to generate a response. Please try again.");
                } finally {
                    regenerate.setEnabled(true); progress.setIndeterminate(false);progress.setVisible(false);
                    result.setCaretPosition(0);generate.setEnabled(true);feature.setEnabled(true);updateControls();
                }
            }
        }.execute();
    }

    private void confirmCooked() {
        if(activePlan==null || !cooked.isEnabled()) return;
        RecipePlan plan=activePlan;
        JPanel rows=new JPanel(); rows.setLayout(new BoxLayout(rows,BoxLayout.Y_AXIS));
        java.util.List<JSpinner> inputs=new ArrayList<>();
        java.util.List<FoodItem> batches=new ArrayList<>();
        for(RecipePlan.Usage u:plan.usage){
            FoodItem f=inventory.searchFood(u.food.getName(),u.food.getExpiryDate());
            if(f==null || f.getQuantity()<u.used || "Expired".equals(f.getStatus())){
                JOptionPane.showMessageDialog(this,"Stock changed or expired. Please regenerate the recipe."); return;
            }
            batches.add(f);
            JPanel row=new JPanel(new BorderLayout(12,5));
            row.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
            JLabel label=new JLabel(f.getName()+" | Expires: "+f.getExpiryDate()+" | Available: "+f.getQuantity());
            JSpinner input=new JSpinner(new SpinnerNumberModel(u.used,0,f.getQuantity(),1));
            inputs.add(input); row.add(label,BorderLayout.CENTER); row.add(input,BorderLayout.EAST); rows.add(row);
        }
        JPanel dialog=new JPanel(new BorderLayout(0,10));
        dialog.add(new JLabel("Confirm actual stock units consumed (not grams or cups)."),BorderLayout.NORTH);
        JScrollPane scroll=new JScrollPane(rows); scroll.setPreferredSize(new Dimension(560,Math.min(350,Math.max(90,rows.getPreferredSize().height+12))));
        dialog.add(scroll,BorderLayout.CENTER);
        if(JOptionPane.showConfirmDialog(this,dialog,"Confirm Ingredients Used",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{
            int[] amounts=new int[inputs.size()];
            for(int i=0;i<amounts.length;i++){inputs.get(i).commitEdit(); amounts[i]=(Integer)inputs.get(i).getValue();}
            waste.recordCooked(batches.toArray(new FoodItem[0]),amounts);
            activePlan=null; cooked.setEnabled(false); refresh();
            status.setText("Recipe cooked | Inventory updated");
            JOptionPane.showMessageDialog(this,"Consumption recorded and inventory updated.");
        }catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Cannot record consumption",JOptionPane.WARNING_MESSAGE);}
    }

    private void showRecipeError() {
        saveRecipe.setEnabled(false); cooked.setEnabled(false); activePlan=null;
        copyText=""; copy.setEnabled(false);
        status.setText("Recipe not verified - please regenerate");
        status.setForeground(new Color(160,105,0));
        JPanel stack=new JPanel();stack.setBackground(new Color(250,248,253));
        stack.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        recipeCard(stack,"Let's try another recipe","We couldn't verify all the ingredients in this suggestion. Click Regenerate to try again.\n\nYour inventory has not been changed.",Theme.LIGHT_ORANGE,new Color(160,105,0));
        stack.add(Box.createVerticalGlue());responseScroll.setViewportView(stack);
    }

    private JPanel recipeCard(JPanel parent,String heading,String detail,Color bg,Color fg){
        RoundedPanel card=panel(bg);card.setLayout(new BorderLayout(0,5));card.add(label("<html>"+safe(heading)+"</html>",18,fg),BorderLayout.NORTH);
        JTextArea body=area();body.setText(detail);body.setOpaque(false);body.setMargin(new Insets(0,0,0,0));card.add(body,BorderLayout.CENTER);card.setAlignmentX(Component.LEFT_ALIGNMENT);parent.add(card);parent.add(Box.createVerticalStrut(9));return card;
    }
    private String safe(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
    private void ingredientListCard(JPanel stack,String heading,java.util.List<String> items,String empty,String note,Color bg,Color fg,StringBuilder plain){
        RoundedPanel card=panel(bg);card.setLayout(new BorderLayout(0,8));
        card.add(label(heading,18,fg),BorderLayout.NORTH);
        JPanel rows=transparent(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();c.gridy=0;c.insets=new Insets(3,0,3,0);c.anchor=GridBagConstraints.WEST;
        plain.append("\n").append(heading).append(":\n");
        if(items.isEmpty()){
            JTextArea message=area();message.setOpaque(false);message.setForeground(fg);message.setText(empty);c.gridx=0;c.gridwidth=2;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;rows.add(message,c);plain.append(empty).append("\n");
        }else{
            for(String item:items){String[] parts=item.split(",",2);String name=parts[0].trim(),amount=parts.length>1?parts[1].trim():"";
                JLabel left=new JLabel(name),right=new JLabel(amount);left.setFont(Theme.BODY_FONT);right.setFont(Theme.BODY_FONT);left.setForeground(Theme.TEXT);right.setForeground(Theme.TEXT);
                c.gridx=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.WEST;rows.add(left,c);
                c.gridx=1;c.weightx=0;c.fill=GridBagConstraints.NONE;c.anchor=GridBagConstraints.EAST;rows.add(right,c);c.gridy++;plain.append(name).append(": ").append(amount).append("\n");
            }
            JTextArea hint=area();hint.setOpaque(false);hint.setFont(new Font("Segoe UI",Font.PLAIN,12));hint.setText(note);c.gridx=0;c.gridwidth=2;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.WEST;rows.add(hint,c);plain.append(note).append("\n");
        }
        card.add(rows,BorderLayout.CENTER);card.setAlignmentX(Component.LEFT_ALIGNMENT);card.setMaximumSize(new Dimension(Integer.MAX_VALUE,card.getPreferredSize().height));stack.add(card);stack.add(Box.createVerticalStrut(9));
    }
    private void showPlan(RecipePlan p){
        JPanel cards=new JPanel(new GridBagLayout());cards.setBackground(new Color(250,248,253));
        JPanel stack=new JPanel(){@Override public Dimension getPreferredSize(){Dimension d=super.getPreferredSize();d.width=Math.max(100,responseScroll.getViewport().getWidth()-20);return d;}};stack.setOpaque(false);stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        StringBuilder plain=new StringBuilder(p.title+"\n"+p.description+"\n"+p.minutes+" min | "+p.servings+(p.servings==1?" serving":" servings")+" | "+p.difficulty+"\n");
        recipeCard(stack,p.title,p.description+"\n\n"+p.minutes+" min   |   "+p.servings+(p.servings==1?" serving":" servings")+"   |   "+p.difficulty,new Color(237,228,250),purple);
        long priority=0;for(RecipePlan.Usage u:p.usage)if("Expiring Soon".equals(u.food.getStatus()))priority+=u.used;
        int total=p.allIngredients.size(), used=p.usage.size();
        JPanel overview=transparent(new GridLayout(1,3,8,0));
        String[] titles={"Ingredients used","Expiring units used","Ingredients not used"};
        String[] values={used+" / "+total,Long.toString(priority),Integer.toString(total-used)};
        Color[] backgrounds={Theme.LIGHT_GREEN,Theme.LIGHT_ORANGE,Theme.LIGHT_BLUE};
        Color[] colors={Theme.GREEN,new Color(160,105,0),Theme.BLUE};
        for(int k=0;k<3;k++){RoundedPanel stat=panel(backgrounds[k]);stat.setLayout(new BorderLayout(0,5));stat.add(label(values[k],24,colors[k]),BorderLayout.NORTH);stat.add(label("<html>"+titles[k]+"</html>",13,colors[k]),BorderLayout.CENTER);overview.add(stat);}
        overview.setAlignmentX(Component.LEFT_ALIGNMENT);stack.add(overview);stack.add(Box.createVerticalStrut(9));
        String summary="This recipe uses "+used+" of "+total+" eligible inventory entries. Cooking amounts are shown below; stock has not changed.";
        recipeCard(stack,"Recipe overview",summary,Theme.LIGHT_BLUE,Theme.BLUE);plain.append("\n").append(summary);
        StringBuilder unused=new StringBuilder();
        java.util.List<String> inventoryRows=new ArrayList<>();
        java.util.Set<String> listed=new java.util.HashSet<>();
        for(RecipePlan.Usage u:p.allIngredients){
            String name=u.food.getName();
            String key=name.trim().toLowerCase(java.util.Locale.ROOT);
            if(u.used>0 && listed.add(key)){
                String amount=p.amounts.get(key);
                if(amount==null){long units=0;for(RecipePlan.Usage x:p.usage)if(x.food.getName().trim().equalsIgnoreCase(name.trim()))units+=x.used;amount=units+" unit(s)";}
                inventoryRows.add(name+", "+amount);
            }
            if(u.used==0 && "Expiring Soon".equals(u.food.getStatus())){if(unused.length()>0)unused.append(", ");unused.append(name);}
        }
        ingredientListCard(stack,"From Your Inventory",inventoryRows,"No inventory ingredients required.","Check package sizes before cooking.",Theme.LIGHT_ORANGE,new Color(160,105,0),plain);
        ingredientListCard(stack,"Seasonings & Condiments",p.pantry,"No additional seasonings needed for this recipe.","Check availability before cooking.",Theme.LIGHT_BLUE,Theme.BLUE,plain);
        ingredientListCard(stack,"Extra Groceries",p.extra,"No extra groceries needed for this recipe.","Check before buying.",new Color(237,228,250),purple,plain);
        if(unused.length()>0){String reminder="Still expiring soon: "+unused+". Consider these for your next meal, before their expiry date if safely stored.";recipeCard(stack,"Food-saving reminder",reminder,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append("\n").append(reminder);}
        int i=0;for(String step:p.steps){recipeCard(stack,"Step "+(++i),step,Color.WHITE,purple);plain.append("\n").append(i).append(". ").append(step);}
        recipeCard(stack,"Food-saving tip",p.tip,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append("\nTip: ").append(p.tip);copyText=plain.toString();
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.NORTH;c.insets=new Insets(8,8,8,8);cards.add(stack,c);c.gridy=1;c.weighty=1;cards.add(Box.createGlue(),c);responseScroll.setViewportView(cards);responseScroll.getViewport().setViewPosition(new Point(0,0));
    }
    private void chooseRecipeFormat() {
        if (!saveRecipe.isEnabled() || copyText.trim().isEmpty()) return;
        Object[] options = {"PNG image", "PDF document", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, "Choose your preferred file format.",
                "Save Recipe", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[1]);
        if (choice == 0) saveRecipeImage();
        if (choice == 1) saveRecipePdf();
    }

    // Capture the actual recipe cards, not the plain clipboard text.
    private java.awt.image.BufferedImage captureRecipeCards() throws java.io.IOException {
        Component view = responseScroll.getViewport().getView();
        if (!(view instanceof JPanel) || !saveRecipe.isEnabled())
            throw new java.io.IOException("Generate a verified recipe first.");
        int w = view.getWidth(), h = view.getHeight();
        if (w <= 0 || h <= 0 || h > 30000 || (long)w*h > 40000000L)
            throw new java.io.IOException("Recipe size is not suitable for export.");
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(view.getBackground()); g.fillRect(0,0,w,h);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            view.printAll(g);
        } finally { g.dispose(); }
        return image;
    }

    private void saveRecipePdf() {
        try {
            final java.awt.image.BufferedImage image = captureRecipeCards();
            java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
            job.setJobName("ExpiryHero-Recipe");
            java.awt.print.PageFormat page = job.defaultPage();
            java.awt.print.Paper paper = new java.awt.print.Paper();
            paper.setSize(595.28,841.89); paper.setImageableArea(36,36,523.28,769.89);
            page.setPaper(paper); page.setOrientation(java.awt.print.PageFormat.PORTRAIT);
            // Prefer page breaks between cards, rather than through text.
            final java.util.List<Integer> breaks = new ArrayList<>();
            Container view = (Container) responseScroll.getViewport().getView();
            if (view.getComponentCount()>0 && view.getComponent(0) instanceof Container) {
                Container stack = (Container)view.getComponent(0);
                for(Component child:stack.getComponents()) {
                    int bottom=stack.getY()+child.getY()+child.getHeight();
                    if(bottom>0 && bottom<image.getHeight()) breaks.add(bottom);
                }
            }
            java.util.Collections.sort(breaks);
            job.setPrintable((graphics,pf,index)->{
                double scale=Math.min(1.0,pf.getImageableWidth()/image.getWidth());
                int capacity=Math.max(1,(int)Math.floor((pf.getImageableHeight()-20)/scale));
                int start=0,end=0;
                for(int i=0;i<=index;i++) {
                    if(start>=image.getHeight()) return java.awt.print.Printable.NO_SUCH_PAGE;
                    int limit=Math.min(image.getHeight(),start+capacity); end=limit;
                    if(limit<image.getHeight()) {
                        int best=start;
                        for(int cut:breaks) if(cut>best && cut<=limit) best=cut;
                        if(best>start) end=best;
                    }
                    if(i<index) start=end;
                }
                Graphics2D g=(Graphics2D)graphics.create();
                try {
                    g.translate(pf.getImageableX(),pf.getImageableY());
                    g.setColor(Color.DARK_GRAY); g.setFont(new Font("Segoe UI",Font.PLAIN,9));
                    g.drawString("ExpiryHero AI | Recipe  -  Page "+(index+1),0,10);
                    g.translate(0,20); g.scale(scale,scale);
                    g.drawImage(image,0,0,image.getWidth(),end-start,0,start,image.getWidth(),end,null);
                } finally {g.dispose();}
                return java.awt.print.Printable.PAGE_EXISTS;
            },page);
            JOptionPane.showMessageDialog(this,"Select Microsoft Print to PDF, then click Print and choose a file name.");
            if(job.printDialog()) job.print();
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Could not save PDF: "+ex.getMessage(),"Save Recipe",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveRecipeImage() {
        if (!saveRecipe.isEnabled() || copyText.trim().isEmpty()) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save recipe as PNG");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG image", "png"));
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setSelectedFile(new java.io.File("ExpiryHero-Recipe.png"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".png"))
            file = new java.io.File(file.getPath()+".png");
        if (file.exists() && JOptionPane.showConfirmDialog(this,"Replace existing image?","Save recipe",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try {
            if (!javax.imageio.ImageIO.write(captureRecipeCards(),"png",file))
                throw new java.io.IOException("PNG writer unavailable.");
            JOptionPane.showMessageDialog(this,"Recipe image saved successfully.");
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Could not save recipe: "+ex.getMessage(),"Save Recipe",JOptionPane.ERROR_MESSAGE);
        }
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
    private void styleScrollBar(JScrollPane scrollPane) {

    JScrollBar bar = scrollPane.getVerticalScrollBar();

    bar.setPreferredSize(new Dimension(8, 0));
    bar.setUnitIncrement(16);
    bar.setOpaque(false);

    bar.setUI(new BasicScrollBarUI() {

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

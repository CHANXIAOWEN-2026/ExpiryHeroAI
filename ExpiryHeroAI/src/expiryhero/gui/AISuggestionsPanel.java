package expiryhero.gui;
import expiryhero.model.*;
import expiryheroai.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

import expiryheroai.RecipeArrays.*;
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
    private FoodItem[] donationOffer;
    private final Rows<JButton> donationActions=new Rows<>();
    private final JButton cooked = new JButton("Mark as Cooked");
    private final JButton saveRecipe = new JButton("Save Recipe");
    private final JPanel ingredients = new JPanel();
    private final Pairs<String,Integer> shareAmounts=new Pairs<>();
    private final Rows<JComponent> shareControls=new Rows<>();
    private final JCheckBox shareSafe=new JCheckBox("I checked condition and storage history");
    private String shareKey(FoodItem f){return foodKey(f)+"|"+f.getExpiryDate();}
    private FoodItem[] sharingLots(){return RecipeFeature.eligibleLots(snapshot(),RecipeFeature.Mode.LANGUAGE,AIInterfaceLanguage.languageCode());}
    private static FoodItem[] foodArray(Rows<FoodItem> rows){FoodItem[] result=new FoodItem[rows.size()];for(int i=0;i<result.length;i++)result[i]=rows.get(i);return result;}
    private FoodItem[] selectedSharing(){Rows<FoodItem> out=new Rows<>();for(FoodItem f:sharingLots()){int n=shareAmounts.getOrDefault(shareKey(f),0);if(n>0&&n<=f.getQuantity())out.add(new FoodItem(f.getName(),n,f.getExpiryDate()));}return foodArray(out);}
    private void sharingTile(FoodItem f){String key=shareKey(f);boolean soon="Expiring Soon".equals(f.getStatus());RoundedPanel p=panel(soon?Theme.LIGHT_ORANGE:Theme.LIGHT_GREEN);p.setLayout(new BorderLayout(4,4));p.setBorder(BorderFactory.createEmptyBorder(9,12,12,12));JCheckBox check=new JCheckBox(f.getName(),shareAmounts.containsKey(key));check.setOpaque(false);check.setFont(Theme.displayFont(f.getName(),Font.PLAIN,14));JSpinner qty=new JSpinner(new SpinnerNumberModel(Math.min(f.getQuantity(),shareAmounts.getOrDefault(key,1)),1,f.getQuantity(),1));JFormattedTextField quantityField=((JSpinner.DefaultEditor)qty.getEditor()).getTextField();quantityField.setEditable(true);quantityField.setFocusLostBehavior(JFormattedTextField.PERSIST);check.setEnabled(generate.isEnabled());qty.setEnabled(check.isSelected()&&generate.isEnabled());check.addActionListener(e->{if(check.isSelected())shareAmounts.put(key,(Integer)qty.getValue());else shareAmounts.remove(key);qty.setEnabled(check.isSelected());shareSafe.setSelected(false);clearResponse();});qty.addChangeListener(e->{if(check.isSelected()){shareAmounts.put(key,(Integer)qty.getValue());shareSafe.setSelected(false);clearResponse();}});p.add(check,BorderLayout.NORTH);p.add(label(InventoryLanguage.pick(f.getQuantity()+" available",f.getQuantity()+" tersedia","可用 "+f.getQuantity(),f.getQuantity()+" கிடைக்கும்")+" | "+f.getExpiryDate(),12,Theme.TEXT),BorderLayout.CENTER);JPanel row=transparent(new BorderLayout(8,0));row.add(label("Quantity to share",12,Theme.TEXT),BorderLayout.CENTER);row.add(qty,BorderLayout.EAST);p.add(row,BorderLayout.SOUTH);p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,110));ingredients.add(p);ingredients.add(Box.createVerticalStrut(7));shareControls.add(check);shareControls.add(qty);}

    private final JButton[] tabs = new JButton[3];
    private final JLabel responseTitle = new JLabel(), sectionTitle = new JLabel();
    private final JLabel modeLabel = new JLabel("Recipe ingredient selection"), audienceLabel = new JLabel("Sharing audience");
    private final JProgressBar progress = new JProgressBar();
    private final JButton regenerate = new JButton("Regenerate");
    private final JLabel status = new JLabel("Ready - online or offline fallback");
    private final JComboBox<String> feature = new JComboBox<>(new String[]{"Recipe Generator", "Waste Advice", "Community Food Sharing"});
    private final JLabel locationLabel=new JLabel("State / Federal territory"), districtLabel=new JLabel("City / District (optional)");
    private final JComboBox<String> location=new JComboBox<>(new String[]{"Select location","Kuala Lumpur","Selangor","Putrajaya","Johor","Kedah","Kelantan","Melaka","Negeri Sembilan","Pahang","Penang","Perak","Perlis","Sabah","Sarawak","Terengganu","Labuan"});
    private final JTextField district=new JTextField();
    private boolean organisationAudience(){return audience.getSelectedIndex()==4;}
    private void syncSharingLocation(){boolean show=feature.getSelectedIndex()==2&&organisationAudience();for(JComponent c:new JComponent[]{locationLabel,location,districtLabel,district}){c.setVisible(show);c.setEnabled(show&&generate.isEnabled());}}
    private final JComboBox<String> audience = new JComboBox<>(new String[]{"Family", "Friends", "Roommates", "Community Group", "Food Banks & Charity"});
    private final JComboBox<String> mode = new JComboBox<>(new String[]{"All available ingredients", "Expiring soon only", "Fresh ingredients only", "Match selected language"});
    private final JButton minus = new JButton("-"), plus = new JButton("+");
    private JTextArea pantryHint;
    private String[] pantryHints;
    private final JSpinner servings = new JSpinner(new SpinnerNumberModel(1,1,20,1));
    private final JComboBox<String> meal = new JComboBox<>(new String[]{"Any meal","Breakfast","Brunch","Lunch","Tea time","Dinner","Supper","Snacks","Dessert","Small treats","Drinks","Other"});
    private final JComboBox<String> cuisine = new JComboBox<>(new String[]{"Any cuisine","Malaysian","Chinese","Malay","Indian","Western","Japanese","Korean","Thai","Italian","Vietnamese","Fusion","Other"});
    private final JComboBox<String> pantry = new JComboBox<>(
    new String[]{
        "Use available ingredients only",
        "Include basic seasonings",
        "Allow additional ingredients to purchase",
        "Let AI decide the best combination",
        "Selected ingredients only"
    }
);
    private final JComboBox<String> budget=new JComboBox<>(new String[]{"RM 0 - No purchases","RM 0 - RM 5","RM 0 - RM 10","RM 0 - RM 20","RM 0 - RM 30","RM 0 - RM 50","No budget restriction"});
    private final Unique<String> preferred=new Unique<>();
    private final Rows<JComponent> preferredControls=new Rows<>();
    private int purchaseBudget=2;
    private boolean syncingBudget;
    private java.math.BigDecimal selectedBudget(){int i=budget.getSelectedIndex();return i==6?null:java.math.BigDecimal.valueOf(new int[]{0,5,10,20,30,50}[i]);}
    private void syncBudget(){syncingBudget=true;try{budget.setSelectedIndex((pantry.getSelectedIndex()<2||pantry.getSelectedIndex()==4)?0:purchaseBudget);budget.setEnabled(generate.isEnabled()&&feature.getSelectedIndex()==0&&pantry.getSelectedIndex()>=2&&pantry.getSelectedIndex()!=4);}finally{syncingBudget=false;}}
    private String foodKey(FoodItem f){return f.getName().trim().toLowerCase(java.util.Locale.ROOT);}
    private final JCheckBox useAll = new JCheckBox("Try to use every available ingredient", true);
    private final JTextArea request = new JTextArea(3,18);
    private final JPanel preferencesPanel = new JPanel(new GridBagLayout());
    private final JComboBox<String> wastePeriod = new JComboBox<>(new String[]{"Last 7 days", "Last 14 days", "Last 30 days", "All time"});
    private final JComboBox<String> wasteLanguage = new JComboBox<>(new String[]{"Match selected language","All available ingredients"});
    private final JLabel wastePeriodLabel=label("Analysis period",13,Theme.TEXT), wasteLanguageLabel=label("Ingredient selection",13,Theme.TEXT);
    private String wasteFilter(){return wasteLanguage.getSelectedIndex()==0?AIInterfaceLanguage.languageCode():null;}
    private final JCheckBox patterns = new JCheckBox("Analyse waste patterns", true), includeStock = new JCheckBox("Include current inventory", true), money = new JCheckBox("Money-saving strategies", true), compare = new JCheckBox("Compare previous period", true);
    private final JTextArea wasteRequest = new JTextArea(3, 16);
    private final JPanel wasteOptions = new JPanel(new GridBagLayout());
    private int wasteDays(){return new int[]{7,14,30,0}[wastePeriod.getSelectedIndex()];}
    private void setupWasteOptions(){
        wasteOptions.setOpaque(false); GridBagConstraints c=new GridBagConstraints(); c.gridx=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.insets=new Insets(3,0,3,0);
        for(JCheckBox b:new JCheckBox[]{patterns,includeStock,money,compare}){b.setOpaque(false);b.setFont(Theme.BODY_FONT);b.addActionListener(e->clearResponse());}
        wasteRequest.setLineWrap(true);wasteRequest.setWrapStyleWord(true);wasteRequest.setFont(new Font(Font.DIALOG,Font.PLAIN,14));
        JScrollPane scroll=new JScrollPane(wasteRequest);scroll.setPreferredSize(new Dimension(200,70));styleScrollBar(scroll);
        for(JComponent x:new JComponent[]{label("Analysis preferences",16,purple),patterns,includeStock,money,compare,label("Additional requests (optional)",13,Theme.TEXT),scroll}){c.gridy++;wasteOptions.add(x,c);}
        wasteRequest.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void removeUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void changedUpdate(javax.swing.event.DocumentEvent e){clearResponse();}});
    }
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
        JPanel controls=transparent(new GridBagLayout()); GridBagConstraints gc=new GridBagConstraints(); gc.gridx=0; gc.weightx=1; gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(0,0,7,0); for(JComponent c:new JComponent[]{preferencesPanel,modeLabel,mode,useAll,audienceLabel,audience,locationLabel,location,districtLabel,district,wastePeriodLabel,wastePeriod,wasteLanguageLabel,wasteLanguage,sectionTitle}){gc.gridy++;controls.add(c,gc);}
        mode.setFont(Theme.BODY_FONT); audience.setFont(Theme.BODY_FONT); for(JComboBox<?> c:new JComboBox<?>[]{mode,audience}){c.setBackground(Color.WHITE);c.setPreferredSize(new Dimension(220,36));} sectionTitle.setFont(Theme.HEADING_FONT); sectionTitle.setForeground(Theme.DARK_GREEN);
        useAll.setOpaque(false);useAll.setFont(new Font("Segoe UI",Font.PLAIN,12));useAll.setForeground(purple);useAll.setToolTipText("Combine all eligible ingredients when suitable, without using all stock.");useAll.addActionListener(e->clearResponse());
        pantry.setSelectedIndex(1); request.setLineWrap(true);request.setWrapStyleWord(true);request.setFont(new Font(Font.DIALOG,Font.PLAIN,14));
        preferencesPanel.setOpaque(false); GridBagConstraints pc=new GridBagConstraints();pc.gridx=0;pc.gridy=0;pc.weightx=1;pc.fill=GridBagConstraints.HORIZONTAL;pc.insets=new Insets(0,0,8,0);
        JLabel heading=label("Recipe Preferences",19,purple); heading.setBorder(BorderFactory.createEmptyBorder(4,0,8,0)); preferencesPanel.add(heading,pc);
        JPanel servingRow=transparent(new BorderLayout(8,0)); style(minus,purple);style(plus,purple);
        minus.setPreferredSize(new Dimension(42,36));plus.setPreferredSize(new Dimension(42,36));
        minus.setMargin(new Insets(0, 0, 0, 0));
        plus.setMargin(new Insets(0, 0, 0, 0));
        minus.setFont(new Font("Segoe UI", Font.BOLD, 22));
        plus.setFont(new Font("Segoe UI", Font.BOLD, 22));
        minus.addActionListener(e->{int n=(Integer)servings.getValue();if(n>1)servings.setValue(n-1);});plus.addActionListener(e->{int n=(Integer)servings.getValue();if(n<20)servings.setValue(n+1);});
        JLabel count=label("1",16,purple);count.setHorizontalAlignment(SwingConstants.CENTER);servings.addChangeListener(e->{int n=(Integer)servings.getValue();count.setText(Integer.toString(n));});
        servingRow.add(minus,BorderLayout.WEST);servingRow.add(count,BorderLayout.CENTER);servingRow.add(plus,BorderLayout.EAST);
        modernCombo(meal); modernCombo(cuisine); modernCombo(pantry); modernCombo(mode); modernCombo(audience); modernCombo(location);
        district.setFont(Theme.BODY_FONT);district.setPreferredSize(new Dimension(180,36));district.setMinimumSize(new Dimension(40,36));district.setBackground(new Color(248,245,252));district.setBorder(BorderFactory.createLineBorder(new Color(224,212,239)));
        request.setBackground(new Color(248,245,252));request.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));JScrollPane requestScroll=new JScrollPane(request);requestScroll.setBorder(BorderFactory.createLineBorder(new Color(224,212,239)));requestScroll.setPreferredSize(new Dimension(200,78));requestScroll.setMinimumSize(new Dimension(60,78)); styleScrollBar(requestScroll);
        String[] labels={"Number of servings","Meal type","Preferred cuisine","Cooking Availability","Additional Shopping Budget","Special requests (optional)"};
        JComponent[] fields={servingRow,meal,cuisine,pantry,budget,requestScroll};
        pantryHint = new JTextArea(
        "Allow salt, sugar, oil, sauces and common spices."
    );

    pantryHint.setEditable(false);
    pantryHint.setFocusable(false);
    pantryHint.setOpaque(false);
    pantryHint.setMargin(new Insets(6, 0, 4, 0));
    pantryHint.setColumns(1);
    pantryHint.setLineWrap(true);
    pantryHint.setWrapStyleWord(true);
    pantryHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    pantryHint.setForeground(new Color(117, 101, 139));

    pantryHints = new String[] {
        "Use only ingredients from your selected inventory.",
        "Allow salt, sugar, oil, sauces and common spices.",
        "Allow other ingredients that you may need to buy.",
        "Let AI choose a suitable combination and minimise purchases.",
        "Use only checked inventory foods and basic seasonings. If none are checked, AI chooses from inventory."
    };

    pantry.addActionListener(e -> {
        refreshPantryHint();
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
        modernCombo(budget); syncBudget();
        budget.addActionListener(e->{if(!syncingBudget){purchaseBudget=budget.getSelectedIndex();clearResponse();}});
        pantry.addActionListener(e->syncBudget());
        JPanel leftContent=new WidthTrackingPanel(); leftContent.setOpaque(false);leftContent.add(controls,BorderLayout.NORTH); ingredients.setLayout(new BoxLayout(ingredients,BoxLayout.Y_AXIS)); ingredients.setBackground(Color.WHITE);
        leftContent.add(ingredients,BorderLayout.CENTER); modernCombo(wastePeriod); modernCombo(wasteLanguage); setupWasteOptions(); wasteLanguage.addActionListener(e->{clearResponse();refresh();}); wastePeriod.addActionListener(e->{updateControls();clearResponse();refresh();}); JScrollPane leftScroll=new JScrollPane(leftContent);leftScroll.setBorder(BorderFactory.createEmptyBorder());leftScroll.getViewport().setBackground(Color.WHITE);leftScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);leftScroll.getVerticalScrollBar().setUnitIncrement(16);leftScroll.getVerticalScrollBar().setPreferredSize(new Dimension(9,0));left.add(leftScroll,BorderLayout.CENTER); styleScrollBar(leftScroll);
        leftScroll.setViewportBorder(
            BorderFactory.createEmptyBorder(0, 0, 0, 12)
        );
        leftScroll.setBackground(Color.WHITE);
        leftScroll.getViewport().setBackground(Color.WHITE);
        style(generate,purple); left.add(generate,BorderLayout.SOUTH); add(left,BorderLayout.WEST);
        RoundedPanel right=panel(Color.WHITE); right.setLayout(new BorderLayout(8,8)); JPanel responseTop=transparent(new GridBagLayout()); responseTitle.setFont(new Font("Segoe UI",Font.BOLD,22)); responseTitle.setForeground(purple); GridBagConstraints rc=new GridBagConstraints();rc.gridx=0;rc.gridy=0;rc.weightx=1;rc.fill=GridBagConstraints.HORIZONTAL;rc.insets=new Insets(0,0,5,0);responseTop.add(responseTitle,rc);rc.gridy++;responseTop.add(status,rc); progress.setIndeterminate(false); progress.setVisible(false); rc.gridy++;responseTop.add(progress,rc); right.add(responseTop,BorderLayout.NORTH);
        result.setEditable(false); result.setMargin(new Insets(12,12,12,12)); result.setFont(new Font("Segoe UI",Font.PLAIN,15)); result.setBackground(new Color(250,248,253)); responseScroll=new JScrollPane(result); responseScroll.setBorder(BorderFactory.createEmptyBorder()); right.add(responseScroll,BorderLayout.CENTER); styleScrollBar(responseScroll);
        JPanel actions=transparent(new FlowLayout(FlowLayout.RIGHT)); style(copy,Theme.GREEN); style(regenerate,purple); actions.add(regenerate); actions.add(copy); style(saveRecipe,Theme.BLUE); saveRecipe.setEnabled(false); cooked.setEnabled(false); activePlan=null; actions.add(saveRecipe); style(cooked,Theme.DARK_GREEN); cooked.setEnabled(false); actions.add(cooked); cooked.addActionListener(e->confirmCooked()); right.add(actions,BorderLayout.SOUTH); add(right,BorderLayout.CENTER);
        feature.addActionListener(e->{updateControls();clearResponse();refresh();}); mode.addActionListener(e->{clearResponse();refresh();}); audience.addActionListener(e->{updateControls();clearResponse();revalidate();repaint();}); location.addActionListener(e->clearResponse()); district.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void removeUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void changedUpdate(javax.swing.event.DocumentEvent e){clearResponse();}});
        saveRecipe.addActionListener(e->chooseRecipeFormat()); regenerate.addActionListener(e->generate()); generate.addActionListener(e->generate()); copy.addActionListener(e->{try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(copyText),null);}catch(Exception ex){JOptionPane.showMessageDialog(this,"Could not copy response.");}});
        servings.addChangeListener(e->clearResponse());meal.addActionListener(e->clearResponse());cuisine.addActionListener(e->clearResponse());pantry.addActionListener(e->clearResponse());
        request.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void removeUpdate(javax.swing.event.DocumentEvent e){clearResponse();}public void changedUpdate(javax.swing.event.DocumentEvent e){clearResponse();}});
        updateControls(); clearResponse();
        refresh();
    }
    // Track the viewport width even when a child has a larger preferred width.
    private static class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel(){super(new BorderLayout(0,8));}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 16;}
        public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(16,r.height-16);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return false;}
    }
    private void styleAlertAction(JButton b){
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI(){
            @Override public void paint(Graphics g,JComponent c){
                Graphics2D p=(Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(!b.isEnabled()?new Color(235,235,235):b.getModel().isPressed()?new Color(235,207,133):new Color(255,235,179));
                p.fillRoundRect(0,0,b.getWidth()-1,b.getHeight()-1,12,12);
                p.setColor(new Color(235,207,133));p.drawRoundRect(0,0,b.getWidth()-1,b.getHeight()-1,12,12);p.dispose();super.paint(g,c);
            }
        });
        b.setFont(new Font("Segoe UI",Font.BOLD,12));b.setForeground(new Color(135,80,10));
        b.setOpaque(false);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(5,8,5,8));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(100,32));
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
    private JLabel label(String s,int size,Color c){JLabel l=new JLabel(s);l.setFont(Theme.displayFont(s,Font.BOLD,size));l.setForeground(c);return l;}
    private JTextArea area(){JTextArea t=new JTextArea();t.setEditable(false);t.setLineWrap(true);t.setWrapStyleWord(true);t.setFont(Theme.BODY_FONT);t.setMargin(new Insets(12,12,12,12));return t;}
    private JPanel transparent(LayoutManager l){JPanel p=new JPanel(l);p.setOpaque(false);return p;}
    private void modernCombo(JComboBox<String> c){
        c.setRenderer(new DefaultListCellRenderer(){@Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){JLabel l=(JLabel)super.getListCellRendererComponent(list,value,index,selected,focus);l.setText(AIInterfaceLanguage.text(value==null?"":value.toString()));InventoryLanguage.font(l,l.getText());return l;}});c.setFont(Theme.BODY_FONT);c.setForeground(Theme.TEXT);c.setBackground(new Color(248,245,252));c.setOpaque(false);c.setPreferredSize(new Dimension(220,38));c.setMinimumSize(new Dimension(60,38));
        c.setBorder(BorderFactory.createEmptyBorder(2,9,2,5));
        c.setUI(new javax.swing.plaf.basic.BasicComboBoxUI(){
            @Override public void paint(Graphics g,JComponent comp){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(new Color(248,245,252));p.fillRoundRect(0,0,comp.getWidth()-1,comp.getHeight()-1,14,14);p.setColor(new Color(224,212,239));p.drawRoundRect(0,0,comp.getWidth()-1,comp.getHeight()-1,14,14);p.dispose();super.paint(g,comp);}
            @Override public void paintCurrentValueBackground(Graphics g,Rectangle bounds,boolean focus){}
            @Override public void paintCurrentValue(Graphics g,Rectangle bounds,boolean focus){
                javax.swing.ListCellRenderer<Object> renderer=(javax.swing.ListCellRenderer<Object>)comboBox.getRenderer();
                Component cell=renderer.getListCellRendererComponent(listBox,comboBox.getSelectedItem(),-1,false,false);
                if(cell instanceof JLabel){JLabel l=(JLabel)cell;l.setFont(Theme.displayFont(l.getText(),Font.PLAIN,14));l.setOpaque(false);l.setForeground(comboBox.isEnabled()?Theme.TEXT:Color.GRAY);}
                currentValuePane.paintComponent(g,cell,comboBox,bounds.x,bounds.y,bounds.width,bounds.height,true);
            }
            @Override protected JButton createArrowButton(){JButton b=new JButton("▾");b.setForeground(purple);b.setFont(new Font("Segoe UI",Font.BOLD,16));b.setBorderPainted(false);b.setContentAreaFilled(false);b.setFocusPainted(false);return b;}
        });
    }
    private void style(JButton b,Color c){b.setUI(new javax.swing.plaf.basic.BasicButtonUI(){@Override public void paint(Graphics g,JComponent comp){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(!b.isEnabled()?new Color(170,170,170):b.getModel().isPressed()?c.darker():c);p.fillRoundRect(0,0,b.getWidth(),b.getHeight(),20,20);p.dispose();super.paint(g,comp);}});b.setContentAreaFilled(false);b.setBorderPainted(false);b.setOpaque(false);b.setForeground(Color.WHITE);b.setFont(Theme.displayFont(b.getText(), Theme.BUTTON_FONT.getStyle(), Theme.BUTTON_FONT.getSize()));b.setFocusPainted(false);b.setPreferredSize(new Dimension(160,42));}
    private FoodItem[] snapshot(){FoodItem[] items=new FoodItem[inventory.getCount()];for(int i=0;i<items.length;i++){FoodItem f=inventory.getFoodAt(i);items[i]=new FoodItem(f.getName(),f.getQuantity(),f.getExpiryDate());}return items;}
    private RecipeFeature.Mode selectedMode(){return RecipeFeature.Mode.values()[mode.getSelectedIndex()];}
    public boolean isIdle(){return generate.isEnabled();}
    public void resetResponse(){clearResponse();copyText="";}
    private void clearResponse(){donationOffer=null; donationActions.clear();saveRecipe.setEnabled(false); cooked.setEnabled(false); activePlan=null;responseScroll.setViewportView(result);status.setText("Ready - response source shown after generation");status.setForeground(purple);result.setText("Click Generate to receive suggestions.\n\nOnline responses are labelled ILMU online. Offline rules are not GenAI.");copy.setEnabled(false);regenerate.setEnabled(false);}
    private void updateControls(){int f=feature.getSelectedIndex();saveRecipe.setVisible(f!=2||organisationAudience());saveRecipe.setText(f==0?"Save Recipe":"Save Response"); cooked.setVisible(f==0);boolean idle=generate.isEnabled();preferencesPanel.setVisible(f==0);wastePeriod.setVisible(f==1);wastePeriodLabel.setVisible(f==1);wasteLanguageLabel.setVisible(f==1);wasteLanguage.setVisible(f==1);wasteLanguage.setEnabled(idle&&f==1);wastePeriod.setEnabled(idle&&f==1);for(JComponent c:new JComponent[]{patterns,includeStock,money,wasteRequest})c.setEnabled(idle&&f==1);compare.setEnabled(idle&&f==1&&wasteDays()!=0);for(JComponent c:new JComponent[]{servings,minus,plus,meal,cuisine,pantry,request})c.setEnabled(idle&&f==0);audience.setVisible(f==2);audienceLabel.setVisible(f==2);useAll.setVisible(false);useAll.setEnabled(idle&&f==0);mode.setVisible(f==0);modeLabel.setVisible(f==0);audience.setEnabled(idle&&f==2);syncSharingLocation();mode.setEnabled(idle&&f==0);generate.setText(new String[]{"Generate Recipe","Generate Personalised Advice",organisationAudience()?"Find Donation Centres":"Generate Message"}[f]);responseTitle.setText(new String[]{"Generated Recipe","Personalised Waste Advice",organisationAudience()?"Donation Centre Recommendations":"Community Sharing Message"}[f]);syncBudget();for(JComponent c:preferredControls)c.setEnabled(idle&&f==0);for(JComponent c:shareControls){if(c instanceof JSpinner){JPanel row=(JPanel)c.getParent();JPanel tile=(JPanel)row.getParent();JCheckBox check=(JCheckBox)((BorderLayout)tile.getLayout()).getLayoutComponent(BorderLayout.NORTH);c.setEnabled(idle&&f==2&&check.isSelected());}else c.setEnabled(idle&&f==2);}sectionTitle.setText(new String[]{"Preferred Ingredients",AIInterfaceLanguage.text("Waste summary - ")+AIInterfaceLanguage.text(String.valueOf(wastePeriod.getSelectedItem())),"Select food to share"}[f]);Color[] bg={Theme.LIGHT_GREEN,Theme.LIGHT_ORANGE,Theme.LIGHT_BLUE};Color[] fg={Theme.GREEN,new Color(160,105,0),Theme.BLUE};for(int i=0;i<3;i++){tabs[i].setEnabled(idle);tabs[i].setBackground(bg[i]);tabs[i].setForeground(fg[i]);tabs[i].setBorder(BorderFactory.createEmptyBorder(8,12,8,12));}refreshLanguage();}
    private void tile(String title,String detail,Color bg,Color fg){RoundedPanel p=panel(bg);p.setLayout(new BorderLayout(0,4));p.setBorder(BorderFactory.createEmptyBorder(9,12,12,12));p.add(label(title,14,fg),BorderLayout.NORTH);JTextArea text=area();text.setText(detail);text.setMargin(new Insets(0,0,0,0));text.setOpaque(false);text.setRows(2);p.add(text,BorderLayout.CENTER);p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));ingredients.add(p);ingredients.add(Box.createVerticalStrut(7));}
    private void refreshPantryHint(){if(pantryHint==null||pantryHints==null)return;String v=AIInterfaceLanguage.text(pantryHints[pantry.getSelectedIndex()]);pantryHint.setText(v);pantryHint.setFont(Theme.displayFont(v,Font.PLAIN,12));}
    private String lastIngredientLanguage;
    public void refreshLanguage(){String current=AIInterfaceLanguage.languageCode();boolean changed=!current.equals(lastIngredientLanguage);lastIngredientLanguage=current;if(changed && generate.isEnabled()){shareAmounts.clear();shareSafe.setSelected(false);clearResponse();refresh();return;}AIInterfaceLanguage.apply(this);if(feature.getSelectedIndex()==1){sectionTitle.setText(AIInterfaceLanguage.text("Waste summary - ")+AIInterfaceLanguage.text(String.valueOf(wastePeriod.getSelectedItem())));InventoryLanguage.font(sectionTitle,sectionTitle.getText());}refreshPantryHint();for(JComboBox<?> c:new JComboBox<?>[]{meal,cuisine,pantry,mode,audience,location,budget,wastePeriod,wasteLanguage}){String v=AIInterfaceLanguage.text(String.valueOf(c.getSelectedItem()));c.setFont(Theme.displayFont(v,Font.PLAIN,14));c.revalidate();c.repaint();}revalidate();repaint();}
    public void refresh(){ingredients.removeAll();preferredControls.clear();shareControls.clear();int f=feature.getSelectedIndex();if(f==1){try{java.time.LocalDate today=java.time.LocalDate.now();WasteAnalysis a=WasteAnalysis.analyse(waste.snapshotWaste(),wasteDays()==0?null:today.minusDays(wasteDays()-1L),today,wasteFilter());
        JPanel grid=transparent(new GridLayout(2,2,7,7));grid.setAlignmentX(Component.LEFT_ALIGNMENT);grid.setMaximumSize(new Dimension(Integer.MAX_VALUE,150));
        String[] titles={"Food consumed","Food wasted","Waste rate","Estimated loss"};String[] values={a.used+AIInterfaceLanguage.text(" units"),a.wasted+AIInterfaceLanguage.text(" units"),String.format(java.util.Locale.ROOT,"%.1f%%",a.rate()),"RM "+a.loss.setScale(2,java.math.RoundingMode.HALF_UP)};
        Color[] bg={Theme.LIGHT_GREEN,Theme.LIGHT_RED,Theme.LIGHT_BLUE,Theme.LIGHT_ORANGE};Color[] fg={Theme.GREEN,Theme.RED,Theme.BLUE,new Color(160,105,0)};
        for(int i=0;i<4;i++){RoundedPanel card=panel(bg[i]);card.setLayout(new GridLayout(2,1));card.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));card.add(label(AIInterfaceLanguage.text(titles[i]),12,fg[i]));card.add(label(values[i],16,fg[i]));grid.add(card);}ingredients.add(grid);ingredients.add(Box.createVerticalStrut(10));
        }catch(Exception e){tile("Waste summary unavailable","Check waste records.",Theme.LIGHT_RED,Theme.RED);}wasteOptions.setAlignmentX(Component.LEFT_ALIGNMENT);wasteOptions.setMaximumSize(new Dimension(Integer.MAX_VALUE,wasteOptions.getPreferredSize().height));ingredients.add(wasteOptions);ingredients.add(Box.createVerticalGlue());}else if(f==2){FoodItem[] lots=sharingLots();Unique<String> keys=new Unique<>();for(FoodItem item:lots){String k=shareKey(item);keys.add(k);if(shareAmounts.getOrDefault(k,0)>item.getQuantity()){shareAmounts.remove(k);shareSafe.setSelected(false);}}for(String k:shareAmounts.keySet())if(!keys.contains(k)){shareAmounts.remove(k);shareSafe.setSelected(false); }for(FoodItem item:lots)sharingTile(item);if(lots.length==0)tile("No eligible food","Add in-date food to your inventory.",Theme.LIGHT_BLUE,Theme.BLUE);shareSafe.setEnabled(generate.isEnabled());shareSafe.setOpaque(false);shareSafe.setFont(Theme.BODY_FONT);shareSafe.setText("<html>I checked food condition and storage history.</html>");shareSafe.setAlignmentX(Component.LEFT_ALIGNMENT);ingredients.add(shareSafe);shareControls.add(shareSafe);}else{FoodItem[] selected=RecipeFeature.eligibleLots(snapshot(),selectedMode(),AIInterfaceLanguage.languageCode());int count=0;if(f==0){Unique<String> eligible=new Unique<>();for(FoodItem item:selected)eligible.add(foodKey(item));preferred.retainAll(eligible);JPanel actions=transparent(new GridLayout(1,2,6,0));JButton all=new JButton("Select All"),none=new JButton("Clear All");styleAlertAction(all);styleAlertAction(none);actions.add(all);actions.add(none);actions.setAlignmentX(Component.LEFT_ALIGNMENT);actions.setMaximumSize(new Dimension(Integer.MAX_VALUE,32));ingredients.add(actions);preferredControls.add(all);preferredControls.add(none);all.addActionListener(e->{preferred.addAll(eligible);clearResponse();refresh();});none.addActionListener(e->{preferred.clear();clearResponse();refresh();});JLabel hint=label("<html>Select required foods, or leave empty for AI to choose.</html>",12,purple);hint.setAlignmentX(Component.LEFT_ALIGNMENT);ingredients.add(hint);}for(FoodItem item:selected){if(f==2&&count>=3)break;boolean soon="Expiring Soon".equals(item.getStatus());if(f==0)preferredTile(item,soon);else tile(item.getName(),item.getQuantity()+" units | "+item.getDaysUntilExpiry()+" day(s) left\n"+item.getStatus(),soon?Theme.LIGHT_ORANGE:Theme.LIGHT_GREEN,soon?new Color(160,105,0):Theme.GREEN);count++;}if(count==0)tile("No eligible ingredients","Add in-date food to your inventory.",Theme.LIGHT_BLUE,Theme.BLUE);}for(JComponent c:preferredControls)c.setEnabled(generate.isEnabled()&&f==0);ingredients.revalidate();ingredients.repaint();refreshLanguage();}
    private void preferredTile(FoodItem item,boolean soon){
        Color fg=soon?new Color(160,105,0):Theme.GREEN;RoundedPanel p=panel(soon?Theme.LIGHT_ORANGE:Theme.LIGHT_GREEN);p.setLayout(new BorderLayout(0,4));p.setBorder(BorderFactory.createEmptyBorder(9,12,12,12));
        String key=foodKey(item);JCheckBox check=new JCheckBox(item.getName(),preferred.contains(key));check.setOpaque(false);check.setFont(Theme.displayFont(item.getName(),Font.PLAIN,14));check.setForeground(fg);check.addActionListener(e->{if(check.isSelected())preferred.add(key);else preferred.remove(key);clearResponse();refresh();});preferredControls.add(check);p.add(check,BorderLayout.NORTH);
        JTextArea detail=area();detail.putClientProperty("ai.stock",item);detail.setText(AIInterfaceLanguage.stockDetail(item.getQuantity(),item.getDaysUntilExpiry(),item.getStatus()));InventoryLanguage.font(detail,detail.getText());detail.setOpaque(false);detail.setMargin(new Insets(0,0,0,0));detail.setRows(3);p.add(detail,BorderLayout.CENTER);p.setAlignmentX(Component.LEFT_ALIGNMENT);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,Math.max(120,p.getPreferredSize().height+12)));ingredients.add(p);ingredients.add(Box.createVerticalStrut(7));
    }
    private void generate(){
        if(feature.getSelectedIndex()==2){
            try{for(JComponent c:shareControls)if(c instanceof JSpinner && c.isEnabled())((JSpinner)c).commitEdit();}
            catch(java.text.ParseException ex){JOptionPane.showMessageDialog(this,AIInterfaceLanguage.text("Enter a valid quantity within available stock."));return;}
        }
        donationOffer=null; donationActions.clear();
        saveRecipe.setEnabled(false); cooked.setEnabled(false); activePlan=null;
        refresh(); responseScroll.setViewportView(result); final AIFeature task;
        try {switch(feature.getSelectedIndex()){case 1:task=new WasteCoachFeature(waste.snapshotWaste(),wasteDays(),patterns.isSelected(),includeStock.isSelected()?snapshot():null,money.isSelected(),compare.isSelected(),wasteRequest.getText(),AIInterfaceLanguage.recipeLanguage(),wasteLanguage.getSelectedIndex()==0);break;case 2:if(!shareSafe.isSelected())throw new IllegalArgumentException("Confirm food condition and storage history first.");FoodItem[] offer=selectedSharing();if(offer.length==0)throw new IllegalArgumentException("Select at least one food and quantity to share.");ShareMessageFeature share=new ShareMessageFeature(offer,true,AIInterfaceLanguage.recipeLanguage());share.setAudience(audience.getSelectedIndex()+1);if(organisationAudience()){if(location.getSelectedIndex()==0)throw new IllegalArgumentException("Select a state or federal territory first.");donationOffer=offer;task=new DonationRecommendationFeature(offer,(String)location.getSelectedItem(),district.getText(),AIInterfaceLanguage.recipeLanguage());}else task=share;break;default:servings.commitEdit();task=new LocalizedRecipeFeature(snapshot(),selectedMode(),new RecipePreferences((Integer)servings.getValue(),(String)meal.getSelectedItem(),(String)cuisine.getSelectedItem(),RecipePreferences.Pantry.values()[pantry.getSelectedIndex()],request.getText(),selectedBudget(),preferred),false,AIInterfaceLanguage.recipeLanguage());}}
        catch(Exception ex){status.setText("Cannot prepare data");result.setText(AIInterfaceLanguage.text(ex.getMessage()));return;}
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
                    } else if(task instanceof DonationRecommendationFeature) {
                        showDonationCards((DonationRecommendationFeature)task,text);
                    } else if(task instanceof ShareMessageFeature) {
                        int newline=text.indexOf('\n');
                        String body=newline<0?text:text.substring(newline+1).trim();
                        formatResponse("\n"+body.replace("Ingredients available:","**Ingredients available:**"));
                        copyText=body; copy.setEnabled(true);
                    } else if(task instanceof WasteCoachFeature) {
                        showWasteCoach((WasteCoachFeature)task,text);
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

    private void openDonationUrl(String url){
        try{if(!DonationRecommendationFeature.safeUrl(url)||!Desktop.isDesktopSupported()||!Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))throw new IllegalStateException();Desktop.getDesktop().browse(java.net.URI.create(url));}
        catch(Exception ex){JOptionPane.showMessageDialog(this,AIInterfaceLanguage.text("Unable to open the link. Copy the contact details and open it manually."));}
    }
    private JButton donationButton(String name,Runnable action,boolean enabled){JButton b=new JButton(AIInterfaceLanguage.text(name));style(b,purple);b.setEnabled(enabled);b.addActionListener(e->action.run());return b;}
    private JTextArea donationText(String value, Font font, Color color, int inset){
        JTextArea t=new JTextArea(){@Override public Dimension getPreferredSize(){int w=Math.max(80,wasteWidth()-inset);setSize(w,Short.MAX_VALUE);Dimension d=super.getPreferredSize();return new Dimension(w,d.height);}};
        t.setText(value);t.setFont(font);InventoryLanguage.font(t,value);t.setForeground(color);t.setEditable(false);t.setLineWrap(true);t.setWrapStyleWord(true);t.setOpaque(false);t.setBorder(null);t.setMargin(new Insets(0,0,0,0));t.setAlignmentX(Component.LEFT_ALIGNMENT);return t;
    }
    private void showDonationCards(DonationRecommendationFeature task,String text){
        copyText=text;copy.setEnabled(true);
        if(task.centres().isEmpty()){donationOffer=null;formatResponse(text);return;}
        JPanel cards=new JPanel(new GridBagLayout());cards.setBackground(new Color(250,248,253));
        JPanel stack=new JPanel(){@Override public Dimension getPreferredSize(){Dimension d=super.getPreferredSize();d.width=Math.max(100,wasteWidth());return d;}};
        stack.setOpaque(false);stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        stack.add(donationText(AIInterfaceLanguage.text("AI-generated details linked to search results, not independently verified. Confirm acceptance and contact information before visiting."),Theme.BODY_FONT,Theme.TEXT,4));stack.add(Box.createVerticalStrut(10));
        for(DonationRecommendationFeature.Centre c:task.centres()){
            RoundedPanel card=panel(Theme.LIGHT_GREEN);card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(donationText(c.name,Theme.BODY_FONT.deriveFont(Font.BOLD,22f),Theme.DARK_GREEN,36));
            card.add(donationText(c.type,Theme.BODY_FONT,Theme.GREEN,36));card.add(Box.createVerticalStrut(10));
            card.add(donationText(AIInterfaceLanguage.text("Address: ")+c.address+"\n"+AIInterfaceLanguage.text("Phone: ")+c.phone+"\n"+AIInterfaceLanguage.text("Website: ")+c.website,Theme.BODY_FONT,Theme.TEXT,36));card.add(Box.createVerticalStrut(10));
            card.add(donationText(AIInterfaceLanguage.text("Donation policy"),Theme.BODY_FONT.deriveFont(Font.BOLD),Theme.DARK_GREEN,36));card.add(donationText(c.policy,Theme.BODY_FONT,Theme.TEXT,36));card.add(Box.createVerticalStrut(8));
            card.add(donationText(AIInterfaceLanguage.text("AI Donation Advice"),Theme.BODY_FONT.deriveFont(Font.BOLD),purple,36));card.add(donationText(c.advice,Theme.BODY_FONT,Theme.TEXT,36));card.add(Box.createVerticalStrut(8));
            card.add(donationText(AIInterfaceLanguage.text("Source: ")+c.source,Theme.BODY_FONT,Theme.TEXT,36));card.add(Box.createVerticalStrut(12));
            JPanel buttons=transparent(new GridLayout(2,2,6,6));buttons.setAlignmentX(Component.LEFT_ALIGNMENT);buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));
            buttons.add(donationButton("Visit Website",()->openDonationUrl(c.website),DonationRecommendationFeature.safeUrl(c.website)));
            buttons.add(donationButton("View Location",()->openDonationUrl("https://www.google.com/maps/search/?api=1&query="+java.net.URLEncoder.encode(c.name+" "+c.address,java.nio.charset.StandardCharsets.UTF_8)),!c.address.equals(DonationRecommendationFeature.UNKNOWN)));
            buttons.add(donationButton("Copy Contact",()->{try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(c.text()),null);}catch(Exception ex){JOptionPane.showMessageDialog(this,AIInterfaceLanguage.text("Clipboard unavailable."));}},true));
            buttons.add(donationButton("View Source",()->openDonationUrl(c.source),DonationRecommendationFeature.safeUrl(c.source)));card.add(buttons);card.add(Box.createVerticalStrut(8));
            JButton message=donationButton("Generate Donation Message",()->showDonationMessage(c),true);
            message.setAlignmentX(Component.LEFT_ALIGNMENT);message.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));donationActions.add(message);card.add(message);card.add(Box.createVerticalStrut(8));
            JButton donated=donationButton("Mark as Donated",()->confirmDonation(c.name),true);style(donated,Theme.GREEN);donated.setAlignmentX(Component.LEFT_ALIGNMENT);donated.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));donationActions.add(donated);card.add(donated);stack.add(card);stack.add(Box.createVerticalStrut(10));
        }
        GridBagConstraints gc=new GridBagConstraints();gc.gridx=0;gc.gridy=0;gc.weightx=1;gc.fill=GridBagConstraints.HORIZONTAL;gc.anchor=GridBagConstraints.NORTH;gc.insets=new Insets(8,8,8,8);cards.add(stack,gc);gc.gridy=1;gc.weighty=1;cards.add(Box.createGlue(),gc);
        responseScroll.setViewportView(cards);responseScroll.getViewport().setViewPosition(new Point(0,0));saveRecipe.setEnabled(true);
        responseScroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter(){@Override public void componentResized(java.awt.event.ComponentEvent e){if(responseScroll.getViewport().getView()!=cards){responseScroll.getViewport().removeComponentListener(this);return;}invalidateWasteTree(cards);cards.revalidate();cards.repaint();}});
    }
    private void showDonationMessage(DonationRecommendationFeature.Centre centre){
        if(donationOffer==null||!generate.isEnabled())return;
        final FoodItem[] offer=donationOffer;
        for(FoodItem item:offer){FoodItem current=inventory.searchFood(item.getName(),item.getExpiryDate());if(current==null||current.getQuantity()<item.getQuantity()||"Expired".equals(current.getStatus())){JOptionPane.showMessageDialog(this,AIInterfaceLanguage.text("Stock changed or expired. Search again."));return;}}
        final DonationMessageFeature task=new DonationMessageFeature(centre.name,centre.policy,offer,AIInterfaceLanguage.recipeLanguage());
        JDialog dialog=new JDialog(SwingUtilities.getWindowAncestor(this),AIInterfaceLanguage.text("Donation Message"),Dialog.ModalityType.APPLICATION_MODAL);
        JPanel body=new JPanel(new BorderLayout(10,10));body.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));body.setBackground(Color.WHITE);
        JLabel heading=label(AIInterfaceLanguage.text("Personalised Donation Message"),20,purple);body.add(heading,BorderLayout.NORTH);
        JTextArea draft=area();draft.setEditable(false);draft.setText(AIInterfaceLanguage.text("Generating donation enquiry..."));JScrollPane scroll=new JScrollPane(draft);styleScrollBar(scroll);body.add(scroll,BorderLayout.CENTER);
        JPanel bottom=transparent(new BorderLayout(6,6));JLabel source=label(AIInterfaceLanguage.text("Preparing message..."),12,Theme.GREEN);bottom.add(source,BorderLayout.NORTH);
        JPanel actions=transparent(new GridLayout(1,2,8,0));JButton copyMessage=new JButton(AIInterfaceLanguage.text("Copy Message")),close=new JButton(AIInterfaceLanguage.text("Close"));style(copyMessage,Theme.GREEN);style(close,purple);copyMessage.setEnabled(false);actions.add(copyMessage);actions.add(close);bottom.add(actions,BorderLayout.SOUTH);body.add(bottom,BorderLayout.SOUTH);
        copyMessage.addActionListener(e->{try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(draft.getText()),null);}catch(Exception ex){JOptionPane.showMessageDialog(dialog,AIInterfaceLanguage.text("Clipboard unavailable."));}});close.addActionListener(e->dialog.dispose());
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);AIInterfaceLanguage.apply(body);dialog.setContentPane(body);dialog.setSize(650,470);dialog.setLocationRelativeTo(this);
        new SwingWorker<DonationMessageFeature.Draft,Void>(){protected DonationMessageFeature.Draft doInBackground(){return task.generate();}protected void done(){if(!dialog.isDisplayable())return;try{DonationMessageFeature.Draft value=get();draft.setText(value.text);InventoryLanguage.font(draft,value.text);source.setText(value.source);InventoryLanguage.font(source,value.source);}catch(Exception ex){draft.setText(task.localDraft());source.setText(AIInterfaceLanguage.text("Offline template"));}draft.setCaretPosition(0);draft.setEditable(true);copyMessage.setEnabled(true);}}.execute();dialog.setVisible(true);
    }

    private void confirmDonation(String centre){
        if(donationOffer==null||!generate.isEnabled())return;
        FoodItem[] offer=donationOffer;FoodItem[] batches=new FoodItem[offer.length];JSpinner[] quantities=new JSpinner[offer.length];
        JPanel rows=new JPanel();rows.setLayout(new BoxLayout(rows,BoxLayout.Y_AXIS));
        for(int i=0;i<offer.length;i++){
            FoodItem f=inventory.searchFood(offer[i].getName(),offer[i].getExpiryDate());
            if(f==null||f.getQuantity()<offer[i].getQuantity()||"Expired".equals(f.getStatus())){JOptionPane.showMessageDialog(this,AIInterfaceLanguage.text("Stock changed or expired. Search again."));return;}
            batches[i]=f;quantities[i]=new JSpinner(new SpinnerNumberModel(offer[i].getQuantity(),0,offer[i].getQuantity(),1));
            JPanel row=new JPanel(new BorderLayout(8,4));row.add(new JLabel(f.getName()+" | "+f.getExpiryDate()),BorderLayout.CENTER);row.add(quantities[i],BorderLayout.EAST);rows.add(row);
        }
        JPanel dialog=new JPanel(new BorderLayout(0,8));dialog.add(new JLabel(AIInterfaceLanguage.text("Confirm actual units already donated to ")+centre),BorderLayout.NORTH);JScrollPane scroll=new JScrollPane(rows);scroll.setPreferredSize(new Dimension(480,Math.min(300,Math.max(80,rows.getPreferredSize().height+12))));dialog.add(scroll,BorderLayout.CENTER);dialog.add(new JLabel(AIInterfaceLanguage.text("Records as USED and deducts inventory. Confirm only after donation.")),BorderLayout.SOUTH);
        AIInterfaceLanguage.apply(dialog);if(JOptionPane.showConfirmDialog(this,dialog,AIInterfaceLanguage.text("Confirm Donation"),JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{int[] amounts=new int[offer.length];for(int i=0;i<amounts.length;i++){quantities[i].commitEdit();amounts[i]=(Integer)quantities[i].getValue();}waste.recordDonation(batches,amounts,centre);donationOffer=null;for(JButton button:donationActions)button.setEnabled(false);shareAmounts.clear();shareSafe.setSelected(false);refresh();status.setText(AIInterfaceLanguage.text("Donation recorded | Inventory updated"));JOptionPane.showMessageDialog(this,AIInterfaceLanguage.text("Donation recorded as USED in Waste Tracker."));}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),AIInterfaceLanguage.text("Cannot record donation"),JOptionPane.WARNING_MESSAGE);}
    }

    private void confirmCooked() {
        if(activePlan==null || !cooked.isEnabled()) return;
        RecipePlan plan=activePlan;
        JPanel rows=new JPanel(); rows.setLayout(new BoxLayout(rows,BoxLayout.Y_AXIS));
        Rows<JSpinner> inputs=new Rows<>();
        Rows<FoodItem> batches=new Rows<>();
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
            waste.recordCooked(foodArray(batches),amounts);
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
        JTextArea body=area();body.setText(detail);InventoryLanguage.font(body,detail);body.setOpaque(false);body.setMargin(new Insets(0,0,0,0));card.add(body,BorderLayout.CENTER);card.setAlignmentX(Component.LEFT_ALIGNMENT);parent.add(card);parent.add(Box.createVerticalStrut(9));return card;
    }
    private String safe(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
    private Rows<String> localizedRows(RecipePlan p,Rows<String> rows){Rows<String> result=new Rows<>();for(String row:rows){String[] parts=row.split(",",2);result.add(p.displayName(parts[0])+", "+parts[1].trim());}return result;}
    private String localizedAmount(String value){
        String[][] units={{"leaves|leaf","helai","片","இலை"},{"portions?","hidangan","份","பங்கு"},{"cloves?","ulas","瓣","பல்"},{"tablespoons?","sudu besar","汤匙","மேசைக்கரண்டி"},{"tbsp","sudu besar","汤匙","மேசைக்கரண்டி"},{"teaspoons?","sudu kecil","茶匙","தேக்கரண்டி"},{"tsp","sudu kecil","茶匙","தேக்கரண்டி"},{"packs?","pek","包","பொட்டலம்"},{"units?","unit","件","அலகுகள்"},{"pieces?","biji","个","துண்டுகள்"},{"cups?","cawan","杯","கோப்பை"},{"grams?|g","g","克","கிராம்"},{"ml","ml","毫升","மில்லிலிட்டர்"}};
        value=value.replace("Expiring Soon",InventoryLanguage.t("Expiring Soon")).replace("Fresh",InventoryLanguage.t("Fresh"));
        for(String[] u:units){String translated=InventoryLanguage.pick("",u[1],u[2],u[3]);if(!translated.isEmpty())value=value.replaceAll("(?i)\\b(?:"+u[0]+")\\b",java.util.regex.Matcher.quoteReplacement(translated));}return value;
    }
    private void ingredientListCard(JPanel stack,String heading,Rows<String> items,String empty,String note,Color bg,Color fg,StringBuilder plain){
        RoundedPanel card=panel(bg);card.setLayout(new BorderLayout(0,8));
        card.add(label(heading,18,fg),BorderLayout.NORTH);
        JPanel rows=transparent(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();c.gridy=0;c.insets=new Insets(3,0,3,0);c.anchor=GridBagConstraints.WEST;
        plain.append("\n").append(heading).append(":\n");
        if(items.isEmpty()){
            JTextArea message=area();message.setOpaque(false);message.setForeground(fg);message.setText(empty);InventoryLanguage.font(message,empty);c.gridx=0;c.gridwidth=2;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;rows.add(message,c);plain.append(empty).append("\n");
        }else{
            for(String item:items){String[] parts=item.split(",",2);String name=parts[0].trim(),amount=parts.length>1?localizedAmount(parts[1].trim()):"";
                JLabel left=new JLabel(name),right=new JLabel(amount);left.setFont(Theme.displayFont(name,Font.PLAIN,14));right.setFont(Theme.displayFont(amount,Font.PLAIN,14));left.setForeground(Theme.TEXT);right.setForeground(Theme.TEXT);
                c.gridx=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.WEST;rows.add(left,c);
                c.gridx=1;c.weightx=0;c.fill=GridBagConstraints.NONE;c.anchor=GridBagConstraints.EAST;rows.add(right,c);c.gridy++;plain.append(name).append(": ").append(amount).append("\n");
            }
            JTextArea hint=area();hint.setOpaque(false);hint.setFont(new Font("Segoe UI",Font.PLAIN,12));hint.setText(note);InventoryLanguage.font(hint,note);c.gridx=0;c.gridwidth=2;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.WEST;rows.add(hint,c);plain.append(note).append("\n");
        }
        card.add(rows,BorderLayout.CENTER);card.setAlignmentX(Component.LEFT_ALIGNMENT);card.setMaximumSize(new Dimension(Integer.MAX_VALUE,card.getPreferredSize().height));stack.add(card);stack.add(Box.createVerticalStrut(9));
    }
    private final class AdviceIcon implements Icon {
        private final String kind; AdviceIcon(String k){kind=k;}
        public int getIconWidth(){return 26;} public int getIconHeight(){return 26;}
        public void paintIcon(Component c,Graphics g,int x,int y){Graphics2D d=(Graphics2D)g.create();d.translate(x,y);d.setColor(purple);d.setStroke(new BasicStroke(1.8f));d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        switch(kind){case "SPARKLE":d.drawPolygon(new int[]{12,15,23,15,12,9,1,9},new int[]{1,9,12,15,23,15,12,9},8);break;case "FOOD":d.drawRoundRect(3,8,20,15,4,4);d.drawLine(3,13,23,13);d.drawLine(8,8,8,4);d.drawLine(18,8,18,4);d.drawLine(8,4,18,4);break;case "SHOP":d.drawLine(2,4,5,4);d.drawLine(5,4,9,17);d.drawLine(9,17,21,17);d.drawLine(21,17,24,7);d.drawLine(6,7,24,7);d.drawOval(9,20,3,3);d.drawOval(19,20,3,3);break;case "EXPIRY":d.drawRoundRect(3,5,20,18,4,4);d.drawLine(3,11,23,11);d.drawLine(8,2,8,8);d.drawLine(18,2,18,8);break;case "STORAGE":d.drawRoundRect(5,2,16,22,3,3);d.drawLine(5,10,21,10);d.drawLine(9,5,9,8);d.drawLine(9,13,9,17);break;case "MEALS":d.drawRoundRect(4,10,18,12,4,4);d.drawLine(2,10,24,10);d.drawLine(10,6,16,6);d.drawLine(13,6,13,10);break;case "MONEY":d.drawRoundRect(3,6,20,15,4,4);d.drawOval(10,9,6,8);break;default:d.drawRoundRect(5,4,16,20,3,3);d.drawLine(9,10,17,10);d.drawLine(9,15,17,15);d.drawLine(9,19,15,19);}
        d.dispose();}
    }
    // Width-aware layout for waste advice. Measure wrapped text before assigning row heights.
    private int wasteWidth(){return Math.max(120,responseScroll.getViewport().getWidth()-18);}
    private JTextArea wasteText(String value, Font font, Color color){
        JTextArea t=area();t.setText(value);t.setFont(Theme.displayFont(value,font.getStyle(),font.getSize()));t.setForeground(color);
        t.setOpaque(false);t.setBorder(null);t.setMargin(new Insets(0,0,0,0));return t;
    }
    private int wrappedHeight(JTextArea t,int width){
        t.setSize(Math.max(1,width),Short.MAX_VALUE);return t.getPreferredSize().height;
    }
    private JPanel wasteAdviceRow(WasteAdvicePlan.Tip tip){
        JTextArea title=wasteText(tip.title,new Font("Segoe UI",Font.BOLD,16),purple);
        JTextArea detail=wasteText(tip.detail,Theme.BODY_FONT,Theme.TEXT);
        RoundedPanel icon=panel(Color.WHITE);icon.setLayout(new BorderLayout());
        icon.add(new JLabel(new AdviceIcon(tip.category),SwingConstants.CENTER));
        JPanel row=new JPanel(null){
            private int textWidth(int width){return Math.max(1,width-64);}
            @Override public Dimension getPreferredSize(){int w=Math.max(80,wasteWidth()-32);int tw=textWidth(w);return new Dimension(w,Math.max(50,wrappedHeight(title,tw)+4+wrappedHeight(detail,tw)+4));}
            @Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,getPreferredSize().height);}
            @Override public void doLayout(){int tw=textWidth(getWidth());int th=wrappedHeight(title,tw);int dh=wrappedHeight(detail,tw);icon.setBounds(0,0,52,getHeight());title.setBounds(64,0,tw,th);detail.setBounds(64,th+4,tw,dh);icon.doLayout();}
        };row.setOpaque(false);row.add(icon);row.add(title);row.add(detail);row.setAlignmentX(Component.LEFT_ALIGNMENT);return row;
    }
    private void invalidateWasteTree(Component c){if(c instanceof Container)for(Component child:((Container)c).getComponents())invalidateWasteTree(child);c.invalidate();}
    private void showWasteCoach(WasteCoachFeature task,String text){
        JPanel cards=new JPanel(new GridBagLayout());cards.setBackground(new Color(250,248,253));
        JPanel stack=new JPanel(){@Override public Dimension getPreferredSize(){Dimension d=super.getPreferredSize();d.width=Math.max(100,responseScroll.getViewport().getWidth()-20);return d;}};
        stack.setOpaque(false);stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        Color lavender=new Color(237,228,250); WasteAnalysis a=task.current();
        String summary=AIInterfaceLanguage.text(task.period())+"\n"+AIInterfaceLanguage.text("Consumed: ")+a.used+AIInterfaceLanguage.text(" units")+"   |   "+AIInterfaceLanguage.text("Wasted: ")+a.wasted+AIInterfaceLanguage.text(" units")+"\n"+AIInterfaceLanguage.text("Recorded waste rate: ")+(a.records==0?AIInterfaceLanguage.text("No data"):String.format(java.util.Locale.ROOT,"%.1f%%",a.rate()));
        if(task.money())summary+="\n"+AIInterfaceLanguage.text("Recorded loss: RM ")+a.loss.setScale(2,java.math.RoundingMode.HALF_UP);
        if(a.records==0)summary+="\n"+AIInterfaceLanguage.text("No records in this period. Log food usage and waste.");
        else if(a.used==0)summary+="\n"+AIInterfaceLanguage.text("No consumption logged; this rate describes recorded quantities only.");
        StringBuilder plain=new StringBuilder(status.getText()+"\n"+summary+"\n");
        RoundedPanel overviewCard=panel(lavender); overviewCard.setLayout(new BorderLayout(0,8));
        overviewCard.add(label(AIInterfaceLanguage.text("Your Waste Summary"),18,purple),BorderLayout.NORTH);
        JPanel summaryBody=transparent(new BorderLayout(0,8)); summaryBody.add(label(AIInterfaceLanguage.text("Analysis period: ")+AIInterfaceLanguage.text(task.period()),13,purple),BorderLayout.NORTH);
        JPanel stats=transparent(new GridLayout(2,2,8,8));
        String most=a.wastedByFood.largestKey(AIInterfaceLanguage.text("None"));
        String[] names={AIInterfaceLanguage.text("Food consumed"),AIInterfaceLanguage.text("Food wasted"),AIInterfaceLanguage.text("Recorded waste rate"),task.patterns()?AIInterfaceLanguage.text("Most wasted food"):AIInterfaceLanguage.text("Recorded entries")};
        String[] vals={a.used+AIInterfaceLanguage.text(" units"),a.wasted+AIInterfaceLanguage.text(" units"),a.records==0?AIInterfaceLanguage.text("No data"):String.format(java.util.Locale.ROOT,"%.1f%%",a.rate()),task.patterns()?most:Integer.toString(a.records)};
        Color[] tones={Theme.GREEN,Theme.RED,Theme.RED,purple};
        for(int k=0;k<4;k++){RoundedPanel cell=panel(Color.WHITE);cell.setLayout(new BorderLayout(0,4));cell.add(label(names[k],12,purple),BorderLayout.NORTH);cell.add(label("<html>"+safe(vals[k])+"</html>",20,tones[k]),BorderLayout.CENTER);stats.add(cell);}
        summaryBody.add(stats,BorderLayout.CENTER);JTextArea summaryNote=area();summaryNote.setOpaque(false);summaryNote.setMargin(new Insets(0,0,0,0));summaryNote.setText(a.records==0?AIInterfaceLanguage.text("No records in this period. Log food usage and waste."):a.used==0?AIInterfaceLanguage.text("No food consumption has been logged. The recorded waste rate describes logged quantities only."):AIInterfaceLanguage.text("Based on recorded food consumption and waste."));InventoryLanguage.font(summaryNote,summaryNote.getText());summaryBody.add(summaryNote,BorderLayout.SOUTH);overviewCard.add(summaryBody,BorderLayout.CENTER);stack.add(overviewCard);stack.add(Box.createVerticalStrut(9));
        if(task.patterns()){
            StringBuilder pattern=new StringBuilder(AIInterfaceLanguage.text("Wasted by food: ")).append("\n");
            a.wastedByFood.forEach((name,value)->pattern.append(name).append(": ").append(value).append(AIInterfaceLanguage.text(" units")).append("\n"));
            pattern.append(AIInterfaceLanguage.text("Waste reasons: ")).append("\n");
            a.wastedByReason.forEach((reason,value)->{String translated=reason;switch(reason.toUpperCase(java.util.Locale.ROOT)){case "EXPIRED":translated=InventoryLanguage.t("Expired");break;case "SPOILED":translated=InventoryLanguage.t("Spoiled");break;case "LEFTOVER":translated=InventoryLanguage.t("Leftover");break;}pattern.append(translated).append(": ").append(value).append(AIInterfaceLanguage.text(" units")).append("\n");});
            String detail=pattern.toString().trim();
            recipeCard(stack,AIInterfaceLanguage.text("Waste Patterns"),detail,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append(detail).append("\n");
        }
        if(task.money()){
            StringBuilder loss=new StringBuilder();a.lossByFood.forEach((name,value)->loss.append(name).append(": RM ").append(value.setScale(2,java.math.RoundingMode.HALF_UP)).append("\n"));
            String detail=loss.length()==0?AIInterfaceLanguage.text("No recorded losses."):loss.toString();recipeCard(stack,AIInterfaceLanguage.text("Financial Loss Analysis"),detail,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append(detail).append("\n");
        }
        WasteAnalysis prev=task.previous();if(prev!=null){String detail=prev.records==0||a.records==0?AIInterfaceLanguage.text("Insufficient recorded data for comparison."):String.format(java.util.Locale.ROOT,AIInterfaceLanguage.text("Previous: %d wasted units (%.1f%%)\nCurrent: %d wasted units (%.1f%%)"),prev.wasted,prev.rate(),a.wasted,a.rate());recipeCard(stack,AIInterfaceLanguage.text("Previous Period Comparison"),detail,Theme.LIGHT_BLUE,Theme.BLUE);plain.append(detail).append("\n");}
        FoodItem[] stock=task.stock();if(stock!=null){
            JLabel inventoryHeading=label(AIInterfaceLanguage.text("Current Inventory Analysis"),18,Theme.DARK_GREEN);inventoryHeading.setAlignmentX(Component.LEFT_ALIGNMENT);stack.add(inventoryHeading);stack.add(Box.createVerticalStrut(8));
            java.util.Arrays.sort(stock,Comparator.comparing(FoodItem::getExpiryDate));int count=0;
            for(FoodItem f:stock)if(f.getQuantity()>0&&f.getDaysUntilExpiry()>=0){count++;boolean soon="Expiring Soon".equals(f.getStatus());Color tone=soon?new Color(160,105,0):Theme.GREEN;RoundedPanel item=panel(soon?Theme.LIGHT_ORANGE:Theme.LIGHT_GREEN);item.setLayout(new BorderLayout(10,0));JPanel left=transparent(new GridLayout(2,1));left.add(label("<html>"+safe(f.getName())+"</html>",16,Theme.TEXT));left.add(label(f.getQuantity()+AIInterfaceLanguage.text(" units available"),13,tone));item.add(new JLabel(new AdviceIcon("FOOD")),BorderLayout.WEST);item.add(left,BorderLayout.CENTER);JPanel right=transparent(new GridLayout(2,1));right.add(label(f.getDaysUntilExpiry()+AIInterfaceLanguage.text(" days left"),14,tone));right.add(label(soon?AIInterfaceLanguage.text("Use first"):AIInterfaceLanguage.text("Fresh"),12,tone));item.add(right,BorderLayout.EAST);stack.add(item);stack.add(Box.createVerticalStrut(8));plain.append(f.getName()).append(": ").append(f.getQuantity()).append(AIInterfaceLanguage.text(" units")).append(" | ").append(f.getDaysUntilExpiry()).append(AIInterfaceLanguage.text(" days left")).append("\n");}
            if(count==0)recipeCard(stack,AIInterfaceLanguage.text("Inventory"),InventoryLanguage.pick("No in-date inventory matching the selected language.","Tiada stok belum luput yang sepadan dengan bahasa pilihan.","没有符合所选语言的未过期库存。","தேர்ந்தெடுத்த மொழியில் காலாவதியாகாத உணவு இருப்பு இல்லை."),Theme.LIGHT_GREEN,Theme.GREEN);
        }
        try{
            String body=text.substring(text.indexOf('\n')+1);if(!text.startsWith("ILMU online")){int start=body.indexOf("TIP|");if(start>=0)body=body.substring(start);}
            WasteAdvicePlan plan;
            try{plan=WasteAdvicePlan.parse(body);}catch(IllegalArgumentException invalid){plan=task.fallbackPlan();status.setText(AIInterfaceLanguage.text("Local rules ")+"| "+AIInterfaceLanguage.text("AI response format could not be read"));status.setForeground(new Color(160,105,0));plain.replace(0,plain.indexOf("\n"),AIInterfaceLanguage.text("Local rules fallback (not GenAI)"));}
            RoundedPanel advice=new RoundedPanel(lavender,24){@Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,getPreferredSize().height);}};advice.setBorder(BorderFactory.createEmptyBorder(16,16,20,16));advice.setLayout(new BoxLayout(advice,BoxLayout.Y_AXIS));JPanel adviceHeading=transparent(new BorderLayout(6,0));adviceHeading.add(new JLabel(new AdviceIcon("SPARKLE")),BorderLayout.WEST);JLabel adviceTitle=label(AIInterfaceLanguage.text("AI Waste Advice"),18,purple);adviceTitle.setHorizontalAlignment(SwingConstants.LEFT);adviceHeading.add(adviceTitle,BorderLayout.CENTER);adviceHeading.setAlignmentX(Component.LEFT_ALIGNMENT);adviceHeading.setMaximumSize(new Dimension(Integer.MAX_VALUE,adviceHeading.getPreferredSize().height));advice.add(adviceHeading);advice.add(Box.createVerticalStrut(8));JTextArea intro=area();intro.setOpaque(false);intro.setMargin(new Insets(0,0,0,0));intro.setText(AIInterfaceLanguage.text("Based on your selected analysis, here are ways to reduce future waste."));InventoryLanguage.font(intro,intro.getText());intro.setAlignmentX(Component.LEFT_ALIGNMENT);advice.add(intro);
            for(WasteAdvicePlan.Tip tip:plan.tips){advice.add(Box.createVerticalStrut(12));advice.add(wasteAdviceRow(tip));plain.append(tip.title).append("\n").append(tip.detail).append("\n");}stack.add(advice);stack.add(Box.createVerticalStrut(9));
            String next=plan.next.isEmpty()?task.fallbackPlan().next:plan.next;recipeCard(stack,AIInterfaceLanguage.text("Your Next Action"),next,Theme.LIGHT_GREEN,Theme.GREEN);plain.append(AIInterfaceLanguage.text("Next action: ")).append(next);saveRecipe.setEnabled(true);
        }catch(IllegalArgumentException ex){String note="The response did not match the expected advice format. Please regenerate. Your recorded statistics are shown above.";recipeCard(stack,"Advice format unavailable",note,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append(note);status.setText("Advice format unavailable - regenerate");status.setForeground(new Color(160,105,0));}
        for(Component child:stack.getComponents())if(child instanceof JPanel){JPanel card=(JPanel)child;card.setAlignmentX(Component.LEFT_ALIGNMENT);if(card.getLayout() instanceof BoxLayout)continue;card.setMaximumSize(new Dimension(Integer.MAX_VALUE,card.getPreferredSize().height));}
        JLabel exportSource=label(status.getText(),13,status.getForeground());exportSource.setAlignmentX(Component.LEFT_ALIGNMENT);stack.add(exportSource,0);
        copyText=plain.toString();copy.setEnabled(true);
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.NORTH;c.insets=new Insets(8,8,8,8);cards.add(stack,c);c.gridy=1;c.weighty=1;cards.add(Box.createGlue(),c);responseScroll.setViewportView(cards);responseScroll.getViewport().setViewPosition(new Point(0,0));
        final java.awt.event.ComponentAdapter resize=new java.awt.event.ComponentAdapter(){@Override public void componentResized(java.awt.event.ComponentEvent e){if(responseScroll.getViewport().getView()!=cards){responseScroll.getViewport().removeComponentListener(this);return;}invalidateWasteTree(cards);cards.revalidate();cards.repaint();}};responseScroll.getViewport().addComponentListener(resize);
    }
    private void showPlan(RecipePlan p){
        JPanel cards=new JPanel(new GridBagLayout());cards.setBackground(new Color(250,248,253));
        JPanel stack=new JPanel(){@Override public Dimension getPreferredSize(){Dimension d=super.getPreferredSize();d.width=Math.max(100,responseScroll.getViewport().getWidth()-20);return d;}};stack.setOpaque(false);stack.setLayout(new BoxLayout(stack,BoxLayout.Y_AXIS));
        StringBuilder plain=new StringBuilder(p.title+"\n"+p.description+"\n"+p.minutes+" "+AIInterfaceLanguage.text("min")+" | "+p.servings+(" "+AIInterfaceLanguage.text(p.servings==1?"serving":"servings"))+" | "+AIInterfaceLanguage.text(p.difficulty)+"\n");
        recipeCard(stack,p.title,p.description+"\n\n"+p.minutes+" "+AIInterfaceLanguage.text("min")+"   |   "+p.servings+(" "+AIInterfaceLanguage.text(p.servings==1?"serving":"servings"))+"   |   "+AIInterfaceLanguage.text(p.difficulty),new Color(237,228,250),purple);
        long priority=0;for(RecipePlan.Usage u:p.usage)if("Expiring Soon".equals(u.food.getStatus()))priority+=u.used;
        int total=p.allIngredients.size(), used=p.usage.size();
        JPanel overview=transparent(new GridLayout(1,3,8,0));
        String[] titles={AIInterfaceLanguage.text("Ingredients used"),AIInterfaceLanguage.text("Expiring units used"),AIInterfaceLanguage.text("Ingredients not used")};
        String[] values={used+" / "+total,Long.toString(priority),Integer.toString(total-used)};
        Color[] backgrounds={Theme.LIGHT_GREEN,Theme.LIGHT_ORANGE,Theme.LIGHT_BLUE};
        Color[] colors={Theme.GREEN,new Color(160,105,0),Theme.BLUE};
        for(int k=0;k<3;k++){RoundedPanel stat=panel(backgrounds[k]);stat.setLayout(new BorderLayout(0,5));stat.add(label(values[k],24,colors[k]),BorderLayout.NORTH);stat.add(label("<html>"+titles[k]+"</html>",13,colors[k]),BorderLayout.CENTER);overview.add(stat);}
        overview.setAlignmentX(Component.LEFT_ALIGNMENT);stack.add(overview);stack.add(Box.createVerticalStrut(9));
        String summary=InventoryLanguage.pick("This recipe uses "+used+" of "+total+" eligible inventory entries. Cooking amounts are shown below; stock has not changed.","Resipi ini menggunakan "+used+" daripada "+total+" rekod inventori yang layak. Kuantiti memasak ditunjukkan di bawah; stok belum berubah.","此食谱使用 "+total+" 条可用库存记录中的 "+used+" 条。以下为烹饪用量，库存尚未扣除。","இந்த செய்முறை "+total+" தகுதியான இருப்புப் பதிவுகளில் "+used+" பதிவுகளைப் பயன்படுத்துகிறது. சமையல் அளவுகள் கீழே உள்ளன; இருப்பு மாறவில்லை.");
        recipeCard(stack,AIInterfaceLanguage.text("Recipe overview"),summary,Theme.LIGHT_BLUE,Theme.BLUE);plain.append("\n").append(summary);
        StringBuilder unused=new StringBuilder();
        Rows<String> inventoryRows=new Rows<>();
        Unique<String> listed=new Unique<>();
        for(RecipePlan.Usage u:p.allIngredients){
            String name=u.food.getName();
            String key=name.trim().toLowerCase(java.util.Locale.ROOT);
            if(u.used>0 && listed.add(key)){
                String amount=p.amounts.get(key);
                if(amount==null){long units=0;for(RecipePlan.Usage x:p.usage)if(x.food.getName().trim().equalsIgnoreCase(name.trim()))units+=x.used;amount=units+" unit(s)";}
                inventoryRows.add(p.displayName(name)+", "+localizedAmount(amount));
            }
            if(u.used==0 && "Expiring Soon".equals(u.food.getStatus())){if(unused.length()>0)unused.append(", ");unused.append(p.displayName(name));}
        }
        ingredientListCard(stack,AIInterfaceLanguage.text("From Your Inventory"),inventoryRows,AIInterfaceLanguage.text("No inventory ingredients required."),AIInterfaceLanguage.text("Check package sizes before cooking."),Theme.LIGHT_ORANGE,new Color(160,105,0),plain);
        ingredientListCard(stack,AIInterfaceLanguage.text("Seasonings & Condiments"),localizedRows(p,p.pantry),AIInterfaceLanguage.text("No additional seasonings needed for this recipe."),AIInterfaceLanguage.text("Check availability before cooking."),Theme.LIGHT_BLUE,Theme.BLUE,plain);
        Rows<String> pricedGroceries=new Rows<>();
        for(String item:p.extra){String key=item.split(",",2)[0].trim().toLowerCase(java.util.Locale.ROOT);pricedGroceries.add(localizedRows(p,RecipeArrays.row(item)).get(0)+" | RM "+p.prices.get(key).setScale(2).toPlainString());}
        ingredientListCard(stack,AIInterfaceLanguage.text("Extra Groceries"),pricedGroceries,AIInterfaceLanguage.text("No extra groceries needed for this recipe."),AIInterfaceLanguage.text("Check before buying."),new Color(237,228,250),purple,plain);
        String cost="RM "+p.additionalCost().setScale(2).toPlainString()+InventoryLanguage.pick(" (AI or local portion estimate; actual prices may vary. Assumed seasonings excluded.)"," (Anggaran AI atau anggaran hidangan tempatan; harga sebenar mungkin berbeza. Perasa yang diandaikan tersedia tidak termasuk.)","（AI 或本地用量估算，实际价格可能不同；不含假定已有的调味料。）"," (AI அல்லது உள்ளூர் அளவு மதிப்பீடு; உண்மை விலை மாறலாம். வீட்டில் இருப்பதாகக் கருதப்படும் சுவையூட்டிகள் சேர்க்கப்படவில்லை.)");
        recipeCard(stack,AIInterfaceLanguage.text("Estimated Additional Cost"),cost,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append("\n").append(AIInterfaceLanguage.text("Estimated Additional Cost")).append(": ").append(cost);
        if(unused.length()>0){String reminder=InventoryLanguage.pick("Still expiring soon: "+unused+". Consider these for your next meal, before their expiry date if safely stored.","Hampir luput: "+unused+". Pertimbangkan untuk hidangan seterusnya sebelum tarikh luput jika disimpan dengan selamat.","仍有临期食材："+unused+"。若储存得当且适合食用，请在有效期内优先安排使用。","விரைவில் காலாவதியாகும் பொருட்கள்: "+unused+". பாதுகாப்பாக சேமிக்கப்பட்டிருந்தால் காலாவதி தேதிக்கு முன் அடுத்த உணவில் பயன்படுத்தவும்.");recipeCard(stack,AIInterfaceLanguage.text("Food-saving reminder"),reminder,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append("\n").append(reminder);}
        int i=0;for(String step:p.steps){recipeCard(stack,AIInterfaceLanguage.text("Step")+" "+(++i),step,Color.WHITE,purple);plain.append("\n").append(i).append(". ").append(step);}
        recipeCard(stack,AIInterfaceLanguage.text("Food-saving tip"),p.tip,Theme.LIGHT_ORANGE,new Color(160,105,0));plain.append("\n"+AIInterfaceLanguage.text("Tip")+": ").append(p.tip);copyText=plain.toString();
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.NORTH;c.insets=new Insets(8,8,8,8);cards.add(stack,c);c.gridy=1;c.weighty=1;cards.add(Box.createGlue(),c);responseScroll.setViewportView(cards);responseScroll.getViewport().setViewPosition(new Point(0,0));
    }
    private String exportName(){return feature.getSelectedIndex()==2?"Donation-Recommendations":feature.getSelectedIndex()==1?"Waste-Advice":"Recipe";}
    private String exportTitle(){return feature.getSelectedIndex()==0?InventoryLanguage.pick("Save Recipe", "Simpan Resipi", "保存食谱", "செய்முறையை சேமி"):InventoryLanguage.pick("Save Response", "Simpan Respons", "保存回复", "பதிலை சேமி");}
    private void chooseRecipeFormat() {
        if (!saveRecipe.isEnabled() || copyText.trim().isEmpty()) return;
        Object[] options = {InventoryLanguage.pick("PNG image", "Imej PNG", "PNG 图片", "PNG படம்"), InventoryLanguage.pick("PDF document", "Dokumen PDF", "PDF 文档", "PDF ஆவணம்"), InventoryLanguage.pick("Cancel", "Batal", "取消", "ரத்து")};
        int choice = JOptionPane.showOptionDialog(this, InventoryLanguage.pick("Choose your preferred file format.", "Pilih format fail pilihan anda.", "请选择文件格式。", "விரும்பிய கோப்பு வடிவத்தைத் தேர்ந்தெடுக்கவும்."),
                exportTitle(), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[1]);
        if (choice == 0) saveRecipeImage();
        if (choice == 1) saveRecipePdf();
    }

    // Capture the actual recipe cards, not the plain clipboard text.
    private java.awt.image.BufferedImage captureRecipeCards() throws java.io.IOException {
        Component view = responseScroll.getViewport().getView();
        if (!(view instanceof JPanel) || !saveRecipe.isEnabled())
            throw new java.io.IOException(InventoryLanguage.pick("Generate a valid response first.", "Jana respons yang sah dahulu.", "请先生成有效回复。", "முதலில் சரியான பதிலை உருவாக்கவும்."));
        int w = view.getWidth(), h = view.getHeight();
        if (w <= 0 || h <= 0 || h > 30000 || (long)w*h > 40000000L)
            throw new java.io.IOException(InventoryLanguage.pick("Response size is not suitable for export.", "Saiz respons tidak sesuai untuk eksport.", "回复尺寸不适合导出。", "பதிலின் அளவு ஏற்றுமதிக்கு பொருந்தவில்லை."));
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(view.getBackground()); g.fillRect(0,0,w,h);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            view.printAll(g);
        } finally { g.dispose(); }
        return image;
    }

    private void exportMessage(String message, String title, int type) {
        String ok = InventoryLanguage.pick("OK", "OK", "确定", "சரி");
        JOptionPane.showOptionDialog(this,message,title,JOptionPane.DEFAULT_OPTION,type,null,new Object[]{ok},ok);
    }
    private void saveRecipePdf() {
        try {
            final java.awt.image.BufferedImage image = captureRecipeCards();
            java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
            job.setJobName("ExpiryHero-"+exportName());
            java.awt.print.PageFormat page = job.defaultPage();
            java.awt.print.Paper paper = new java.awt.print.Paper();
            paper.setSize(595.28,841.89); paper.setImageableArea(36,36,523.28,769.89);
            page.setPaper(paper); page.setOrientation(java.awt.print.PageFormat.PORTRAIT);
            // Prefer page breaks between cards, rather than through text.
            final Rows<Integer> breaks = new Rows<>();
            Container view = (Container) responseScroll.getViewport().getView();
            if (view.getComponentCount()>0 && view.getComponent(0) instanceof Container) {
                Container stack = (Container)view.getComponent(0);
                for(Component child:stack.getComponents()) {
                    int bottom=stack.getY()+child.getY()+child.getHeight();
                    if(bottom>0 && bottom<image.getHeight()) breaks.add(bottom);
                }
            }
            breaks.sort(Integer::compare);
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
                    g.drawString("ExpiryHero AI | "+exportName()+"  -  Page "+(index+1),0,10);
                    g.translate(0,20); g.scale(scale,scale);
                    g.drawImage(image,0,0,image.getWidth(),end-start,0,start,image.getWidth(),end,null);
                } finally {g.dispose();}
                return java.awt.print.Printable.PAGE_EXISTS;
            },page);
            exportMessage(InventoryLanguage.pick("Select Microsoft Print to PDF, then click Print and choose a file name.", "Pilih Microsoft Print to PDF, kemudian klik Print dan pilih nama fail.", "选择 Microsoft Print to PDF，然后点击打印并选择文件名。", "Microsoft Print to PDF ஐ தேர்ந்தெடுத்து, Print ஐ அழுத்தி கோப்பு பெயரைத் தேர்ந்தெடுக்கவும்."),exportTitle(),JOptionPane.INFORMATION_MESSAGE);
            if(job.printDialog()) job.print();
        } catch(Exception ex) {
            exportMessage(InventoryLanguage.pick("Could not save PDF: ", "PDF tidak dapat disimpan: ", "无法保存 PDF：", "PDF ஐ சேமிக்க முடியவில்லை: ")+ex.getMessage(),exportTitle(),JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveRecipeImage() {
        if (!saveRecipe.isEnabled() || copyText.trim().isEmpty()) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(exportTitle()+" (PNG)");
        chooser.setApproveButtonText(InventoryLanguage.pick("Save", "Simpan", "保存", "சேமி"));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(InventoryLanguage.pick("PNG image", "Imej PNG", "PNG 图片", "PNG படம்"), "png"));
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setSelectedFile(new java.io.File("ExpiryHero-"+exportName()+".png"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".png"))
            file = new java.io.File(file.getPath()+".png");
        if (file.exists()) {
            Object[] overwrite = {InventoryLanguage.pick("Yes", "Ya", "是", "ஆம்"), InventoryLanguage.pick("No", "Tidak", "否", "இல்லை")};
            if (JOptionPane.showOptionDialog(this,InventoryLanguage.pick("Replace existing image?", "Gantikan imej sedia ada?", "替换现有图片？", "ஏற்கனவே உள்ள படத்தை மாற்றவா?"),exportTitle(),JOptionPane.DEFAULT_OPTION,JOptionPane.WARNING_MESSAGE,null,overwrite,overwrite[1])!=0) return;
        }
        try {
            if (!javax.imageio.ImageIO.write(captureRecipeCards(),"png",file))
                throw new java.io.IOException(InventoryLanguage.pick("PNG writer unavailable.", "Penulis PNG tidak tersedia.", "PNG 写入功能不可用。", "PNG எழுதும் வசதி இல்லை."));
            JOptionPane.showOptionDialog(this,
                InventoryLanguage.pick("Response image saved successfully.", "Imej respons berjaya disimpan.", "回复图片已成功保存。", "பதில் படம் வெற்றிகரமாக சேமிக்கப்பட்டது."),
                InventoryLanguage.pick("Saved", "Disimpan", "保存成功", "சேமிக்கப்பட்டது"),
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                new Object[]{InventoryLanguage.pick("OK", "OK", "确定", "சரி")},
                InventoryLanguage.pick("OK", "OK", "确定", "சரி"));
        } catch(Exception ex) {
            exportMessage(InventoryLanguage.pick("Could not save response: ", "Respons tidak dapat disimpan: ", "无法保存回复：", "பதிலை சேமிக்க முடியவில்லை: ")+ex.getMessage(),exportTitle(),JOptionPane.ERROR_MESSAGE);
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

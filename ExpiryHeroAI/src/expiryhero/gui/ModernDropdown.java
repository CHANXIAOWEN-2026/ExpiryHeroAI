package expiryhero.gui;
import java.awt.*;
import javax.swing.*;
final class ModernDropdown {
    static void apply(JComboBox<?> selector){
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
                if(c instanceof JLabel){JLabel label=(JLabel)c; label.setFont(Theme.displayFont(label.getText(),Font.PLAIN,14)); label.setOpaque(false);}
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
    static void cell(JLabel l, int index, boolean selected){
        l.setFont(Theme.displayFont(l.getText(),Font.PLAIN,14));
        l.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        l.setBackground(selected?new Color(237,228,250):new Color(248,245,252));
        l.setForeground(Theme.TEXT); l.setOpaque(index>=0);
    }
}

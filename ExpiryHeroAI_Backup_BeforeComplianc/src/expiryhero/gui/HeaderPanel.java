/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.gui;

/**
 *
 * @author Chan Xiao Wen - 404 ERROR
 */
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

public class HeaderPanel extends JPanel {
    public HeaderPanel() { setOpaque(false); setPreferredSize(new Dimension(0, 76)); }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        p.setPaint(new GradientPaint(0,0,new Color(249,252,249),w,h,new Color(218,241,222)));
        p.fillRoundRect(0,0,w,h,20,20);
        p.clip(new RoundRectangle2D.Double(0,0,w,h,20,20));
        p.setColor(new Color(195,232,202));
        p.fillOval(w-270,12,320,130);
        p.setColor(new Color(177,220,186));
        p.fillOval(w-155,-35,210,120);
        Graphics2D art = (Graphics2D)p.create();
        art.translate(w-160,h-67); art.scale(.72,.72);
        drawGroceries(art,false); art.dispose();
        String title="ExpiryHero AI", subtitle=" | "+InventoryLanguage.t("Smart Food Waste Management");
        int available=w-180;
        int size=30;
        while(size>14) {
            p.setFont(new Font("Segoe UI",Font.BOLD,size));
            int a=p.getFontMetrics().stringWidth(title);
            p.setFont(Theme.displayFont(subtitle,Font.BOLD,size-5));
            if(a+p.getFontMetrics().stringWidth(subtitle)<available-20) break;
            size--;
        }
        p.setColor(new Color(5,66,45));
        p.setFont(new Font("Segoe UI",Font.BOLD,size));
        int y=(h+p.getFontMetrics().getAscent()-p.getFontMetrics().getDescent())/2;
        p.drawString(title,18,y);
        int x=18+p.getFontMetrics().stringWidth(title);
        p.setFont(Theme.displayFont(subtitle,Font.BOLD,size-5));
        p.drawString(subtitle,x,y); p.dispose();
    }
    static void drawGroceries(Graphics2D g, boolean bag) {
        // Artwork uses a 200 x 100 coordinate space.
        g.setColor(new Color(104,174,65));
        for(int i=0;i<5;i++) {
            Graphics2D leaf=(Graphics2D)g.create();
            leaf.rotate(Math.toRadians(-45+i*23),65,78);
            leaf.fillOval(55,5,22,76); leaf.dispose();
        }
        g.setColor(new Color(255,205,87));
        g.fillPolygon(new int[]{4,25,76,76,4},new int[]{66,48,31,94,94},5);
        g.setColor(new Color(235,169,48)); g.fillOval(25,68,12,7); g.fillOval(49,52,9,6);
        g.setColor(new Color(212,239,250));
        g.fillPolygon(new int[]{139,165,165,179,179,125,125,139},new int[]{12,12,27,47,99,99,47,27},8);
        g.setColor(new Color(65,151,218)); g.fillRoundRect(136,4,32,13,5,5);
        g.setColor(new Color(247,252,255)); g.fillRoundRect(134,50,35,35,8,8);
        g.setColor(new Color(228,67,48)); g.fillOval(77,49,65,51);
        g.setColor(new Color(248,111,77)); g.fillOval(85,57,15,10);
        g.setColor(new Color(51,125,51)); g.fillPolygon(new int[]{110,96,106,108,119,114,128},new int[]{55,42,44,34,45,48,44},7);
        if(bag) {
            g.setColor(new Color(242,183,89)); g.fillRoundRect(13,70,173,30,14,14);
            g.setColor(new Color(255,215,139)); g.fillRoundRect(13,68,158,30,12,12);
        }
    }
}



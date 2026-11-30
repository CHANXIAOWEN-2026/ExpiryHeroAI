/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.gui;

/**
 *
 * @author Chan Xiao Wen - 404 Error
 */
import java.awt.Color;
import java.awt.Font;

public final class Theme {
    private Theme() {}
    public static final Color GREEN = new Color(22,137,79);
    public static final Color DARK_GREEN = new Color(5,82,54);
    public static final Color RED = new Color(220,53,69);
    public static final Color ORANGE = new Color(245,158,11);
    public static final Color BLUE = new Color(37,99,190);
    public static final Color BACKGROUND = new Color(242,249,245);
    public static final Color LIGHT_GREEN = new Color(226,246,232);
    public static final Color LIGHT_BLUE = new Color(228,243,255);
    public static final Color LIGHT_ORANGE = new Color(255,245,222);
    public static final Color LIGHT_RED = new Color(255,233,235);
    public static final Color TEXT = new Color(45,60,50);
    public static final Color BORDER = new Color(200,225,210);
    public static final Font TITLE_FONT = new Font("Segoe UI",Font.BOLD,26);
    public static final Font HEADING_FONT = new Font("Segoe UI",Font.BOLD,16);
    public static final Font BODY_FONT = new Font("Segoe UI",Font.PLAIN,14);
    public static final Font BUTTON_FONT = new Font("Segoe UI",Font.BOLD,14);
    public static final Font COUNTER_FONT = new Font("Segoe UI",Font.BOLD,36);
    // Choose a font that can display the actual text, not just the locale.
    public static Font displayFont(String text, int style, int size) {
        String[] preferred;
        if (text.codePoints().anyMatch(c -> c >= 0x0B80 && c <= 0x0BFF)) {
            preferred = new String[]{"Nirmala UI Semilight", "Nirmala UI", "Latha", "Noto Sans Tamil", "Dialog"};
        } else if (text.codePoints().anyMatch(c -> Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN)) {
            preferred = new String[]{"Microsoft YaHei UI", "Microsoft YaHei", "SimSun", "Noto Sans CJK SC", "Dialog"};
        } else {
            preferred = new String[]{"Segoe UI", "Dialog"};
        }
        for (String name : preferred) {
            Font f = new Font(name, style, size);
            if (f.canDisplayUpTo(text) == -1) return f;
        }
        for (Font installed : java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts()) {
            Font f = installed.deriveFont(style, (float) size);
            if (f.canDisplayUpTo(text) == -1) return f;
        }
        return new Font(Font.DIALOG, style, size);
    }
}

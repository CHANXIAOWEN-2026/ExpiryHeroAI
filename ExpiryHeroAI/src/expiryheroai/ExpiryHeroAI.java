/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package expiryheroai;

/**
 *
 * @author HP
 */
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class ExpiryHeroAI {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) 
    {
        JFrame frame = new JFrame("ExpiryHero AI");

        JLabel label = new JLabel(
            "Welcome to ExpiryHero AI!",
            SwingConstants.CENTER
        );

        frame.add(label);

        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
        );

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    
}

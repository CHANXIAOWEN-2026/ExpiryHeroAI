/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.main;

/**
 *
 * @author 404 ERROR
 */
import expiryhero.gui.MainFrame;
import javax.swing.SwingUtilities;

public class Main 
{

    public static void main(String[] args) 
    {

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });

    }
}

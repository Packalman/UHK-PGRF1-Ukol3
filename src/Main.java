import controller.Controller;
import view.Window;

import javax.swing.SwingUtilities;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static javax.swing.SwingUtilities.invokeLater;

/**
 * Application entry point.
 * Initializes and displays the raster canvas using {@link SwingUtilities#invokeLater(Runnable)}.
 *
 * @author PGRF FIM UHK
 * @version 2026
 */
public class Main {

    public static void main(String[] args) {
        invokeLater(() -> {
            Window window = new Window(800, 600);
            Controller controller = new Controller(window.getCanvas(), window.getToolbar(), window.getSidebar());
            controller.init();

            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    controller.windowClosing();
                }
            });
        });
    }

}

package view;

import view.gui.Sidebar;
import view.gui.Toolbar;

import javax.swing.*;
import java.awt.*;

/**
 * Represents the main application window that displays the {@link Canvas}.
 * The window initializes the canvas, configures the Swing frame, and provides access to the canvas.
 *
 * @author PGRF FIM UHK
 * @version 2026
 */
public class Window extends JFrame {

    private final Canvas canvas;
    private final Toolbar toolbar;
    private final Sidebar sidebar;

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Window(int width, int height) {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("FIM UHK | PGRF1 | 2026 | [name]");
        setLayout(new BorderLayout());
        setResizable(false);

        toolbar = new Toolbar();
        sidebar = new Sidebar();
        canvas = new Canvas(width, height);
        add(toolbar, BorderLayout.NORTH);
        add(sidebar, BorderLayout.EAST);
        add(canvas, BorderLayout.CENTER);
        pack();

        setLocationRelativeTo(null);
        canvas.setFocusable(true);
        canvas.grabFocus();
        setVisible(true);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Canvas getCanvas() {
        return canvas;
    }

    public Toolbar getToolbar() {
        return toolbar;
    }

    public Sidebar getSidebar(){
        return sidebar;
    }
}

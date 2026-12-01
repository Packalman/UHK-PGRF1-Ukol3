package controller;

import graphics.mesh.Arrow;
import graphics.mesh.Axis;
import graphics.mesh.Pyramid;
import graphics.mesh.Solid;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.MeshRenderer;
import graphics.rasterizer.WireframeMeshRenderer;
import graphics.viewport.Viewport;
import transforms.*;
import view.Canvas;
import view.gui.CheckBox;
import view.gui.Toolbar;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static java.awt.event.KeyEvent.*;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {

    private static final List<String> SHAPE_NAMES = List.of("Tvar A", "Tvar B", "Tvar C", "Kubika");

    private final Canvas canvas;
    private final Toolbar toolbar;

    private final List<Solid> solids;
    private final Viewport viewport;
    private final MeshRenderer meshRenderer;

    private ProjectionType projectionType = ProjectionType.Perspective;
    private final Axis axisSolid = new Axis();

    private Camera camera = new Camera();
    private HashSet<Integer> pressedKeys = new HashSet<>();
    private boolean runUpdateLoop = true;
    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;

        solids = new ArrayList<>();
        //solids.add(new Triangle());
        solids.add(new Arrow());
        solids.add(new Pyramid());
        solids.get(1).setModelMatrix(new Mat4Rot(0.75, 1, -0.1, 0));

        viewport = new Viewport(canvas.getWidth(), canvas.getHeight());
        meshRenderer = new WireframeMeshRenderer(new GraphicsLineRasterizer(canvas.getRaster()));
        meshRenderer.setProjection(new Mat4PerspRH(Math.PI/2., canvas.getHeight()/(double)canvas.getWidth(), 0.1, 1000.0));
        meshRenderer.setView(new Mat4Transl(0, 0, -2));
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Initialization -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public void init() {
        registerShapeOptions();
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();

        camera = camera.addAzimuth(0);

        render();
        startUpdateLoop();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Actions -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
                toolbar.getShapesButton(), 0,
                toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapeOptions() {
        for (String name : SHAPE_NAMES) {
            toolbar.registerShapeOption(name);
        }
    }

    private void registerResetShortcut() {
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(VK_C, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }


    private void registerToolbarActions() {
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getCameraButton().addActionListener(_ -> {
            projectionType = ProjectionType.values()[(projectionType.ordinal()+1)%ProjectionType.values().length];

            switch (projectionType){
                case Ortho -> meshRenderer.setProjection(new Mat4OrthoRH(canvas.getWidth()*.005, canvas.getHeight()*.005, 0.1, 1000));
                case Perspective -> meshRenderer.setProjection(new Mat4PerspRH(Math.PI/2., canvas.getHeight()/(double)canvas.getWidth(), 0.1, 1000.0));
            }
            toolbar.getCameraButton().setText(projectionType.buttonName);

            render();
        });

        toolbar.getAxesCheckBox().addActionListener(e -> {
            if (toolbar.getAxesCheckBox().isSelected()){
                solids.add(axisSolid);
            }
            else {
                solids.remove(axisSolid);
            }
            render();
        });

        for (CheckBox option : toolbar.getShapeOptions().values()) {
            option.addActionListener(e -> {
                // TODO (cvičení 10): Podle stavu checkboxu zobrazte nebo skryjte odpovídající těleso či kubiku.
                render();
            });
        }
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                pressedKeys.add(e.getKeyCode());
                // TODO (cvičení 10): Umožněte posunutí, otočení a změnu měřítka vybraného tělesa.
                // BONUS (cvičení 10): Přidejte přepínání mezi globálními a lokálními transformacemi.
            }

            @Override
            public void keyReleased(KeyEvent e) {
                pressedKeys.remove(e.getKeyCode());
            }
        });

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // TODO (cvičení 10): Umožněte výběr tělesa kliknutím a aktivní těleso zvýrazněte žlutou barvou.
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // TODO (cvičení 10): Uložte počáteční polohu myši pro následný výpočet jejího pohybu.
                canvas.requestFocusInWindow();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // TODO (cvičení 10): Ukončete případné tažení myší.
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                // TODO (cvičení 10): Vypočítejte změnu polohy myši a upravte azimut a zenit kamery.
                // TODO (cvičení 10): Aktualizujte poslední polohu myši a znovu vykreslete scénu.
                // BONUS (cvičení 10): Umožněte transformaci aktivního tělesa tažením za gizmo.
            }
        };

        canvas.addMouseListener(mouse);
        canvas.addMouseMotionListener(mouse);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {

            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    private void startUpdateLoop(){
        //https://stackoverflow.com/questions/4120528/repaint-in-a-loop

        new Thread(()->{
            runUpdateLoop = true;
            long previousTime = System.currentTimeMillis();
            while (runUpdateLoop){
                try{
                    long currentTime = System.currentTimeMillis();
                    double delta = (currentTime-previousTime)*0.001;
                    SwingUtilities.invokeAndWait(()->{
                        update(delta);
                    });
                    Thread.sleep(10);
                    previousTime = currentTime;
                }
                catch (InterruptedException e) {
                    runUpdateLoop = false;
                    throw new RuntimeException(e);
                } catch (InvocationTargetException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    public void windowClosing() {
        stopUpdateLoop();
    }

    private void stopUpdateLoop(){
        runUpdateLoop = false;
    }

    private void update(double delta){
        if (pressedKeys.contains(VK_W))
            camera = camera.forward(delta);
        if (pressedKeys.contains(VK_A))
            camera = camera.left(delta);
        if (pressedKeys.contains(VK_S))
            camera = camera.backward(delta);
        if (pressedKeys.contains(VK_D))
            camera = camera.right(delta);

        if (pressedKeys.contains(VK_Q))
            camera = camera.addAzimuth(delta);
        if (pressedKeys.contains(VK_E))
            camera = camera.addAzimuth(-delta);

        if (pressedKeys.contains(VK_SPACE))
            camera = camera.up(delta);
        if (pressedKeys.contains(VK_CONTROL))
            camera = camera.down(delta);

        meshRenderer.setView(camera.getViewMatrix());
        render();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    private void render() {
        canvas.clear();
        meshRenderer.render(solids, viewport, Color.ORANGE);

        // TODO (cvičení 10): Rozšiřte scénu alespoň o tři různá tělesa z každé skupiny a respektujte jejich viditelnost.
        // TODO (cvičení 10): Aplikujte modelovací, pohledovou a projekční matici. Po perspektivním dělení převeďte vrcholy do NDC.
        // HOTOVO (cvičení 10): Implementujte přísné ořezávání hran v homogenních souřadnicích před perspektivním dělením.
        // TODO (cvičení 10): Podle stavu checkboxu vykreslete osy X (červená), Y (zelená) a Z (modrá).

        // TODO (cvičení 11): Vytvořte Fergusonovu, Bézierovu a Coonsovu kubiku pomocí třídy Cubic a čtyř řídicích bodů.
        // TODO (cvičení 11): Vzorkujte křivky pomocí compute(t) a sousední body propojte úsečkami.
        // TODO (cvičení 11): Vytvořte bikubickou plochu ze 16 řídicích bodů a vykreslete její síť pomocí compute(u, v).

        // BONUS (cvičení 10): Zobrazte ve středu vybraného tělesa gizmo pro jeho posouvání, otáčení a změnu měřítka.

        canvas.repaint();
    }

    private void resetScene() {
        toolbar.getShapeOptions().values().forEach(option -> option.setSelected(false));
        toolbar.getAxesCheckBox().setSelected(false);

        // TODO (cvičení 10): Obnovte výchozí kameru, projekci a transformace těles. Zrušte aktivní výběr.

        render();
    }

    public enum ProjectionType{
        Perspective("Perspektivní projekce"),
        Ortho("Ortogonální projekce");
        public final String buttonName;

        ProjectionType(String buttonName){
            this.buttonName = buttonName;
        }
    }
}

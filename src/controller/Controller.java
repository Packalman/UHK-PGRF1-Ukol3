package controller;

import graphics.collision.Raycaster;
import graphics.mesh.*;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.MeshRenderer;
import graphics.rasterizer.WireframeMeshRenderer;
import graphics.viewport.Viewport;
import graphics.world_object.WorldObject;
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

    private final List<WorldObject> worldObjects;
    private WorldObject hoverWorldObject; // World object currently under the mouse
    private WorldObject selectedWorldObject; // Selected, editable world-object

    private final List<Solid> solids;
    private final Viewport viewport;
    private final MeshRenderer meshRenderer;

    private final double Z_NEAR = 0.1f;
    private final double Z_FAR = 1000f;
    private ProjectionType projectionType = ProjectionType.Perspective;
    private final double perspectiveVerticalAngle;
    private final double perspectiveHorizontalAngle;
    private final Mat4 perspectiveMatrix;
    private final Mat4 orthogonalMatrix;

    private final Axis axisSolid = new Axis();

    private final WorldObject cursor3d = new WorldObject(new Cursor3D());

    private Camera camera = new Camera();
    private final HashSet<Integer> pressedKeys = new HashSet<>();
    private boolean runUpdateLoop = true;
    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;

        solids = new ArrayList<>();
        solids.add(Curve.coon());
        solids.add(Curve.bezier());

        worldObjects = new ArrayList<>();
        worldObjects.add(new WorldObject(new Triangle(), 3, -5, 0));
        worldObjects.add(new WorldObject(new Arrow(), 3, -4, 0));
        worldObjects.add(new WorldObject(new Pyramid(), 3, -3, 0));
        worldObjects.add(new WorldObject(new Cylinder(12), 3, -2, 0));
        worldObjects.add(new WorldObject(new Torus(12, 12), 3, -1, 0));
        //worldObjects.add(new WorldObject(new Cube(), 3, 4, 0));
        worldObjects.add(new WorldObject(new Plane()));
        worldObjects.add(cursor3d);

        viewport = new Viewport(canvas.getWidth(), canvas.getHeight());


        double k = canvas.getHeight()/(double)canvas.getWidth();
        perspectiveVerticalAngle = Math.PI/2;
        perspectiveHorizontalAngle = perspectiveVerticalAngle / k;
        perspectiveMatrix = new Mat4PerspRH(perspectiveVerticalAngle, k, Z_NEAR, Z_FAR);
        orthogonalMatrix = new Mat4OrthoRH(canvas.getWidth()*.005, canvas.getHeight()*.005, Z_NEAR, Z_FAR);

        camera = camera.backward(1);

        meshRenderer = new WireframeMeshRenderer(new GraphicsLineRasterizer(canvas.getRaster()));
        meshRenderer.setProjection(perspectiveMatrix);
        meshRenderer.setView(camera.getViewMatrix());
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
                case Ortho -> meshRenderer.setProjection(orthogonalMatrix);
                case Perspective -> meshRenderer.setProjection(perspectiveMatrix);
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
            Vec2D lastMousePos = null;

            @Override
            public void mouseMoved(MouseEvent e) {
                double mouseX = 1. - e.getX()/(double)canvas.getWidth() - 0.5;
                double mouseY = 1. - e.getY()/(double)canvas.getHeight() - 0.5;

                // perspective
                var view = new Point3D(camera.getViewVector());
                view = view.mul(new Mat4RotY(-mouseY*perspectiveVerticalAngle));
                view = view.mul(new Mat4RotZ(mouseX*perspectiveHorizontalAngle));

                cursor3d.setPosition(camera.getEye().add(view.mul(10.).ignoreW()));

                var r = Raycaster.cast(worldObjects, camera.getEye(), view.ignoreW());
                if(r.isPresent()){
                    var o = r.get();
                    if (o!=selectedWorldObject) {
                        if (o != hoverWorldObject) {
                            if (hoverWorldObject != null)
                                hoverWorldObject.resetColorOverride();
                            hoverWorldObject = o;
                        }
                        hoverWorldObject.setColorOverride(Color.RED);
                    }
                } else if (hoverWorldObject!=null)
                {
                    hoverWorldObject.resetColorOverride();
                    hoverWorldObject = null;
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                // TODO (cvičení 10): Umožněte výběr tělesa kliknutím a aktivní těleso zvýrazněte žlutou barvou.
                double mouseX = 1. - e.getX()/(double)canvas.getWidth() - 0.5;
                double mouseY = 1. - e.getY()/(double)canvas.getHeight() - 0.5;

                // perspective
                var view = new Point3D(camera.getViewVector());
                view = view.mul(new Mat4RotY(-mouseY*perspectiveVerticalAngle));
                view = view.mul(new Mat4RotZ(mouseX*perspectiveHorizontalAngle));

                var r = Raycaster.cast(worldObjects, camera.getEye(), view.ignoreW());
                if(r.isPresent()){
                    var o = r.get();
                    if (o != selectedWorldObject){
                        if (o == hoverWorldObject){
                            hoverWorldObject.resetColorOverride();
                            hoverWorldObject = null;
                        }

                        selectedWorldObject = o;
                        selectedWorldObject.setColorOverride(Color.GREEN);
                    }
                }
                else if (selectedWorldObject!=null){
                    selectedWorldObject.resetColorOverride();
                    selectedWorldObject = null;
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePos = new Vec2D(e.getX(), e.getY());
                canvas.requestFocusInWindow();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                lastMousePos = null;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastMousePos==null)
                    return;
                Vec2D currentMousePos = new Vec2D(e.getX(), e.getY());

                Vec2D deltaPos = currentMousePos.sub(lastMousePos);
                camera = camera.addAzimuth(-deltaPos.getX()*0.01);
                camera = camera.addZenith(-deltaPos.getY()*0.01);
                lastMousePos = currentMousePos;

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
        double moveSpeed = delta;
        if (pressedKeys.contains(VK_SHIFT))
            moveSpeed*=3;
        if (pressedKeys.contains(VK_W))
            camera = camera.forward(moveSpeed);
        if (pressedKeys.contains(VK_A))
            camera = camera.left(moveSpeed);
        if (pressedKeys.contains(VK_S))
            camera = camera.backward(moveSpeed);
        if (pressedKeys.contains(VK_D))
            camera = camera.right(moveSpeed);

        if (pressedKeys.contains(VK_Q))
            camera = camera.addAzimuth(delta);
        if (pressedKeys.contains(VK_E))
            camera = camera.addAzimuth(-delta);

        if (pressedKeys.contains(VK_SPACE))
            camera = camera.up(moveSpeed);
        if (pressedKeys.contains(VK_CONTROL))
            camera = camera.down(moveSpeed);

        meshRenderer.setView(camera.getViewMatrix());
        render();
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    private void render() {
        canvas.clear();

        int pixelSize = 4;
        int sizeX = canvas.getWidth()/pixelSize;
        int sizeY = canvas.getHeight()/pixelSize;

        //Vec3D leftView = new Point3D(camera.getViewVector()).mul(new Mat4RotZ(-perspectiveHorizontalAngle)).ignoreW().normalized().get();
        //Vec3D topView = new Point3D(camera.getViewVector()).mul(new Mat4RotY(perspectiveVerticalAngle)).ignoreW().normalized().get();

        var g = canvas.getRaster().createGraphics();
        for (int w = 0; w < sizeX; w++) {
            for (int h = 0; h < sizeY; h++) {
                double dx = (w/(double)sizeX) - 0.5;
                double dy = (h/(double)sizeY) - 0.5;

                /*
                dx = 1.-dx;
                dy = 1.-dy;*/

                // perspective
                //var view = new Point3D(leftView.mul(dx*2).add(topView.mul(dy*2)));

                var view = new Point3D(camera.getViewVector());
                view = view.mul(new Mat4RotY(dy*perspectiveVerticalAngle));
                view = view.mul(new Mat4RotZ(-dx*perspectiveHorizontalAngle));


                var r = Raycaster.cast(worldObjects, camera.getEye(), view.ignoreW());
                if(r.isPresent()){
                    g.setColor(Color.RED);
                    g.fillRect(w*pixelSize, h*pixelSize, pixelSize, pixelSize);
                }
            }
        }
        g.setColor(Color.BLACK);
        g.dispose();

        
        meshRenderer.render(solids, viewport, Color.ORANGE);
        meshRenderer.renderWorldObjects(worldObjects, viewport, Color.ORANGE);

        // TODO (cvičení 10): Rozšiřte scénu alespoň o tři různá tělesa z každé skupiny a respektujte jejich viditelnost.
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

    private Vec2D getMouseVector(int mouseX, int mouseY){
        if (projectionType == ProjectionType.Perspective){

        }
        throw new RuntimeException("Not implemented");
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

package controller;

import graphics.animation.Animation;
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
import view.gui.Sidebar;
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

    private List<ShapeCategory> SHAPE_CATEGORIES = new ArrayList<>();

    private final Canvas canvas;
    private final Toolbar toolbar;
    private final Sidebar sidebar;

    private final List<WorldObject> worldObjects = new ArrayList<>();
    private WorldObject hoverWorldObject; // World object currently under the mouse
    private WorldObject focusedWorldObject; // Selected, editable world-object

    private final List<Solid> solids;
    private final Viewport viewport;
    private final MeshRenderer meshRenderer;

    private static final double Z_NEAR = 0.1f;
    private static final double Z_FAR = 1000f;
    private ProjectionType projectionType = ProjectionType.Perspective;
    private final double perspectiveVerticalAngle;
    private final double perspectiveHorizontalAngle;
    private final Mat4 perspectiveMatrix;
    private final Mat4 orthogonalMatrix;

    private final Axis axisSolid = new Axis();

    private Animation solidAnimation;

    private Camera camera = new Camera();
    private final HashSet<Integer> pressedKeys = new HashSet<>();
    private boolean runUpdateLoop = true;
    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Controller(Canvas canvas, Toolbar toolbar, Sidebar sidebar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.sidebar = sidebar;

        solids = new ArrayList<>();

        registerWorldObjectsForShapeCategories();

        viewport = new Viewport(canvas.getWidth(), canvas.getHeight());


        double k = canvas.getHeight()/(double)canvas.getWidth();

        perspectiveVerticalAngle = Math.PI/2.;
        double h = canvas.getHeight()/2.;
        double w = canvas.getWidth()/2.;

        double alpha = perspectiveVerticalAngle/2.;
        double dist = (h/Math.sin(alpha))*Math.cos(alpha);
        var unitVec = new Vec2D(dist, w).normalized().get();
        double beta = Math.acos(unitVec.getX());
        perspectiveHorizontalAngle = 2.*beta;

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
        for (var category : SHAPE_CATEGORIES) {
            toolbar.registerShapeOption(category.getName());
        }
    }

    private void registerWorldObjectsForShapeCategories(){
        var animatedCube = new WorldObject(new Cube(), 3, 4, 2, sidebar);
        solidAnimation = new Animation(6, true, animatedCube);
        solidAnimation.insertKeyFrame(0);
        solidAnimation.insertKeyFrame(1., new Vec3D(animatedCube.getPosition()), animatedCube.getScale(), new Vec3D(Math.PI*2*4, 0, 0));
        solidAnimation.insertKeyFrame(3., new Vec3D(animatedCube.getPosition()), animatedCube.getScale(), new Vec3D(Math.PI*2*8, 0, 0));
        solidAnimation.insertKeyFrame(4., new Vec3D(animatedCube.getPosition()), animatedCube.getScale(), new Vec3D(Math.PI*2*9, 0, 0));
        solidAnimation.insertKeyFrame(4.0001, new Vec3D(animatedCube.getPosition()), animatedCube.getScale(), new Vec3D(0, 0, 0));
        solidAnimation.insertKeyFrame(4.0002);
        solidAnimation.insertKeyFrame(5., animatedCube.getPosition().add(new Vec3D(1, 0, 0)), new Vec3D(3, 1, 1), new Vec3D());
        solidAnimation.insertKeyFrame(6., animatedCube.getPosition(), new Vec3D(1), new Vec3D());
        solidAnimation.start();

        var points = new Point3D[]{
                new Point3D(0, 0, 0),
                new Point3D(0, 0.1, 0.5),
                new Point3D(0, 0.9, -0.5),
                new Point3D(0, 1, 1.5),
        };

        var bezier = CubicCurve.bezier(points[0], points[1], points[2], points[3]);
        var coon = CubicCurve.coon(points[0], points[1], points[2], points[3]);
        var ferguson = CubicCurve.ferguson(points[1], points[2], points[0], points[3]);

        SHAPE_CATEGORIES = List.of(
                new ShapeCategory("Tělesa I. kategorie")
                        .addWorldObject(new WorldObject(new Triangle(), 3, -5, 0, sidebar))
                        .addWorldObject(new WorldObject(new Arrow(), 3, -4, 0, sidebar))
                        .addWorldObject(new WorldObject(new Pyramid(), 3, -3, 0, sidebar))
                        .addWorldObject(new WorldObject(new Cube(), 3, 4, 0, sidebar)),
                new ShapeCategory("Tělesa II. kategorie")
                        .addWorldObject(new WorldObject(new Cylinder(12), 3, -2, 0, sidebar)),
                new ShapeCategory("Tělesa III. kategorie")
                        .addWorldObject(new WorldObject(new Torus(12, 12), 3, -1, 0, sidebar)),
                new ShapeCategory("Kubická tělesa")
                        .addWorldObject(new WorldObject(bezier, 1, 0, 0, sidebar))
                        .addWorldObject(new WorldObject(coon, 1, -1.5, 0, sidebar))
                        .addWorldObject(new WorldObject(ferguson, 1, 1.5, 0, sidebar)),
                new ShapeCategory("Lešení kubických těles")
                        .addWorldObject(new WorldObject(new Lines(points), 1, 0, 0, sidebar))
                        .addWorldObject(new WorldObject(new Lines(points), 1, -1.5, 0, sidebar))
                        .addWorldObject(new WorldObject(new Lines(points), 1, 1.5, 0, sidebar)),
                new ShapeCategory("Parametrická křivka")
                        .addWorldObject(new WorldObject(new ParameterCurve(128), -5, 2, 0, sidebar)),
                new ShapeCategory("Bikubický plát")
                        .addWorldObject(new WorldObject(new BicubicArea(20), 2, 3, 0, sidebar)),
                new ShapeCategory("Animovaná tělesa")
                        .addWorldObject(animatedCube)
        );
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
            option.addActionListener(e -> updateWorldObjectList());
        }
    }

    private void updateWorldObjectList(){
        worldObjects.clear();
        for (var category : SHAPE_CATEGORIES){
            if (toolbar.getShapeOptions().get(category.getName()).isSelected()){
                worldObjects.addAll(category.worldObjects);
            }
        }
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                pressedKeys.add(e.getKeyCode());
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
                var r = Raycaster.castScreenSingle(worldObjects, camera, new Vec2D(e.getX(), e.getY()), new Vec2D(canvas.getWidth(), canvas.getHeight()), perspectiveHorizontalAngle, perspectiveVerticalAngle);

                if (r.isPresent()) {
                    var o = r.get();
                    //Update hover object
                    if (o != hoverWorldObject) {
                        if (hoverWorldObject != null)
                            hoverWorldObject.setHover(false);

                        o.setHover(true);
                        hoverWorldObject = o;
                    }
                } else if (hoverWorldObject != null) {
                    if (hoverWorldObject != null)
                        hoverWorldObject.setHover(false);
                    hoverWorldObject = null;
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                var r = Raycaster.castScreenSingle(worldObjects, camera, new Vec2D(e.getX(), e.getY()), new Vec2D(canvas.getWidth(), canvas.getHeight()), perspectiveHorizontalAngle, perspectiveVerticalAngle);
                if (r.isPresent()) {
                    var o = r.get();
                    if (o != focusedWorldObject) {
                        if (focusedWorldObject != null)
                            focusedWorldObject.setFocus(false);
                        o.setFocus(true);
                        focusedWorldObject = o;
                    }
                } else if (focusedWorldObject != null) {
                    if (focusedWorldObject != null)
                        focusedWorldObject.setFocus(false);
                    focusedWorldObject = null;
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
        solidAnimation.tick(delta);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    private void render() {
        canvas.clear();

        if (toolbar.getRaycastCheckBox().isSelected()){
            int pixelSize = 4;
            int sizeX = canvas.getRaster().getWidth()/pixelSize;
            int sizeY = canvas.getRaster().getHeight()/pixelSize;
            boolean[] hits = Raycaster.castScreenAll(worldObjects, camera, new Vec2D(sizeX, sizeY), perspectiveHorizontalAngle, perspectiveVerticalAngle);
            var g = canvas.getRaster().createGraphics();
            g.setColor(Color.RED);
            for (int x = 0; x < sizeX; x++) {
                for (int y = 0; y < sizeY; y++) {
                    if (hits[x + y*sizeX])
                        g.fillRect(x*pixelSize, y*pixelSize, pixelSize, pixelSize);
                }
            }

            g.dispose();
        }
        
        meshRenderer.render(solids, viewport, Color.ORANGE);
        meshRenderer.renderWorldObjects(worldObjects, viewport, Color.ORANGE);

        // BONUS (cvičení 10): Zobrazte ve středu vybraného tělesa gizmo pro jeho posouvání, otáčení a změnu měřítka.

        canvas.repaint();
    }

    private void resetScene() {
        toolbar.getShapeOptions().values().forEach(option -> option.setSelected(false));
        toolbar.getAxesCheckBox().setSelected(false);
        toolbar.getRaycastCheckBox().setSelected(false);


        // TODO (cvičení 10): Obnovte výchozí kameru, projekci a transformace těles. Zrušte aktivní výběr.
        camera = new Camera();
        toolbar.getCameraButton().setText(ProjectionType.Perspective.buttonName);
        projectionType = ProjectionType.Perspective;
        meshRenderer.setProjection(perspectiveMatrix);

        if (hoverWorldObject!=null){
            hoverWorldObject.setHover(false);
            hoverWorldObject = null;
        }
        if (focusedWorldObject!=null){
            focusedWorldObject.setFocus(false);
            focusedWorldObject = null;
        }

        worldObjects.clear();

        registerWorldObjectsForShapeCategories();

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

    private static class ShapeCategory
    {
        private final String name;
        private final List<WorldObject> worldObjects = new ArrayList<>();

        public ShapeCategory(String name){
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public ShapeCategory addWorldObject(WorldObject worldObject){
            worldObjects.add(worldObject);
            return this;
        }
    }
}

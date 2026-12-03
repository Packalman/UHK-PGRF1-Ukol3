package graphics.rasterizer;

import graphics.mesh.Solid;
import graphics.viewport.Viewport;
import graphics.world_object.WorldObject;
import transforms.Mat4;

import java.awt.*;

public interface MeshRenderer {
    void setProjection(Mat4 projection);
    void setView(Mat4 view);
    void render(Iterable<? extends Solid> solids, Viewport viewport, int color);
    void render(Iterable<? extends Solid> solids, Viewport viewport, Color color);

    void renderWorldObjects(Iterable<? extends WorldObject> worldObjects, Viewport viewport, int color);
    void renderWorldObjects(Iterable<? extends WorldObject> worldObjects, Viewport viewport, Color color);
}

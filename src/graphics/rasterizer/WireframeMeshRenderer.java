package graphics.rasterizer;

import graphics.mesh.Solid;
import graphics.viewport.Viewport;
import graphics.world_object.WorldObject;
import transforms.Mat4;
import transforms.Mat4Identity;

import java.awt.Color;

public final class WireframeMeshRenderer implements MeshRenderer {
    private final LineRasterizer lineRasterizer;
    private Mat4 projection = new Mat4Identity();
    private Mat4 view = new Mat4Identity();

    public WireframeMeshRenderer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setProjection(Mat4 projection) {
        this.projection = projection;
    }

    public void setView(Mat4 view){
        this.view = view;
    }

    @Override
    public void render(Iterable<? extends Solid> solids, Viewport viewport, int color) {
        for (var s : solids){
            var indexBuffer = s.getIndexBuffer();
            var vertexBuffer = s.getVertexBuffer();

            var model = s.getModelMatrix();

            for (int i = 0; i < indexBuffer.size(); i+=2) {
                var point1 = vertexBuffer.get(indexBuffer.get(i));
                var point2 = vertexBuffer.get(indexBuffer.get(i + 1));

                point1 = point1.mul(model).mul(view).mul(projection);
                point2 = point2.mul(model).mul(view).mul(projection);

                double w1 = point1.getW();
                double w2 = point2.getW();
                double x1 = point1.getX();
                double x2 = point2.getX();
                double y1 = point1.getY();
                double y2 = point2.getY();
                double z1 = point1.getZ();
                double z2 = point2.getZ();
                if (Math.abs(x1) <= w1 && Math.abs(x2) <= w2 &&
                        Math.abs(y1) <= w1 && Math.abs(y2) <= w2 &&
                        w1 > 0 && w2 > 0 &&
                        z1 < w1 && z2 < w2
                ) {
                    var windowPoint1 = viewport.toWindow(point1);
                    var windowPoint2 = viewport.toWindow(point2);

                    lineRasterizer.rasterize(windowPoint1, windowPoint2, s.getLineColor(i/2));
                }
            }
        }
    }

    @Override
    public void render(Iterable<? extends Solid> solids, Viewport viewport, Color color) {
        render(solids, viewport, color.getRGB());
    }

    @Override
    public void renderWorldObjects(Iterable<? extends WorldObject> worldObjects, Viewport viewport, int color) {
        for (var w : worldObjects){
            var s = w.getSolid();

            var indexBuffer = s.getIndexBuffer();
            var vertexBuffer = s.getVertexBuffer();

            var model = s.getModelMatrix();
            var world = w.getWorldMatrix();

            var mat = model.mul(world).mul(view).mul(projection);

            for (int i = 0; i < indexBuffer.size(); i+=2) {
                var point1 = vertexBuffer.get(indexBuffer.get(i));
                var point2 = vertexBuffer.get(indexBuffer.get(i + 1));

                point1 = point1.mul(mat);
                point2 = point2.mul(mat);

                double w1 = point1.getW();
                double w2 = point2.getW();
                double x1 = point1.getX();
                double x2 = point2.getX();
                double y1 = point1.getY();
                double y2 = point2.getY();
                double z1 = point1.getZ();
                double z2 = point2.getZ();
                if (Math.abs(x1) <= w1 && Math.abs(x2) <= w2 &&
                        Math.abs(y1) <= w1 && Math.abs(y2) <= w2 &&
                        w1 > 0 && w2 > 0 &&
                        z1 < w1 && z2 < w2
                ) {
                    var windowPoint1 = viewport.toWindow(point1);
                    var windowPoint2 = viewport.toWindow(point2);

                    lineRasterizer.rasterize(windowPoint1, windowPoint2, s.getLineColor(i/2));
                }
            }
        }
    }

    @Override
    public void renderWorldObjects(Iterable<? extends WorldObject> worldObjects, Viewport viewport, Color color) {
        renderWorldObjects(worldObjects, viewport, color.getRGB());
    }
}

package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.BoxShape;
import graphics.collision.Shape;
import transforms.Point3D;
import transforms.Vec3D;

public class Cube extends Solid {
    public Cube() {
        super(new VertexBuffer(
                        new Point3D(-0.5, -0.5, -0.5),
                        new Point3D(-0.5, 0.5, -0.5),
                        new Point3D(0.5, 0.5, -0.5),
                        new Point3D(0.5, -0.5, -0.5),

                        new Point3D(-0.5, -0.5, 0.5),
                        new Point3D(-0.5, 0.5, 0.5),
                        new Point3D(0.5, 0.5, 0.5),
                        new Point3D(0.5, -0.5, 0.5)

                ),
                new IndexBuffer(
                        0, 1,
                        0, 3,
                        1, 2,
                        3, 2,

                        4, 5,
                        4, 7,
                        5, 6,
                        7, 6,

                        0, 4,
                        1, 5,
                        2, 6,
                        3, 7
                ));
    }

    @Override
    public Shape[] getShapes() {
        return new BoxShape[]{
                new BoxShape(new Vec3D(-0.5), new Vec3D(1, 1, 1))
        };
    }
}

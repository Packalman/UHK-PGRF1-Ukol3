package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.BoxShape;
import graphics.collision.Shape;
import transforms.Point3D;
import transforms.Vec3D;

public class Arrow extends Solid {
    public Arrow() {
        super(new VertexBuffer(
                        new Point3D(-0.7, -0.1, 0),
                        new Point3D(-0.7, 0.1, 0),
                        new Point3D(0.3, -0.1, 0),
                        new Point3D(0.3, 0.1, 0),

                        new Point3D(0.3, -0.5, 0),
                        new Point3D(0.3, 0.5, 0),

                        new Point3D(0.7, 0, 0)
                ),
                new IndexBuffer(
                        0, 1,
                        0, 2,
                        1, 3,
                        2, 4,
                        3, 5,
                        4, 6,
                        5, 6
                )
        );
    }

    @Override
    public Shape[] getShapes() {
        return new Shape[]{
                new BoxShape(new Vec3D(-0.7, -0.1, -0.05), new Vec3D(1., 0.2, 0.1)),
                new BoxShape(new Vec3D(0.3, -0.5, -0.05), new Vec3D(0.4, 1., 0.1))
        };
    }
}

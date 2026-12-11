package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.PlaneShape;
import graphics.collision.Shape;
import transforms.Point3D;
import transforms.Vec3D;

public class Plane extends Solid{
    public Plane() {
        super(new VertexBuffer(
                new Point3D(-1, -1, 0),
                new Point3D(1, -1, 0),
                new Point3D(-1, 1, 0),
                new Point3D(1, 1, 0)
        ), new IndexBuffer(
                0, 1,
                0, 2,
                1, 3,
                3, 2
        ));
    }

    @Override
    public Shape[] getShapes() {
        return new Shape[] {
            new PlaneShape(new Vec3D(-1, -1, 0), 2, 2)
        };
    }
}

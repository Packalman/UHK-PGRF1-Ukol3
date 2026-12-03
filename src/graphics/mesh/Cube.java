package graphics.mesh;

import graphics.collision.BoxShape;
import graphics.collision.Shape;
import transforms.Mat4RotY;
import transforms.Vec3D;

public class Cube extends Cylinder{
    public Cube() {
        super(4);

        setModelMatrix(new Mat4RotY(Math.PI/4));
    }

    @Override
    public Shape[] getShapes() {
        return new BoxShape[]{
                new BoxShape(new Vec3D(-0.5), new Vec3D(1, 1, 1))
        };
    }
}

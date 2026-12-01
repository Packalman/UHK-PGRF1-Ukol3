package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Pyramid extends Solid {
    public Pyramid() {
        super(new VertexBuffer(
                //Base plate
                new Point3D(-0.7, -0.5, -0.7),
                new Point3D(-0.7, -0.5, 0.7),
                new Point3D(0.7, -0.5, 0.7),
                new Point3D(0.7, -0.5, -0.7),

                //Tip
                new Point3D(0, 0.5, 0)
        ), new IndexBuffer(
                //Base plate
            0, 1,
                1, 2,
                2, 3,
                3, 0,

                //Tip
                0, 4,
                1, 4,
                2, 4,
                3, 4
        ));
    }
}

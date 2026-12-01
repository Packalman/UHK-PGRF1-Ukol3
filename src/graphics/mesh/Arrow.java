package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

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
}

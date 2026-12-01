package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

import java.awt.*;

public class Axis extends Solid {
    private static final int[] axisColors = new int[]{
            Color.RED.getRGB(),
            Color.GREEN.getRGB(),
            Color.BLUE.getRGB()
    };

    public Axis() {
        super(new VertexBuffer(
                        new Point3D(0, 0, 0),
                        new Point3D(1, 0, 0),
                        new Point3D(0, 1, 0),
                        new Point3D(0, 0, 1)),
                new IndexBuffer(0, 1, 0, 2, 0, 3));
    }

    @Override
    public int getLineColor(int index) {
        return axisColors[index];
    }
}

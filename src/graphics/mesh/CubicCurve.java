package graphics.mesh;

import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class CubicCurve extends Curve {
    private static final int SEGMENTS = 32;
    private Point3D[] points;

    public CubicCurve(Mat4 basic, Point3D[] points) {
        this.points = points;

        this(new Cubic(basic, points));
    }

    protected CubicCurve(Cubic cubic) {
        super(new VertexBuffer(getVerticies(cubic)), SEGMENTS);
    }

    private static Point3D[] getVerticies(Cubic cubic) {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];

        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = cubic.compute(i / (double) SEGMENTS);
        }

        return vertices;
    }

    public static CubicCurve coon(Point3D a, Point3D b, Point3D c, Point3D d) {
        return new CubicCurve(Cubic.COONS, new Point3D[]{
                a, b, c, d
        });
    }

    public static CubicCurve ferguson(Point3D a, Point3D b, Point3D c, Point3D d) {
        return new CubicCurve(Cubic.FERGUSON, new Point3D[]{
                a, b, c, d
        });
    }

    public static CubicCurve bezier(Point3D a, Point3D b, Point3D c, Point3D d) {
        return new CubicCurve(Cubic.BEZIER, new Point3D[]{
                a, b, c, d
        });
    }
}

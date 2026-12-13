package graphics.mesh;

import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class CubicCurve extends Curve {
    private Point3D[] points;
    private Mat4 basic;

    public CubicCurve(Mat4 basic, Point3D[] points, int segments) {
        this.points = points;
        this.basic = basic;

        this(new Cubic(basic, points), segments);
    }

    protected CubicCurve(Cubic cubic, int segments) {
        super(new VertexBuffer(getVerticies(cubic, segments)), segments);
    }

    private static Point3D[] getVerticies(Cubic cubic, int segments) {
        Point3D[] vertices = new Point3D[segments + 1];

        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = cubic.compute(i / (double) segments);
        }

        return vertices;
    }

    public static CubicCurve coon(Point3D a, Point3D b, Point3D c, Point3D d) {
        return new CubicCurve(Cubic.COONS, new Point3D[]{
                a, b, c, d
        }, 32);
    }

    public static CubicCurve ferguson(Point3D a, Point3D b, Point3D c, Point3D d) {
        return new CubicCurve(Cubic.FERGUSON, new Point3D[]{
                a, b, c, d
        }, 32);
    }

    public static CubicCurve bezier(Point3D a, Point3D b, Point3D c, Point3D d) {
        return new CubicCurve(Cubic.BEZIER, new Point3D[]{
                a, b, c, d
        }, 32);
    }

    @Override
    public Curve withChangedDetail(int segments) {
        return new CubicCurve(basic, points, segments);
    }
}

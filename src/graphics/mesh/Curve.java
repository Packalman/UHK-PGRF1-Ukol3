package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class Curve extends Solid{
    private static final int SEGMENTS = 16;

    public Curve(Mat4 basic, Point3D[] points)
    {
        this(new Cubic(basic, points));
    }

    protected Curve(Cubic cubic) {
        super(new VertexBuffer(getVerticies(cubic)), new IndexBuffer(getIndicies()));
    }

    private static int[] getIndicies(){
        int[] indicies = new int[SEGMENTS * 2];

        for (int i = 0; i < SEGMENTS; i++) {
            indicies[i*2] = i;
            indicies[i*2+1] = i+1;
        }
        
        return indicies;
    }

    private static Point3D[] getVerticies(Cubic cubic){
        Point3D[] vertices = new Point3D[SEGMENTS + 1];

        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = cubic.compute(i/(double)SEGMENTS);
        }

        return vertices;
    }

    public static Curve coon(){
        return new Curve(Cubic.COONS, new Point3D[]{
                new Point3D(0, -1.1, 0),
                new Point3D(0, -0.7, 0.32),
                new Point3D(0, -0.7, -0.28),
                new Point3D(0, 1.1, 0),
        });
    }

    public static Curve ferguson(){
        return new Curve(Cubic.FERGUSON, new Point3D[]{
                new Point3D(0, -1.1, 0),
                new Point3D(0, -0.7, 0.32),
                new Point3D(0, -0.7, -0.28),
                new Point3D(0, 1.1, 0),
        });
    }

    public static Curve bezier(){
        return new Curve(Cubic.BEZIER, new Point3D[]{
                new Point3D(0, -1.1, 0),
                new Point3D(0, -0.7, 0.32),
                new Point3D(0, -0.7, -0.28),
                new Point3D(0, 1.1, 0),
        });
    }
}

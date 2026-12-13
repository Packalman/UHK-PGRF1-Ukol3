package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.BoxShape;
import transforms.*;

import java.util.Random;

public class BicubicArea extends Solid {
    private final int detail;

    public BicubicArea(int detail) {
        super(new VertexBuffer(getVertices(Cubic.BEZIER, detail)), new IndexBuffer(getIndices(detail)));
        this.detail = detail;

        constructShapes(BoxShape.fromVertexBuffer(getVertexBuffer()));
    }

    public static Point3D[] getVertices(Mat4 mat, int detail){
        Point3D[] controlPoints = new Point3D[16];
        Random r = new Random(0);

        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 4; y++) {
                controlPoints[x + y * 4] = new Point3D(x, y, r.nextDouble()*3.-1.5);
            }
        }

        var bic = new Bicubic(mat, controlPoints);

        int size = detail+1;
        Point3D[] vertices = new Point3D[size*size];
        for (int x = 0; x < size; x++) {
            double dx = x/(double)detail;
            for (int y = 0; y < size; y++) {
                double dy = y/(double)detail;

                vertices[x + y * size] = bic.compute(dx, dy);
            }
        }
        return vertices;
    }

    public static int[] getIndices(int detail){
        int[] indices = new int[(2*(detail+1)) * (2*(detail))/* + 4 * detail*/];

        for (int x = 0; x < detail; x++) {
            for (int y = 0; y < detail; y++) {
                int v = x + y * (detail+1);
                int vX = v + 1;
                int vY = x + (y + 1) * (detail+1);

                int i = v * 4;

                indices[i] = v;
                indices[i + 1] = vX;
                indices[i + 2] = v;
                indices[i + 3] = vY;
            }

            int v = detail + x * (detail + 1);
            int nextYv = detail + (x+1) * (detail + 1);
            int i = v * 4;
            indices[i] = v;
            indices[i + 1] = nextYv;

            int v2 = x + detail * (detail+1);
            int nextXv = v2 + 1;
            indices[i + 2] = v2;
            indices[i + 3] = nextXv;
        }

        return indices;
    }

    public BicubicArea withChangedDetail(int detail) {
        return new BicubicArea(detail);
    }

    public int getDetail() {
        return this.detail;
    }
}

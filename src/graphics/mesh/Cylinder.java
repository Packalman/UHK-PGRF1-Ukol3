package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Mat4;
import transforms.Mat4RotY;
import transforms.Point3D;

public class Cylinder extends Solid{
    public Cylinder(int sides){
        if (sides < 3)
            throw new IllegalArgumentException("Cannot construct a cylinder with less than three sides");
        Point3D[] points = new Point3D[sides*2];
        int[] indicies = new int[sides*6];
        Point3D referencePoint = new Point3D(0.5, 0, 0);
        double rotationIncrement = (2.*Math.PI)/(double)sides;
        Mat4 rotMat = new Mat4RotY(rotationIncrement);
        for (int i = 0; i < sides; i++) {
            int pIndex = i*2;
            points[pIndex] = new Point3D(referencePoint.getX(), 0.5, referencePoint.getZ());
            points[pIndex+1] = new Point3D(referencePoint.getX(), -0.5, referencePoint.getZ());
            referencePoint = referencePoint.mul(rotMat);


            int iIndex = i*6;
            //vertical line
            indicies[iIndex] = pIndex;
            indicies[iIndex+1] = pIndex+1;

            //horizontal lines
            indicies[iIndex+2] = (pIndex) % points.length;
            indicies[iIndex+3] = (pIndex+2) % points.length;

            indicies[iIndex+4] = (pIndex+1) % points.length;
            indicies[iIndex+5] = (pIndex+3) % points.length;
        }

        this(new VertexBuffer(points), new IndexBuffer(indicies));
    }

    protected Cylinder(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        super(vertexBuffer, indexBuffer);
    }
}

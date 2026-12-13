package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.BoxShape;
import graphics.collision.Shape;
import transforms.*;

/// Donut
public class Torus extends Solid {
    /// This constructor assumes the following:
    /// - Z axis is the vertical one
    /// - Torus is placed in alignment with the XY plane
    ///
    /// @param hSides horizontal side count
    /// @param vSides vertical side count
    public Torus(int vSides, int hSides) {
        if (vSides < 3 || hSides < 3)
            throw new IllegalArgumentException("Cannot create a torus with hSides or vSides <3");

        Point3D p = new Point3D(0.25, 0, 0);//This is used to create a pattern

        double vAngleIncrement = (2. * Math.PI) / vSides;
        double hAngleIncrement = (2. * Math.PI) / hSides;

        Mat4 rotMat = new Mat4RotY(vAngleIncrement);
        Point3D[] pattern = new Point3D[vSides];

        for (int v = 0; v < vSides; v++) {
            pattern[v] = new Point3D(p.getX() + 0.5, p.getY(), p.getZ());
            p = p.mul(rotMat);
        }

        rotMat = new Mat4RotZ(hAngleIncrement);

        Point3D[] verticies = new Point3D[hSides * vSides];
        int[] indicies = new int[hSides * vSides * 4];

        for (int h = 0; h < hSides; h++) {
            for (int v = 0; v < vSides; v++) {
                int curVert = v + h * vSides;
                verticies[curVert] = pattern[v];
                pattern[v] = pattern[v].mul(rotMat);

                int curInd = curVert * 4;
                //vertical line
                indicies[curInd] = curVert;
                indicies[curInd + 1] = ((v + 1) % vSides) + h * vSides;

                //horizontal line
                indicies[curInd + 3] = curVert;
                indicies[curInd + 2] = v + ((h+1)%vSides) * vSides;
            }
        }

        this(new VertexBuffer(verticies), new IndexBuffer(indicies));
    }

    protected Torus(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        super(vertexBuffer, indexBuffer);
    }

    @Override
    public Shape[] getShapes() {
        return new Shape[]{
                BoxShape.centered(new Vec3D(0.5, 0., 0.), new Vec3D(0.5)),
                BoxShape.centered(new Vec3D(-0.5, 0., 0.), new Vec3D(0.5)),
                BoxShape.centered(new Vec3D(0., 0.5, 0.), new Vec3D(0.5)),
                BoxShape.centered(new Vec3D(0., -0.5, 0.), new Vec3D(0.5)),

                BoxShape.centered(new Vec3D(0.35, 0.35, 0.), new Vec3D(0.4, 0.4, 0.5)),
                BoxShape.centered(new Vec3D(-0.35, -0.35, 0.), new Vec3D(0.4, 0.4, 0.5)),
                BoxShape.centered(new Vec3D(-0.35, 0.35, 0.), new Vec3D(0.4, 0.4, 0.5)),
                BoxShape.centered(new Vec3D(0.35, -0.35, 0.), new Vec3D(0.4, 0.4, 0.5))
        };
    }
}

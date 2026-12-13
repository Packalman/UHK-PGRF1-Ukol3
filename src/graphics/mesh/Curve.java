package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.BoxShape;
import graphics.collision.Shape;
import transforms.Vec3D;

public abstract class Curve extends Solid {
    protected final int segments;

    public Curve(VertexBuffer vertexBuffer, int segments) {
        super(vertexBuffer, new IndexBuffer(getIndicies(segments)));
        if (segments < 1)
            throw new IllegalArgumentException();

        this.segments = segments;
    }

    protected static int[] getIndicies(int segments) {
        int[] indicies = new int[segments * 2];

        for (int i = 0; i < segments; i++) {
            indicies[i * 2] = i;
            indicies[i * 2 + 1] = i + 1;
        }

        return indicies;
    }

    public int getSegments() {
        return segments;
    }

    @Override
    public Shape[] getShapes() {
        var b = getVertexBuffer();
        int size = b.size();
        if (size<1)
            return new Shape[] { BoxShape.centered(new Vec3D(0.), new Vec3D(0.1)) };

        double minX, minY, minZ;
        minX = minY = minZ = Integer.MAX_VALUE;
        double maxX, maxY, maxZ;
        maxX = maxY = maxZ = Integer.MIN_VALUE;
        for (int i = 0; i < size; i++) {
            var v = b.get(i);
            double x = v.getX();
            double y = v.getY();
            double z = v.getZ();

            if (x < minX)
                minX = x;
            if (y < minY)
                minY = y;
            if (z < minZ)
                minZ = z;
            if (x > maxX)
                maxX = x;
            if (y > maxY)
                maxY = y;
            if (z > maxZ)
                maxZ = z;
        }

        return new Shape[] { BoxShape.fromTwoPoints(new Vec3D(minX, minY, minZ), new Vec3D(maxX, maxY, maxZ)) };
    }

    public abstract Curve withChangedDetail(int segments);
}

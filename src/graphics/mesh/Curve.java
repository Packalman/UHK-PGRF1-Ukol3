package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.BoxShape;

public abstract class Curve extends Solid {
    protected final int segments;

    public Curve(VertexBuffer vertexBuffer, int segments) {
        super(vertexBuffer, new IndexBuffer(getIndicies(segments)));
        if (segments < 1)
            throw new IllegalArgumentException();

        this.segments = segments;

        constructShapes(BoxShape.fromVertexBuffer(getVertexBuffer()));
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

    public abstract Curve withChangedDetail(int segments);
}

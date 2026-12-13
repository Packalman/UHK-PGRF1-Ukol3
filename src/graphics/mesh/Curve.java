package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;

public abstract class Curve extends Solid {
    protected final int segments;

    public Curve(VertexBuffer vertexBuffer, int segments) {
        super(vertexBuffer, new IndexBuffer(getIndicies(segments)));
        if (segments < 2)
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
}

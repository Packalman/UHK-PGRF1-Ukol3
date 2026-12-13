package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Lines extends Solid{
    public Lines(Point3D[] points){
        if (points.length < 2)
            throw new IllegalArgumentException("Not enough points for a line");

        int[] indicies = new int[points.length*2];

        for (int i = 0; i < indicies.length - 2; i+=2) {
            indicies[i] = i/2;
            indicies[i+1] = i/2+1;
        }

        this(new VertexBuffer(points), new IndexBuffer(indicies));
    }

    protected Lines(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        super(vertexBuffer, indexBuffer);
    }
}

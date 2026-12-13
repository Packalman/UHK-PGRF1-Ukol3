package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.collision.Shape;
import transforms.Mat4;
import transforms.Mat4Identity;

import java.awt.*;

public abstract class Solid {

    private final IndexBuffer indexBuffer;
    private final VertexBuffer vertexBuffer;

    private Shape[] shapes = new Shape[0];

    private Mat4 model;

    private Integer colorOverride;

    protected Solid(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        this.model = new Mat4Identity();

        if (vertexBuffer == null || indexBuffer == null) {
            throw new IllegalArgumentException("Solid buffers must not be null");
        }
        if (indexBuffer.size() % 2 != 0) {
            throw new IllegalArgumentException("Triangle index count must be divisible by three");
        }

        for (int i = 0; i < indexBuffer.size(); i++) {
            int vertexIndex = indexBuffer.get(i);
            if (vertexIndex < 0 || vertexIndex >= vertexBuffer.size()) {
                throw new IllegalArgumentException("Vertex index out of range: " + vertexIndex);
            }
        }

        this.vertexBuffer = vertexBuffer;
        this.indexBuffer = indexBuffer;
    }

    public IndexBuffer getIndexBuffer() {
        return indexBuffer;
    }

    public VertexBuffer getVertexBuffer() {
        return vertexBuffer;
    }

    public void setModelMatrix(Mat4 model){
        this.model = model;
    }

    public Mat4 getModelMatrix(){
        return this.model;
    }

    protected void constructShapes(Shape... shapes){
        this.shapes = shapes;
    }

    public final Shape[] getShapes(){
        return shapes;
    }

    public int getLineColor(int index){
        if (colorOverride!=null)
            return colorOverride;
        return Color.ORANGE.getRGB();
    }

    public void setColorOverride(Color yellow) {
        colorOverride = yellow.getRGB();
    }

    public void resetColorOverride() {
        colorOverride = null;
    }
}

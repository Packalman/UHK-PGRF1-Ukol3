package graphics.mesh;

import graphics.buffer.VertexBuffer;
import transforms.Point3D;

import java.util.function.Function;

public class ParameterCurve extends Curve {
    public ParameterCurve(int segments) {
        super(new VertexBuffer(getVertices(segments, (d)->Math.sin(d*Math.PI*16), (d)->Math.cos(d*Math.PI*16), (d)->d*3)), segments);
    }

    public static Point3D[] getVertices(int segments, Function<Double, Double> functionX, Function<Double, Double> functionY, Function<Double, Double> functionZ){
        Point3D[] vertices = new Point3D[segments + 1];
        for (int i = 0; i < vertices.length; i++) {
            double d = i/(double)segments;
            vertices[i] = new Point3D(functionX.apply(d), functionY.apply(d), functionZ.apply(d));
        }
        return vertices;
    }

    @Override
    public Curve withChangedDetail(int segments) {
        return new ParameterCurve(segments);
    }
}

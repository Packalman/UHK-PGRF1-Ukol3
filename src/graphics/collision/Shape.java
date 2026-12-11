package graphics.collision;

import transforms.Vec3D;

import java.util.Optional;

public abstract class Shape {
    protected final Vec3D offset;

    public Shape(Vec3D offset){
        this.offset = offset;
    }

    /// Returns distance or -1, if no collision occurred
    public Optional<Double> intersect(Vec3D startPos, Vec3D ray){
        return Optional.empty();
    }
}

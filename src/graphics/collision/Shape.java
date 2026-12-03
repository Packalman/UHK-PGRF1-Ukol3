package graphics.collision;

import transforms.Vec3D;

public abstract class Shape {
    protected final Vec3D offset;

    public Shape(Vec3D offset){
        this.offset = offset;
    }

    public boolean intersect(Vec3D startPos, Vec3D ray){
        return false;
    }
}

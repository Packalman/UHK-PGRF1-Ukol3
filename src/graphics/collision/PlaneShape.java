package graphics.collision;

import transforms.Vec2D;
import transforms.Vec3D;

import java.util.Optional;

public class PlaneShape extends Shape{
    private final double sizeX, sizeY;
    public PlaneShape(Vec3D offset, double sizeX, double sizeY) {
        super(offset);
        this.sizeX = sizeX;
        this.sizeY = sizeY;
    }

    @Override
    public Optional<Double> intersect(Vec3D startPos, Vec3D ray) {
        if (ray.getZ()!=0) {
            var intersect = Plane.intersectXY(ray, -startPos.getZ() + offset.getZ());
            intersect = intersect.sub(new Vec2D(offset.getX(), offset.getY()));
            intersect = intersect.add(new Vec2D(startPos.getX(), startPos.getY()));

            if (intersect.getX() >= 0 && intersect.getX() <= sizeX && intersect.getY() >= 0 && intersect.getY() <= sizeY) {
                return Optional.of(1.);
            }
        }

        return super.intersect(startPos, ray);
    }
}

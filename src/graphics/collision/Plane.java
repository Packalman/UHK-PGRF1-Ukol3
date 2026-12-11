package graphics.collision;

import transforms.Vec2D;
import transforms.Vec3D;

public class Plane {
    public static Vec2D intersectXY(Vec3D ray, double planeZOffset) {
        double x = ray.getX();
        double y = ray.getY();
        double z = ray.getZ();

        if (z == 0) {
            throw new IllegalArgumentException("Z axis increment is zero");
        }

        double mul = planeZOffset / z;

        return new Vec2D(x * mul, y * mul);
    }

    public static Vec2D intersectXZ(Vec3D ray, double planeYOffset) {
        double x = ray.getX();
        double y = ray.getY();
        double z = ray.getZ();

        if (y == 0) {
            throw new IllegalArgumentException("Y axis increment is zero");
        }

        double mul = planeYOffset / y;

        return new Vec2D(x * mul, z * mul);
    }

    public static Vec2D intersectYZ(Vec3D ray, double planeXOffset) {
        double x = ray.getX();
        double y = ray.getY();
        double z = ray.getZ();

        if (x == 0) {
            throw new IllegalArgumentException("X axis increment is zero");
        }

        double mul = planeXOffset / x;

        return new Vec2D(y * mul, z * mul);
    }
}

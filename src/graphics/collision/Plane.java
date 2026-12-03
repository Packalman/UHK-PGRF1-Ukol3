package graphics.collision;

import transforms.Vec3D;

public class Plane {
    public static Vec3D intersectXY(Vec3D ray, double planeZOffset) {
        double x = ray.getX();
        double y = ray.getY();
        double z = ray.getZ();

        if (z == 0) {
            throw new IllegalArgumentException("Z axis increment is zero");
        }

        double mul = planeZOffset / z;

        return new Vec3D(x * mul, y * mul, planeZOffset);
    }

    public static Vec3D intersectXZ(Vec3D ray, double planeYOffset) {
        double x = ray.getX();
        double y = ray.getY();
        double z = ray.getZ();

        if (y == 0) {
            throw new IllegalArgumentException("Y axis increment is zero");
        }

        double mul = planeYOffset / y;

        return new Vec3D(x * mul, planeYOffset, z * mul);
    }

    public static Vec3D intersectYZ(Vec3D ray, double planeXOffset) {
        double x = ray.getX();
        double y = ray.getY();
        double z = ray.getZ();

        if (x == 0) {
            throw new IllegalArgumentException("X axis increment is zero");
        }

        double mul = planeXOffset / x;

        return new Vec3D(planeXOffset, y * mul, z * mul);
    }
}

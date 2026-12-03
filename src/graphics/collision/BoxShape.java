package graphics.collision;

import transforms.Vec3D;

public class BoxShape extends Shape {
    private final Vec3D size;
    public BoxShape(Vec3D offset, Vec3D size){
        super(offset);
        this.size = size;
    }

    // TODO: return distance instead
    /// This method expects `startPos` and `ray` in local space.
    /// It is needed to firstly convert the vectors from world space.
    @Override
    public boolean intersect(Vec3D startPos, Vec3D ray) {
        double s1 = startPos.getX() - offset.getX();
        double s2 = startPos.getY() - offset.getY();
        double s3 = startPos.getZ() - offset.getZ();

        int standing1 = getXStanding(s1);
        int standing2 = getYStanding(s2);
        int standing3 = getZStanding(s3);

        if (standing1 == 0 && standing2 == 0 && standing3 == 0)
            return true;

        double r1 = ray.getX();
        double r2 = ray.getY();
        double r3 = ray.getZ();

        double distance = -1;
        if (r1!=0) {
            Vec3D intersect = new Vec3D(-1, -1, -1);
            if (r1>0 && s1 < 0){
                intersect = Plane.intersectYZ(ray, -s1);
            }
            else if (s1 > size.getX()){
                intersect = Plane.intersectYZ(ray, size.getX() - s1);
            }
            intersect = intersect.add(new Vec3D(0, s2, s3));

            if (intersect.getY() >= 0 && intersect.getZ() >= 0 && intersect.getY() <= size.getY() && intersect.getZ() <= size.getZ())
            {
                //TODO: fix wrong distance calculation
                double d = intersect.length();
                if (distance == -1 || d < distance)
                    distance = d;
            }
        }
        if (r2!=0) {
            Vec3D intersect = new Vec3D(-1, -1, -1);
            if (r2 > 0 && s2 < 0){
                intersect = Plane.intersectXZ(ray, -s2);
            }
            else if (s2 > size.getY()){
                intersect = Plane.intersectXZ(ray, size.getY() - s2);
            }
            intersect = intersect.add(new Vec3D(s1, 0, s3));

            if (intersect.getX() >= 0 && intersect.getZ() >= 0 && intersect.getX() <= size.getX() && intersect.getZ() <= size.getZ())
            {
                double d = intersect.length();
                if (distance == -1 || d < distance)
                    distance = d;
            }
        }
        if (r3!=0) {
            Vec3D intersect = new Vec3D(-1, -1, -1);
            if (r3 > 0 && s3 < 0){
                intersect = Plane.intersectXY(ray, -s3);
            }
            else if (s3 > size.getZ()){
                intersect = Plane.intersectXY(ray, size.getZ() - s3);
            }
            intersect = intersect.add(new Vec3D(s1, s2, 0));

            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getX() && intersect.getY() <= size.getY())
            {
                double d = intersect.length();
                if (distance == -1 || d < distance)
                    distance = d;
            }
        }
        if (distance>=0)
            return true;

        return super.intersect(startPos, ray);
    }

    private int getXStanding(double x){
        return getStanding(size.getX(), x);
    }

    private int getYStanding(double y){
        return getStanding(size.getY(), y);
    }

    private int getZStanding(double z){
        return getStanding(size.getZ(), z);
    }

    private int getStanding(double size, double coordinate){
        if (coordinate<0)
            return -1;
        if (coordinate>size)
            return 1;
        return 0;
    }
}

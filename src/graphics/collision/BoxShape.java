package graphics.collision;

import transforms.Vec2D;
import transforms.Vec3D;

import java.util.Optional;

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
    public Optional<Double> intersect(Vec3D startPos, Vec3D ray) {
        double startX = startPos.getX() - offset.getX();
        double startY = startPos.getY() - offset.getY();
        double startZ = startPos.getZ() - offset.getZ();

        int standing1 = getXStanding(startX);
        int standing2 = getYStanding(startY);
        int standing3 = getZStanding(startZ);

        if (standing1 == 0 && standing2 == 0 && standing3 == 0)
            return Optional.of(0d);

        double directionX = ray.getX();
        double directionY = ray.getY();
        double directionZ = ray.getZ();

        double distance = Integer.MAX_VALUE;
        boolean hit = false;
        //Local to camera
        Vec3D hitPoint = new Vec3D();
        //YZ plane
        if (directionX > 0 && standing1 == -1) {
            Vec2D intersect = Plane.intersectYZ(ray, -startX).add(new Vec2D(startY, startZ));
            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getY() && intersect.getY() <= size.getZ()) {
                hitPoint = new Vec3D(offset.getX(), intersect.getX() + offset.getY(), intersect.getY() + offset.getZ()).sub(startPos);
                distance = hitPoint.length();
                hit = true;
            }
        }
        if (directionX < 0 && standing1 == 1){
            Vec2D intersect = Plane.intersectYZ(ray, size.getX() - startX).add(new Vec2D(startY, startZ));
            //System.out.println("Intersect form the other side!");
            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getY() && intersect.getY() <= size.getZ()){
                var h = new Vec3D(offset.getX(), intersect.getX() + offset.getY(), intersect.getY() + offset.getZ()).sub(startPos);
                var d = h.length();

                if (d < distance){
                    distance = d;
                    hitPoint = h;
                    hit = true;
                }
            }
        }

        //XZ plane
        if (directionY > 0 && standing2 == -1) {
            Vec2D intersect = Plane.intersectXZ(ray, -startY).add(new Vec2D(startX, startZ));
            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getX() && intersect.getY() <= size.getZ()) {
                var h = new Vec3D(intersect.getX() + offset.getX(), offset.getY(), intersect.getY() + offset.getZ()).sub(startPos);
                var d = h.length();
                if (d < distance){
                    distance = d;
                    hitPoint = h;
                    hit = true;
                }
            }
        }
        if (directionY < 0 && standing2 == 1){
            Vec2D intersect = Plane.intersectXZ(ray, size.getY() - startY).add(new Vec2D(startX, startZ));
            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getX() && intersect.getY() <= size.getZ()){
                var h = new Vec3D(intersect.getX() + offset.getX(), offset.getY(), intersect.getY() + offset.getZ()).sub(startPos);
                var d = h.length();
                if (d < distance){
                    distance = d;
                    hitPoint = h;
                    hit = true;
                }
            }
        }

        //XY plane
        if (directionZ > 0 && standing3 == -1) {
            Vec2D intersect = Plane.intersectXY(ray, -startZ).add(new Vec2D(startX, startY));
            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getX() && intersect.getY() <= size.getY()) {
                var h = new Vec3D(intersect.getX() + offset.getX(), intersect.getY() + offset.getY(), offset.getZ()).sub(startPos);
                var d = h.length();
                if (d < distance){
                    distance = d;
                    hitPoint = h;
                    hit = true;
                }
            }
        }
        if (directionZ < 0 && standing3 == 1){
            Vec2D intersect = Plane.intersectXY(ray, size.getZ() - startZ).add(new Vec2D(startX, startY));
            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getX() && intersect.getY() <= size.getY()){
                var h = new Vec3D(offset.getX(), intersect.getX() + offset.getY(), intersect.getY() + offset.getZ()).sub(startPos);
                var d = h.length();
                if (d < distance){
                    distance = d;
                    hitPoint = h;
                    hit = true;
                }
            }
        }
        if (hit){
            //System.out.printf("%s, %s\n", distance, hitPoint);
            return Optional.of(distance);
        }
        return super.intersect(startPos, ray);


        /*
        if (directionX!=0) {
            Vec2D intersect = new Vec2D(-1);
            if (directionX>0 && startX < 0){
                intersect = Plane.intersectYZ(ray, -startX);
            }
            else if (startX > size.getX()){
                intersect = Plane.intersectYZ(ray, size.getX() - startX);
            }
            intersect = intersect.add(new Vec2D(startY, startZ));
            System.out.println(intersect);
            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getY() && intersect.getY() <= size.getZ())
            {
                //TODO: fix wrong distance calculation
                //double d = ;
                //if (distance == -1 || d < distance)
                hitPoint = new Vec3D(0, intersect.getX(), intersect.getY());

                distance = 1;
            }
        }
        if (directionY!=0) {
            Vec2D intersect = new Vec2D(-1);
            if (directionY > 0 && startY < 0){
                intersect = Plane.intersectXZ(ray, -startY);
            }
            else if (startY > size.getY()){
                intersect = Plane.intersectXZ(ray, size.getY() - startY);
            }
            intersect = intersect.add(new Vec2D(startX, startZ));

            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getX() && intersect.getY() <= size.getZ())
            {
                double d = intersect.length();
                if (distance == -1 || d < distance)
                    distance = d;
            }
        }
        if (directionZ!=0) {
            Vec2D intersect = new Vec2D(-1);
            if (directionZ > 0 && startZ < 0){
                intersect = Plane.intersectXY(ray, -startZ);
            }
            else if (startZ > size.getZ()){
                intersect = Plane.intersectXY(ray, size.getZ() - startZ);
            }
            intersect = intersect.add(new Vec2D(startX, startY));

            if (intersect.getX() >= 0 && intersect.getY() >= 0 && intersect.getX() <= size.getX() && intersect.getY() <= size.getY())
            {
                double d = intersect.length();
                if (distance == -1 || d < distance)
                    distance = d;
            }
        }

        System.out.println(distance);
        if (distance>=0)
            return distance;

        return super.intersect(startPos, ray);*/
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

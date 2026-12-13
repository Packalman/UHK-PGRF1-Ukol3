package graphics.collision;

import graphics.buffer.VertexBuffer;
import transforms.Point3D;
import transforms.Vec2D;
import transforms.Vec3D;

import java.util.Optional;

public class BoxShape extends Shape {
    private final Vec3D size;
    public BoxShape(Vec3D offset, Vec3D size){
        super(offset);
        this.size = size;
    }

    public static BoxShape fromTwoPoints(Vec3D a, Vec3D b){
        Vec3D min = new Vec3D(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));

        Vec3D size = new Vec3D(
                Math.abs(a.getX()-b.getX()),
                Math.abs(a.getY()-b.getY()),
                Math.abs(a.getZ()-b.getZ())
        );

        return new BoxShape(min, size);
    }

    public static BoxShape centered(Vec3D offset, Vec3D size){
        return new BoxShape(offset.sub(size.mul(0.5)), size);
    }

    public static BoxShape fromVertexBuffer(VertexBuffer vertexBuffer){
        int size = vertexBuffer.size();
        if (size<1)
            return BoxShape.centered(new Vec3D(0.), new Vec3D(0.1));

        double minX, minY, minZ;
        minX = minY = minZ = Integer.MAX_VALUE;
        double maxX, maxY, maxZ;
        maxX = maxY = maxZ = Integer.MIN_VALUE;
        for (int i = 0; i < size; i++) {
            var v = vertexBuffer.get(i);
            double x = v.getX();
            double y = v.getY();
            double z = v.getZ();

            if (x < minX)
                minX = x;
            if (y < minY)
                minY = y;
            if (z < minZ)
                minZ = z;
            if (x > maxX)
                maxX = x;
            if (y > maxY)
                maxY = y;
            if (z > maxZ)
                maxZ = z;
        }

        return BoxShape.fromTwoPoints(new Vec3D(minX, minY, minZ), new Vec3D(maxX, maxY, maxZ));
    }

    /// This method expects `startPos` and `ray` in local space.
    /// It is needed to firstly convert the vectors from world space to use this method.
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
            return Optional.of(distance);
        }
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

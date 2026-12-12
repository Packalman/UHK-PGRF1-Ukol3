package graphics.collision;

import graphics.world_object.WorldObject;
import transforms.Camera;
import transforms.Vec2D;
import transforms.Vec3D;

import java.util.Optional;

public class Raycaster {
    //TODO: return WorldObject instead (as Optional)
    public static Optional<WorldObject> cast(Iterable<? extends WorldObject> worldObjects, Vec3D worldPos, Vec3D direction){
        double distance = -1;
        WorldObject nearestObject = null;

        for (var o : worldObjects){
            var r = o.getRaycastHit(worldPos, direction);
            if (r.isPresent() && (distance==-1 || r.get() < distance)){
                distance = r.get();
                nearestObject = o;
            }
        }

        if (distance==-1)
            return Optional.empty();
        return Optional.of(nearestObject);
    }

    public static Optional<WorldObject> castScreenSingle(Iterable<? extends WorldObject> worldObjects, Camera camera, Vec2D screenPos, Vec2D screenSize, double angleRangeX, double angleRangeY){
        var up = camera.getUpVector();
        var right = camera.getRightVector();
        var forward = camera.getViewVector();

        //I have: vertical angle + distance (1) -> vertical distance
        //Up right vector ranges
        double maxX = Math.sin(angleRangeX/2.)/Math.cos(angleRangeX/2.);
        double maxY = Math.sin(angleRangeY/2.)/Math.cos(angleRangeY/2.);

        var halfScreenSize = screenSize.mul(0.5);
        var centerMousePos = screenPos.sub(halfScreenSize);
        centerMousePos = new Vec2D(centerMousePos.getX(), -centerMousePos.getY());

        double dx = maxX/halfScreenSize.getX()*centerMousePos.getX();
        double dy = maxY/halfScreenSize.getY()*centerMousePos.getY();

        Vec3D dir = forward.add(up.mul(dy)).add(right.mul(dx));

        return cast(worldObjects, camera.getEye(), dir);
    }

    public static boolean[] castScreenAll(Iterable<? extends WorldObject> worldObjects, Camera camera, Vec2D screenSize, double angleRangeX, double angleRangeY){
        int sizeX = (int)screenSize.getX();
        int sizeY = (int) screenSize.getY();
        boolean[] distanceBuffer = new boolean[sizeX*sizeY];

        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                var r = castScreenSingle(worldObjects, camera, new Vec2D(x, y), screenSize, angleRangeX, angleRangeY);
                distanceBuffer[x + y*sizeX] = r.isPresent();
            }
        }

        return distanceBuffer;
    }
}

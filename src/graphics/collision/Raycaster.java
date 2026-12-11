package graphics.collision;

import graphics.world_object.WorldObject;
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
}

package graphics.collision;

import graphics.world_object.WorldObject;
import transforms.Vec3D;

public class Raycaster {
    //TODO: return WorldObject instead (as Optional)
    public static boolean cast(Iterable<? extends WorldObject> worldObjects, Vec3D worldPos, Vec3D direction){
        for (var o : worldObjects){
            if (o.getRaycastHit(worldPos, direction)){
                return true;
            }
        }
        return false;
    }
}

package graphics.world_object;

import graphics.mesh.Solid;
import transforms.*;

public class WorldObject {
    private final Solid solid;
    private Vec3D position;
    //             Z    Y      X
    private double yaw, pitch, roll;

    public WorldObject(Solid solid){
        this(solid, new Vec3D());
    }

    public WorldObject(Solid solid, double x, double y, double z){
        this(solid, new Vec3D(x, y, z), 0, 0, 0);
    }

    public WorldObject(Solid solid, Vec3D position){
        this(solid, position, 0, 0, 0);
    }

    public WorldObject(Solid solid, Vec3D position, double yaw, double pitch, double roll){
        this.solid = solid;
        this.position = position;
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
    }

    public Solid getSolid(){
        return this.solid;
    }

    public Mat4 getWorldMatrix(){
        return getRotationMatrix().mul(getPosMatrix());
    }

    private Mat4 getRotationMatrix(){
        return new Mat4RotX(roll)
                .mul(new Mat4RotY(pitch))
                .mul(new Mat4RotZ(yaw));
    }

    private Mat4 getPosMatrix(){
        return new Mat4Transl(position);
    }

    public boolean getRaycastHit(Vec3D worldPos, Vec3D direction){
        var shapes = solid.getShapes();

        var _inversePos = getPosMatrix().inverse();
        var _inverseRot = getRotationMatrix().inverse();
        if (_inversePos.isEmpty() ||_inverseRot.isEmpty())
            return false;
        Mat4 inversePos = _inversePos.get();
        Mat4 inverseRot = _inverseRot.get();

        Vec3D localPos = new Point3D(worldPos).mul(inversePos).ignoreW();
        Vec3D localDirection = direction;//new Point3D(direction).mul(inverseRot).ignoreW();

        for (int i = 0; i < shapes.length; i++) {
            if (shapes[i].intersect(localPos, localDirection))
                return true;
        }

        return false;
    }
}

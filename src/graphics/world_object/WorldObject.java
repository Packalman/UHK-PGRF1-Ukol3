package graphics.world_object;

import graphics.mesh.Solid;
import transforms.*;

import java.awt.*;
import java.util.Optional;

public class WorldObject {
    private final Solid solid;
    private Vec3D position;
    //             Z    Y      X
    private double yaw, pitch, roll;

    private boolean hover, focus;

    public WorldObject(Solid solid) {
        this(solid, new Vec3D());
    }

    public WorldObject(Solid solid, double x, double y, double z) {
        this(solid, new Vec3D(x, y, z), 0, 0, 0);
    }

    public WorldObject(Solid solid, Vec3D position) {
        this(solid, position, 0, 0, 0);
    }

    public WorldObject(Solid solid, Vec3D position, double yaw, double pitch, double roll) {
        this.solid = solid;
        this.position = position;
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
    }

    public Solid getSolid() {
        return this.solid;
    }

    public Mat4 getWorldMatrix() {
        return getRotationMatrix().mul(getPosMatrix());
    }

    private Mat4 getRotationMatrix() {
        return new Mat4RotX(roll)
                .mul(new Mat4RotY(pitch))
                .mul(new Mat4RotZ(yaw));
    }

    private Mat4 getPosMatrix() {
        return new Mat4Transl(position);
    }

    public void setPosition(Vec3D position) {
        this.position = position;
    }

    public void setFocus(boolean focus) {
        this.focus = focus;
        updateColorOverride();
    }

    public void setHover(boolean hover) {
        this.hover = hover;
        updateColorOverride();
    }

    private void updateColorOverride() {
        if (focus) {
            if (hover) {
                solid.setColorOverride(Color.GREEN);
            } else {
                solid.setColorOverride(Color.YELLOW);
            }
        } else {
            if (hover) {
                solid.setColorOverride(Color.RED);
            } else {
                solid.resetColorOverride();
            }
        }
    }

    public Optional<Double> getRaycastHit(Vec3D worldPos, Vec3D direction) {
        var shapes = solid.getShapes();
        Vec3D localPos = worldPos.sub(this.position);

        double distance = -1;
        for (int i = 0; i < shapes.length; i++) {
            var r = shapes[i].intersect(localPos, direction);


            if (r.isPresent() && (distance == -1 || r.get() < distance)) {
                distance = r.get();
            }
        }

        if (distance == -1)
            return Optional.empty();
        return Optional.of(distance);
    }
}

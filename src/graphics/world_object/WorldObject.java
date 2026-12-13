package graphics.world_object;

import graphics.mesh.BicubicArea;
import graphics.mesh.Curve;
import graphics.mesh.Solid;
import transforms.*;
import view.gui.Sidebar;

import java.awt.*;
import java.util.Optional;

public class WorldObject implements Sidebar.SidebarUpdateListener {
    private Solid solid;
    private final Sidebar sidebar;
    private Vec3D position;
    private Vec3D scale;

    private Mat4 worldMatrix;
    private Mat4 positionMatrix, inversePositionMatrix;
    private Mat4 scaleMatrix, inverseScaleMatrix;
    private Mat4 rotationMatrix, inverseRotationMatrix;
    //             Z    Y      X
    private double yaw, pitch, roll;

    private boolean hover, focus;

    public WorldObject(Solid solid, Sidebar sidebar) {
        this(solid, new Vec3D(), sidebar);
    }

    public WorldObject(Solid solid, double x, double y, double z, Sidebar sidebar) {
        this(solid, new Vec3D(x, y, z), 0, 0, 0, sidebar);
    }

    public WorldObject(Solid solid, Vec3D position, Sidebar sidebar) {
        this(solid, position, 0, 0, 0, sidebar);
    }

    public WorldObject(Solid solid, Vec3D position, double yaw, double pitch, double roll, Sidebar sidebar) {
        this.solid = solid;
        this.position = position;
        this.scale = new Vec3D(1.);
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
        this.sidebar = sidebar;
        reconstructMatrices();
    }

    public Solid getSolid() {
        return this.solid;
    }

    private void reconstructMatrices(){
        positionMatrix = new Mat4Transl(position);
        inversePositionMatrix = new Mat4Transl(position.mul(-1));

        rotationMatrix = new Mat4RotX(roll)
                .mul(new Mat4RotY(pitch))
                .mul(new Mat4RotZ(yaw));
        inverseRotationMatrix = rotationMatrix.inverse().get();

        scaleMatrix = new Mat4Scale(scale);
        inverseScaleMatrix = scaleMatrix.inverse().get();

        worldMatrix = scaleMatrix.mul(rotationMatrix).mul(positionMatrix);
    }

    public Mat4 getWorldMatrix() {
        return worldMatrix;
    }

    private Mat4 getRotationMatrix() {
        return new Mat4RotX(roll)
                .mul(new Mat4RotY(pitch))
                .mul(new Mat4RotZ(yaw));
    }

    private Mat4 getPosMatrix() {
        return new Mat4Transl(position);
    }

    private Mat4 getScaleMatrix() {
        return new Mat4Scale(scale);
    }

    public void setPosition(Vec3D position) {
        this.position = position;
        reconstructMatrices();
    }

    public void setScale(Vec3D scale) {
        this.scale = scale;
        reconstructMatrices();
    }

    public void setRotation(Vec3D rotation) {
        yaw = rotation.getX();
        pitch = rotation.getY();
        roll = rotation.getZ();
        reconstructMatrices();
    }

    public Vec3D getPosition() {
        return position;
    }

    public Vec3D getScale() {
        return scale;
    }

    public Vec3D getRotation() {
        return new Vec3D(yaw, pitch, roll);
    }

    public void setFocus(boolean focus) {
        this.focus = focus;
        updateColorOverride();
        if (focus){
            sidebar.getPosXTextArea().setText(String.valueOf(position.getX()));
            sidebar.getPosYTextArea().setText(String.valueOf(position.getY()));
            sidebar.getPosZTextArea().setText(String.valueOf(position.getZ()));

            sidebar.getScaleXTextArea().setText(String.valueOf(scale.getX()));
            sidebar.getScaleYTextArea().setText(String.valueOf(scale.getY()));
            sidebar.getScaleZTextArea().setText(String.valueOf(scale.getZ()));

            sidebar.getRotYawTextArea().setText(String.valueOf(yaw/Math.PI*180.));
            sidebar.getRotPitchTextArea().setText(String.valueOf(pitch/Math.PI*180.));
            sidebar.getRotRollTextArea().setText(String.valueOf(roll/Math.PI*180.));

            if (solid instanceof Curve curve){
                sidebar.getCurveDetailTextArea().setText(String.valueOf(curve.getSegments()));
            }

            if (solid instanceof BicubicArea bicubicArea){
                sidebar.getCurveDetailTextArea().setText(String.valueOf(bicubicArea.getDetail()));
            }

            sidebar.addListener(this);
        }
        else
            sidebar.removeListener(this);
    }

    @Override
    public void sidebarUpdated() {
        try{
            this.position = new Vec3D(
                    Double.parseDouble(sidebar.getPosXTextArea().getText()),
                    Double.parseDouble(sidebar.getPosYTextArea().getText()),
                    Double.parseDouble(sidebar.getPosZTextArea().getText()));

            this.scale = new Vec3D(
                    Double.parseDouble(sidebar.getScaleXTextArea().getText()),
                    Double.parseDouble(sidebar.getScaleYTextArea().getText()),
                    Double.parseDouble(sidebar.getScaleZTextArea().getText()));

            //Conversion from degrees to radians
            this.yaw = Double.parseDouble(sidebar.getRotYawTextArea().getText())/180.*Math.PI;
            this.pitch = Double.parseDouble(sidebar.getRotPitchTextArea().getText())/180.*Math.PI;
            this.roll = Double.parseDouble(sidebar.getRotRollTextArea().getText())/180.*Math.PI;

            if (solid instanceof Curve curve){
                this.solid = curve.withChangedDetail(Integer.parseInt(sidebar.getCurveDetailTextArea().getText()));
            }

            if (solid instanceof BicubicArea bicubicArea){
                this.solid = bicubicArea.withChangedDetail(Integer.parseInt(sidebar.getCurveDetailTextArea().getText()));
            }

            reconstructMatrices();
        }catch (Exception e){
            throw new IllegalStateException(e);
        }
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
                solid.setColorOverride(new Color(0, 166, 83));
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

        localPos = new Point3D(localPos).mul(inverseRotationMatrix).mul(inverseScaleMatrix).ignoreW();
        direction = new Point3D(direction).mul(inverseRotationMatrix).mul(inverseScaleMatrix).ignoreW();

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

package graphics.animation;

import graphics.world_object.WorldObject;
import transforms.Vec3D;

import java.util.ArrayList;
import java.util.List;

public class Animation {
    private final WorldObject worldObject;

    private final double length;
    private final boolean repeats;

    private double currentTime = 0.;
    private boolean playing = false;

    //Keyframes ordered in time
    private List<KeyFrame> keyFrames = new ArrayList<>();

    public Animation(double length, boolean repeats, WorldObject worldObject){
        if (length < 0)
            throw new IllegalArgumentException("Time can not be negative value");

        this.length = length;
        this.repeats = repeats;

        this.worldObject = worldObject;
    }

    public void start() {
        currentTime = 0.;
        playing = true;
    }

    public void stop() {
        playing = false;
    }

    public void resume() {
        playing = true;
    }

    public void tick(double delta){
        if (playing){
            currentTime += delta;
            if (repeats)
                currentTime = currentTime % length;

            var prev = getPreviousKeyFrame(currentTime);
            var next = getNextKeyFrame(currentTime);

            if (prev != null && next != null) {
                double dt = (currentTime - prev.time) / (next.time - prev.time);
                tickBetweenFrames(prev, next, dt);
            }
            if (prev == null && next != null) {
                tickBetweenFrames(next, next, 0);
            }
            if (next == null && prev != null){
                tickBetweenFrames(prev, prev, 0);
            }
        }
    }

    /// @param rate <-1;1>
    private void tickBetweenFrames(KeyFrame from, KeyFrame to, double rate) {
        var frame = from.multiply(1.-rate).add(to.multiply(rate));
        worldObject.setScale(frame.scale);
        worldObject.setPosition(frame.pos);
        worldObject.setRotation(frame.rotation);
    }

    /// This method can produce unpredictability based on starting position, which can be modified
    public void insertKeyFrame(double time) {
        insertKeyFrame(time, worldObject.getPosition(), worldObject.getScale(), worldObject.getRotation());
    }

    public void insertKeyFrame(double time, Vec3D pos, Vec3D scale, Vec3D rotation) {
        if (time < 0)
            throw new IllegalArgumentException("Time can not be negative value");

        var prev = getPreviousKeyFrame(time);
        var next = getNextKeyFrame(time);

        var keyFrame = new KeyFrame(time, pos, scale, rotation);

        if (prev == null) {// at start
            keyFrames.addFirst(keyFrame);
        } else if (next == null) {// at end
            keyFrames.addLast(keyFrame);
        }
        else {// in the middle
            keyFrames.add(keyFrames.indexOf(next), keyFrame);
        }
    }

    private KeyFrame getPreviousKeyFrame(double time) {
        for (int i = keyFrames.size()-1; i >= 0; i--) {
            var f = keyFrames.get(i);
            if (f.time < time){
                return f;
            }
        }

        // no previous frame
        return null;
    }

    private KeyFrame getNextKeyFrame(double time) {
        for (int i = 0; i < keyFrames.size(); i++) {
            var f = keyFrames.get(i);
            if (f.time > time)
                return f;
        }

        return  null;
    }

    private record KeyFrame(double time, Vec3D pos, Vec3D scale, Vec3D rotation) {
        private KeyFrame multiply(double d){
            return new KeyFrame(time, pos.mul(d), scale.mul(d), rotation.mul(d));
        }

        private KeyFrame add(KeyFrame secondKeyframe){
            return new KeyFrame(time, pos.add(secondKeyframe.pos), scale.add(secondKeyframe.scale), rotation.add(secondKeyframe.rotation));
        }
    }
}

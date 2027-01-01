package wtf.loam.mod.feature.anticheat;

/** State of a player at one tick. */
class PositionSample {
    double x;
    double y;
    double z;
    double prevX;
    double prevY;
    double prevZ;
    double motionX;
    double motionY;
    double motionZ;
    float yaw;
    float pitch;
    float prevYaw;
    float prevPitch;
    boolean onGround;
    boolean sprinting;
    int hurtTime;
    long worldTime;
    long systemTime;

    private PositionSample() {
    }

    double getDeltaX() {
        return this.x - this.prevX;
    }

    double getDeltaZ() {
        return this.z - this.prevZ;
    }

    PositionSample(ConstructorMarker marker) {
        this();
    }
}

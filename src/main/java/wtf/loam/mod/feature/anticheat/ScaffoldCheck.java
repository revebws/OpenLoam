package wtf.loam.mod.feature.anticheat;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

/** Detects players that sprint away from where they look, holding a block (Scaffold B) or a weapon. */
public class ScaffoldCheck {
    private static final Minecraft minecraft = Minecraft.getMinecraft();
    private final Map<UUID, Deque<PositionSample>> samples = new HashMap<>();
    private static long gameStartTime = -1L;
    private int violationStreak = 0;
    private long lastViolationTick = 0L;
    private double violationLevel = 0.0;
    private boolean weaponFlagged = false;
    private boolean blockFlagged = false;

    public void update(EntityPlayer entityPlayer) {
        if (entityPlayer != minecraft.thePlayer && entityPlayer.ridingEntity == null && System.currentTimeMillis() - gameStartTime >= 10000L) {
            this.recordSample(entityPlayer);
            PositionSample sample = this.getLatestSample(entityPlayer);
            PositionSample previousSample = this.getPreviousSample(entityPlayer);
            if (sample != null && previousSample != null) {
                boolean sprinting = sample.sprinting;
                boolean onGround = sample.onGround;
                double deltaX = sample.getDeltaX();
                double deltaZ = sample.getDeltaZ();
                double speed = Math.max(Math.abs(deltaX), Math.abs(deltaZ));
                double moveAngle = this.getMoveAngle(deltaX, deltaZ, sample.yaw);
                long totalWorldTime = minecraft.theWorld.getTotalWorldTime();
                // sprinting sideways or backwards is impossible in vanilla
                if (sprinting && onGround && Math.abs(moveAngle) > 105.0 && speed >= 0.2) {
                    ItemStack itemStack = entityPlayer.getHeldItem();
                    boolean holdingBlock = itemStack != null && itemStack.getItem() instanceof ItemBlock;
                    boolean holdingWeapon = itemStack != null && (itemStack.getItem() instanceof ItemSword || itemStack.getItem() instanceof ItemAxe);
                    boolean lookingDown = sample.pitch > 30.0F;
                    if (!holdingBlock && !holdingWeapon) {
                        return;
                    }

                    double angleExcess = Math.abs(Math.abs(moveAngle) - 90.0) / 90.0;
                    double speedExcess = Math.max(0.0, Math.min((speed - 0.2) / 0.3, 1.0));
                    double angleWeight = Math.abs(moveAngle) > 160.0 ? 2.0 : Math.abs(moveAngle) > 120.0 ? 1.5 : 1.0;
                    double speedFactor = 1.0 + speedExcess * 0.5;
                    double angleFactor = 1.0 + angleExcess * 0.5;
                    if (totalWorldTime - this.lastViolationTick < 40L) {
                        this.violationStreak++;
                    } else {
                        this.violationStreak = 0;
                    }

                    this.lastViolationTick = totalWorldTime;
                    double violation = angleWeight * speedFactor * angleFactor * (1.0 + Math.min(this.violationStreak, 5) * 0.2);
                    this.violationLevel += violation;
                    if (this.violationLevel > 18.0) {
                        if (holdingBlock && lookingDown) {
                            this.blockFlagged = true;
                        } else if (holdingWeapon) {
                            this.weaponFlagged = true;
                        }
                    }
                } else {
                    if (this.violationLevel > 0.0) {
                        this.violationLevel -= this.violationLevel > 8.0 ? 0.75 : this.violationLevel > 4.8 ? 0.6 : 0.4;
                        if (this.violationLevel < 0.0) {
                            this.violationLevel = 0.0;
                        }
                    }

                    if (this.violationLevel <= 2.4 && totalWorldTime - this.lastViolationTick > 60L) {
                        this.violationStreak = 0;
                    }
                }
            }
        }
    }

    public boolean isWeaponFlagged() {
        return this.weaponFlagged;
    }

    public boolean isBlockFlagged() {
        return this.blockFlagged;
    }

    public void reset() {
        this.weaponFlagged = false;
        this.blockFlagged = false;
        this.violationLevel = 0.0;
        this.violationStreak = 0;
    }

    private void recordSample(EntityPlayer entityPlayer) {
        Deque<PositionSample> deque = this.samples.computeIfAbsent(entityPlayer.getUniqueID(), key -> new ArrayDeque<>(8));
        PositionSample positionSample = new PositionSample(null);
        positionSample.x = entityPlayer.posX;
        positionSample.y = entityPlayer.posY;
        positionSample.z = entityPlayer.posZ;
        positionSample.prevX = entityPlayer.prevPosX;
        positionSample.prevY = entityPlayer.prevPosY;
        positionSample.prevZ = entityPlayer.prevPosZ;
        positionSample.motionX = entityPlayer.motionX;
        positionSample.motionY = entityPlayer.motionY;
        positionSample.motionZ = entityPlayer.motionZ;
        positionSample.yaw = entityPlayer.rotationYaw;
        positionSample.pitch = entityPlayer.rotationPitch;
        positionSample.prevYaw = entityPlayer.prevRotationYaw;
        positionSample.prevPitch = entityPlayer.prevRotationPitch;
        positionSample.onGround = entityPlayer.onGround;
        positionSample.sprinting = entityPlayer.isSprinting();
        positionSample.hurtTime = entityPlayer.hurtTime;
        positionSample.worldTime = minecraft.theWorld.getTotalWorldTime();
        positionSample.systemTime = System.currentTimeMillis();
        if (deque.size() >= 8) {
            deque.removeFirst();
        }

        deque.addLast(positionSample);
    }

    private PositionSample getLatestSample(EntityPlayer entityPlayer) {
        Deque<PositionSample> deque = this.samples.get(entityPlayer.getUniqueID());
        return deque != null && !deque.isEmpty() ? deque.peekLast() : null;
    }

    private PositionSample getPreviousSample(EntityPlayer entityPlayer) {
        Deque<PositionSample> deque = this.samples.get(entityPlayer.getUniqueID());
        if (deque != null && deque.size() >= 2) {
            Iterator<PositionSample> newestFirst = deque.descendingIterator();
            newestFirst.next();
            return newestFirst.next();
        } else {
            return null;
        }
    }

    /** Signed angle in degrees between the look direction and the movement. */
    private double getMoveAngle(double deltaX, double deltaZ, float yaw) {
        double yawRadians = Math.toRadians(yaw);
        double lookX = -Math.sin(yawRadians);
        double lookZ = Math.cos(yawRadians);
        double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        if (length < 1.0E-5) {
            return 0.0;
        }

        double moveX = deltaX / length;
        double moveZ = deltaZ / length;
        return Math.toDegrees(Math.atan2(moveX * lookZ - moveZ * lookX, moveX * lookX + moveZ * lookZ));
    }

    private float wrapDegrees(double angle) {
        double wrapped = angle % 360.0;
        if (wrapped >= 180.0) {
            wrapped -= 360.0;
        }

        if (wrapped < -180.0) {
            wrapped += 360.0;
        }

        return (float)wrapped;
    }

    public static void setGameStartTime(long gameStart) {
        gameStartTime = gameStart;
    }
}

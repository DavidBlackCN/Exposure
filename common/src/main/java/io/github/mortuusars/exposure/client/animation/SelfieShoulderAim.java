package io.github.mortuusars.exposure.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Steer the rigid arm and held item at the shoulder; never change the item's grip or length. */
public final class SelfieShoulderAim {
    private SelfieShoulderAim() {}

    private record Shaft(Vector3fc grip, Vector3fc direction) {}

    private static final Shaft RIGHT = shaft(1), LEFT = shaft(-1);

    private static Shaft shaft(int side) {
        // 26.3 ItemInHandLayer followed by selfie_stick.json's third-person display transform.
        // The model-space shaft runs in +Z from (8,4,-16); item geometry is centered at (8,8,8).
        var display = new Matrix4f().rotationX(-Mth.HALF_PI).rotateY(Mth.PI)
                .translate(side / 16f, 2 / 16f, -10 / 16f)
                .translate(side * 2.5f / 16, 3.5f / 16, -21.5f / 16)
                .rotateXYZ(5 * Mth.DEG_TO_RAD, side * 173 * Mth.DEG_TO_RAD, -side * Mth.DEG_TO_RAD)
                .scale(.95f);
        return new Shaft(display.transformPosition(new Vector3f(0, -4 / 16f, -24 / 16f)),
                display.transformDirection(new Vector3f(0, 0, 1)));
    }

    /** Mount is in blocks in the arm's parent space. The official selfie pose must already be set. */
    public static void aim(ModelPart arm, HumanoidArm side, boolean slim, Vector3fc modelMount) {
        int sign = side == HumanoidArm.RIGHT ? 1 : -1;
        var shaft = sign == 1 ? RIGHT : LEFT;
        // PlayerModel.translateToHand moves a slim arm's item attachment by half a pixel.
        var target = new Vector3f(modelMount).sub((arm.x + (slim ? .5f * sign : 0)) / 16f, arm.y / 16f, arm.z / 16f);
        var base = new Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot);
        base.transformInverse(target);

        var grip = new Vector3f(shaft.grip).mul(arm.xScale, arm.yScale, arm.zScale);
        var axis = new Vector3f(shaft.direction).mul(arm.xScale, arm.yScale, arm.zScale);
        if (axis.lengthSquared() < 1e-8f) return;
        axis.normalize();
        // Rigid rotations preserve radius. Find the forward point on the *offset* shaft at the
        // mount's radius before rotating it to the mount; aiming the shoulder axis itself misses.
        float alongGrip = grip.dot(axis);
        var perpendicular = grip.fma(-alongGrip, axis);
        float radial = target.lengthSquared() - perpendicular.lengthSquared();
        if (!Float.isFinite(radial) || radial <= 0) return;
        float alongMount = Mth.sqrt(radial);
        if (alongMount < alongGrip || target.lengthSquared() < 1e-8f) return; // Lens is inside the hand.
        var onShaft = perpendicular.fma(alongMount, axis);
        // ModelPart.rotateBy post-multiplies. The shortest arc retains the official wrist roll.
        arm.rotateBy(new Quaternionf().rotationTo(onShaft, target));
    }
}

package io.github.mortuusars.exposure.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RigidSelfieFramingTests {
    private static CuboidModel stick() throws Exception {
        try (var stream = RigidSelfieFramingTests.class.getResourceAsStream("/assets/exposure/models/item/selfie_stick.json")) {
            assertNotNull(stream);
            return CuboidModel.fromStream(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
    }

    @Test
    void fixedGripKeepsShaftUnderDefaultLensDuringPitchAndStrafeReversals() throws Exception {
        var stick = stick();
        for (HumanoidArm side : HumanoidArm.values()) {
            for (float pitch : new float[]{-90, 65, -45, 20, 0, 90}) {
                for (float vanillaBodyYaw : new float[]{-20, 13, 20, -13}) {
                    var state = new LivingEntityRenderState();
                    state.bodyRot = vanillaBodyYaw;
                    state.yRot = -vanillaBodyYaw; // Zero head yaw, possibly strafing in the opposite direction.
                    SelfieBodyPose.alignToView(state, 0, pitch);
                    var shaft = shaft(stick, side, false, arm(side, state), standingBody(state));
                    assertTrue(lens(pitch).shaftHeight(shaft) < 0, () -> "Shaft misses or crosses above lens at " + pitch);
                }
            }
        }
    }

    @Test
    void shoulderKeepsRigidShaftBelowActualLensOnAbruptPitchReversal() throws Exception {
        var stick = stick();
        for (HumanoidArm side : HumanoidArm.values()) {
            for (boolean slim : new boolean[]{false, true}) {
                Vector3f firstEnd = null;
                var state = new LivingEntityRenderState();
                for (int frame = 0; frame < 3; frame++) {
                    // Alternate an up-looking sampled pose and a level one, with the lens already
                    // at the opposite end of its orbit. Shift the actual lens off the ideal orbit.
                    state.xRot = frame % 2 == 0 ? -65f : 0f;
                    var lens = lens(frame % 2 == 0 ? 0f : -65f);
                    lens.center.add(.13f, -.07f, -.16f);
                    var arm = arm(side, state);
                    var body = standingBody(state);
                    var before = shaft(stick, side, slim, arm, body);
                    if (frame == 0)
                        assertFalse(lens.shaftHeight(before) < 0, "Control pose unexpectedly frames an unsynchronized lens");
                    var mount = new Vector3f(lens.center).fma(-.32f, lens.up);
                    new Matrix4f(body.last().pose()).invertAffine().transformPosition(mount);
                    Vector3f pivot = new Vector3f(arm.x, arm.y, arm.z);
                    SelfieShoulderAim.aim(arm, side, slim, mount);
                    var after = shaft(stick, side, slim, arm, body);
                    assertTrue(lens.shaftHeight(after) < 0, "The attached shaft should cross below the actual lens");
                    assertEquals(before.grip.distance(before.end), after.grip.distance(after.end), 1e-5f);
                    assertEquals(0f, pivot.distance(arm.x, arm.y, arm.z), 1e-5f, "Shoulder attachment must not slide");
                    assertTrue(after.end.distance(before.end) > .1f, "The arm must actually respond to the new mount");
                    if (frame == 0) firstEnd = new Vector3f(after.end);
                    if (frame == 2) assertEquals(0f, after.end.distance(firstEnd), 1e-5f);
                }
            }
        }
    }

    private record Shaft(Vector3f grip, Vector3f end) {}
    private record Lens(Vector3f center, Vector3f outward, Vector3f up) {
        // If the segment ends in the image instead of crossing the lens plane, it isn't framed.
        float shaftHeight(Shaft shaft) {
            var start = new Vector3f(shaft.grip).sub(center);
            var axis = new Vector3f(shaft.end).sub(shaft.grip);
            float t = -start.dot(outward) / axis.dot(outward);
            return t > 0 && t < 1 ? start.fma(t, axis).dot(up) : Float.POSITIVE_INFINITY;
        }
    }

    private static Lens lens(float pitch) {
        float angle = pitch * Mth.DEG_TO_RAD;
        var outward = new Vector3f(0, -Mth.sin(angle), Mth.cos(angle));
        var up = new Vector3f(0, Mth.cos(angle), Mth.sin(angle));
        return new Lens(new Vector3f(0, 1.62f, 0).fma(1.75f, outward), outward, up);
    }

    private static ModelPart arm(HumanoidArm side, LivingEntityRenderState state) {
        var arm = new ModelPart(List.of(), Map.of());
        arm.setPos(side == HumanoidArm.RIGHT ? -5 : 5, 2, 0);
        CameraPoses.poseSelfieArm(arm, state.xRot * Mth.DEG_TO_RAD, state.yRot * Mth.DEG_TO_RAD, side, true);
        return arm;
    }

    private static PoseStack standingBody(LivingEntityRenderState state) {
        var poses = new PoseStack();
        poses.rotateDegrees(Axis.YP, 180 - state.bodyRot);
        poses.scale(-.9375f, -.9375f, .9375f);
        poses.translate(0, -1.501f, 0);
        return poses;
    }

    // Vanilla PlayerModel.translateToHand + ItemInHandLayer and the real, unmodified asset.
    private static Shaft shaft(CuboidModel stick, HumanoidArm side, boolean slim, ModelPart arm, PoseStack poses) {
        boolean left = side == HumanoidArm.LEFT;
        int sign = left ? -1 : 1;
        poses.pushPose();
        if (slim) poses.translate(sign * .5f / 16, 0, 0);
        arm.translateAndRotate(poses);
        poses.rotateDegrees(Axis.XP, -90);
        poses.rotateDegrees(Axis.YP, 180);
        poses.translate(sign / 16f, 2 / 16f, -10 / 16f);
        var display = left ? stick.transforms().thirdPersonLeftHand() : stick.transforms().thirdPersonRightHand();
        display.apply(left, poses.last());
        var parts = ((UnbakedCuboidGeometry) stick.geometry()).elements();
        var from = parts.getFirst().from();
        var to = parts.getLast().to();
        var center = new Vector3f(from).lerp(to, .5f).div(16);
        var grip = poses.last().pose().transformPosition(new Vector3f(center.x, center.y, from.z() / 16));
        var end = poses.last().pose().transformPosition(new Vector3f(center.x, center.y, to.z() / 16));
        poses.popPose();
        return new Shaft(grip, end);
    }
}

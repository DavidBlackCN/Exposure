package io.github.mortuusars.exposure.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class SelfieShoulderAimTests {
    private static CuboidModel stick;

    @BeforeAll
    static void loadBundledStick() throws Exception {
        var stream = SelfieShoulderAimTests.class.getResourceAsStream("/assets/exposure/models/item/selfie_stick.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            stick = CuboidModel.fromStream(reader);
        }
    }

    private record Line(Vector3f start, Vector3f end) {}

    // Evaluate the real item display transform and ModelPart's rotation convention independently
    // of the solver. There is deliberately no extra transform on the item after attaching it.
    private static Line renderedShaft(ModelPart arm, HumanoidArm side, boolean slim) {
        boolean left = side == HumanoidArm.LEFT;
        int sign = left ? -1 : 1;
        var poses = new PoseStack();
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
        var matrix = poses.last().pose();
        return new Line(matrix.transformPosition(new Vector3f(center.x, center.y, from.z() / 16)),
                matrix.transformPosition(new Vector3f(center.x, center.y, to.z() / 16)));
    }

    @Test
    void abruptLensMovementCorrectsBothHandsOnTheFirstFrameWithNoGripHinge() {
        for (var side : HumanoidArm.values()) {
            for (boolean slim : new boolean[]{false, true}) {
                var arm = new ModelPart(List.of(), Map.of());
                arm.setPos(side == HumanoidArm.RIGHT ? -5 : 5, 2, 0);
                arm.xScale = .98f;
                arm.yScale = 1.02f;
                for (var mount : List.of(new Vector3f(0, -1.65f, -.4f), new Vector3f(.5f, .9f, -1.25f),
                        new Vector3f(-.7f, -.8f, .95f))) {
                    // An intentionally stale predicted pose; the actual lens has moved elsewhere.
                    CameraPoses.poseSelfieArm(arm, -.6f, .2f, side, true);
                    var before = renderedShaft(arm, side, slim);
                    SelfieShoulderAim.aim(arm, side, slim, mount);
                    var after = renderedShaft(arm, side, slim);
                    var shaft = new Vector3f(after.end).sub(after.start);
                    float t = new Vector3f(mount).sub(after.start).dot(shaft) / shaft.lengthSquared();
                    assertTrue(t > 0 && t < 1);
                    assertTrue(new Vector3f(after.start).fma(t, shaft).distance(mount) < 2e-4f);
                    assertEquals(before.start.distance(before.end), shaft.length(), 1e-5f);
                }
            }
        }
    }

    @Test
    void alreadyAlignedOrUnreachableMountDoesNotChangeTheOfficialPose() {
        var arm = new ModelPart(List.of(), Map.of());
        arm.setPos(-5, 2, 0);
        var side = HumanoidArm.RIGHT;
        CameraPoses.poseSelfieArm(arm, .7f, -.1f, side, true);
        var before = renderedShaft(arm, side, false);
        for (var mount : List.of(new Vector3f(before.start).lerp(before.end, .5f),
                new Vector3f(arm.x / 16, arm.y / 16, arm.z / 16), new Vector3f(Float.NaN))) {
            var original = arm.storePose();
            SelfieShoulderAim.aim(arm, side, false, mount);
            assertEquals(original.xRot(), arm.xRot, 1e-5f);
            assertEquals(original.yRot(), arm.yRot, 1e-5f);
            assertEquals(original.zRot(), arm.zRot, 1e-5f);
        }
    }
}

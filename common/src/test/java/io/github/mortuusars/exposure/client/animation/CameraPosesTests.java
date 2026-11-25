package io.github.mortuusars.exposure.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CameraPosesTests {
    private static final float EPSILON = 1e-5f;
    private static final float HORIZONTAL = -(float) Math.PI / 2;

    @Test
    void onlyTheViewingPlayerTurnsTheCameraArmInwards() {
        ModelPart arm = new ModelPart(List.of(), Map.of());
        for (HumanoidArm side : HumanoidArm.values()) {
            CameraPoses.poseSelfieArm(arm, 0f, .4f, side, false);
            assertEquals(.4f, arm.yRot, EPSILON);
            CameraPoses.poseSelfieArm(arm, 0f, .4f, side, true);
            assertEquals(side == HumanoidArm.RIGHT ? .15f : .65f, arm.yRot, EPSILON);
            assertEquals(HORIZONTAL, arm.xRot, EPSILON);
            assertEquals(0f, arm.zRot, EPSILON);
        }
    }

    @Test
    void pitchChangesReplaceThePreviousFramesPoseIncludingWalkingSwing() {
        ModelPart arm = new ModelPart(List.of(), Map.of());
        for (HumanoidArm side : HumanoidArm.values()) {
            float rollSign = side == HumanoidArm.RIGHT ? -1 : 1;
            for (int pass = 0; pass < 3; pass++) {
                // Vanilla has already animated each frame's walking/bobbing arm.
                arm.setRotation(pass * .2f, pass * .3f, pass * -.1f);
                CameraPoses.poseSelfieArm(arm, -.8f, -.2f, side, false);
                assertEquals(HORIZONTAL - .696f, arm.xRot, EPSILON);
                assertEquals(-.2f, arm.yRot, EPSILON);
                assertEquals(-.12f * rollSign, arm.zRot, EPSILON);
                CameraPoses.poseSelfieArm(arm, .8f, .1f, side, false);
                assertEquals(HORIZONTAL + .904f, arm.xRot, EPSILON);
                assertEquals(.1f, arm.yRot, EPSILON);
                assertEquals(.176f * rollSign, arm.zRot, EPSILON);
            }
        }
    }
}

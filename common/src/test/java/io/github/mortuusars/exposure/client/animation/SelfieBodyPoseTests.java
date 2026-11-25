package io.github.mortuusars.exposure.client.animation;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SelfieBodyPoseTests {
    private static final float EPSILON = 1e-4f;

    @Test
    void bothSidesRetainSomeShoulderTurnWithoutChangingWorldFacing() {
        for (float relativeYaw : new float[]{-20f, 0f, 20f}) {
            var state = new LivingEntityRenderState();
            state.yRot = relativeYaw;
            SelfieBodyPose.alignToView(state, 60f, 30f);
            assertEquals(relativeYaw * .2f, state.yRot, EPSILON);
            assertEquals(60f, state.bodyRot + state.yRot, EPSILON);
            assertEquals(30f, state.xRot, EPSILON);
        }
    }

    @Test
    void reversingStrafeDoesNotFlingTheShoulderThroughTheFullVanillaTurn() {
        // Example successive ticks when vanilla switches the body's target across the head.
        var state = new LivingEntityRenderState();
        for (float body : new float[]{-20f, 13f, 20f}) {
            state.yRot = -body;
            SelfieBodyPose.alignToView(state, 0f, 0f);
            assertEquals(body * .2f, state.bodyRot, EPSILON);
        }
    }

    @Test
    void fastMouseTurnMovesTheWholePoseEvenBetweenEntityTicks() {
        var state = new LivingEntityRenderState();
        for (float yaw : new float[]{0f, 120f, 179f, -179f, -50f}) {
            // Even if vanilla is still rendering last tick's body and relative head angle.
            state.bodyRot = -20f;
            state.yRot = 20f;
            SelfieBodyPose.alignToView(state, yaw, -80f);
            assertEquals(4f, state.yRot, EPSILON);
            assertEquals(yaw - 4f, state.bodyRot, EPSILON);
            assertEquals(-80f, state.xRot, EPSILON);
        }
    }

    @Test
    void preservesVanillaUpsideDownModelConvention() {
        var state = new LivingEntityRenderState();
        state.isUpsideDown = true;
        state.yRot = -20f;
        SelfieBodyPose.alignToView(state, 45f, -65f);
        assertEquals(-4f, state.yRot, EPSILON);
        assertEquals(45f, state.bodyRot - state.yRot, EPSILON);
        assertEquals(65f, state.xRot, EPSILON);
    }
}

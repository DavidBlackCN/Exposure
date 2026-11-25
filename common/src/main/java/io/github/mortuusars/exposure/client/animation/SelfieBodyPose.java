package io.github.mortuusars.exposure.client.animation;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class SelfieBodyPose {
    private SelfieBodyPose() {}

    // Keep a hint of the vanilla shoulder turn without swinging the grip across the lens.
    private static final float BODY_TURN_FRACTION = 0.2f;

    public static void alignToView(LivingEntityRenderState state, float viewYaw, float viewPitch) {
        // Vanilla yRot is the wrapped head-to-body angle, already inverted for upside-down models.
        // Preserve that much of the step, even if the mouse has since turned through 180 degrees.
        float sign = state.isUpsideDown ? -1f : 1f;
        state.yRot *= BODY_TURN_FRACTION;
        state.bodyRot = viewYaw - sign * state.yRot;
        state.xRot = sign * viewPitch;
    }
}

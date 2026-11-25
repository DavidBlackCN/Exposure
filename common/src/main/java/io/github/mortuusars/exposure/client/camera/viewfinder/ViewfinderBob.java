package io.github.mortuusars.exposure.client.camera.viewfinder;

import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

final class ViewfinderBob {
    private ViewfinderBob() {}

    static Vec2 sample(ClientAvatarState avatar, float partialTick) {
        // Exposure's overlay uses forward walk distance and camera bob, not the
        // phase and speed of the avatar's leg animation.
        float phase = avatar.getInterpolatedWalkDistance(partialTick) * Mth.PI;
        float strength = avatar.getInterpolatedBob(partialTick);
        return new Vec2(Mth.sin(phase) * strength, Math.abs(Mth.cos(phase) * strength));
    }
}

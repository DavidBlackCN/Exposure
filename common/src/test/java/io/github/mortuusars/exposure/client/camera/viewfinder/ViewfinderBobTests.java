package io.github.mortuusars.exposure.client.camera.viewfinder;

import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewfinderBobTests {
    @Test
    void walkPhaseAndBobStrengthInterpolateThroughTheSameTick() {
        var avatar = new ClientAvatarState();
        avatar.addWalkDistance(.5f);
        avatar.updateBob(.1f);
        avatar.tick(Vec3.ZERO, Vec3.ZERO);
        avatar.addWalkDistance(1f);
        avatar.updateBob(.1f);

        float eps = 1e-5f;
        float previous = avatar.getInterpolatedBob(0);
        float current = avatar.getInterpolatedBob(1);
        var start = ViewfinderBob.sample(avatar, 0);
        var middle = ViewfinderBob.sample(avatar, .5f);
        var end = ViewfinderBob.sample(avatar, 1);
        assertEquals(previous, start.x, eps);
        assertEquals(0, start.y, eps);
        assertEquals(0, middle.x, eps);
        assertEquals((previous + current) * .5f, middle.y, eps);
        assertEquals(-current, end.x, eps);
        assertEquals(0, end.y, eps);

        avatar.tick(Vec3.ZERO, Vec3.ZERO);
        avatar.updateBob(0);
        var next = ViewfinderBob.sample(avatar, 0);
        assertEquals(end.x, next.x, eps);
        assertEquals(end.y, next.y, eps);
    }
}

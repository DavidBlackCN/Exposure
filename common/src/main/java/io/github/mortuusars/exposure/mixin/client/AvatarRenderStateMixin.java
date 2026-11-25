package io.github.mortuusars.exposure.mixin.client;

import io.github.mortuusars.exposure.client.render.SelfieRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
abstract class AvatarRenderStateMixin implements SelfieRenderState {
    @Unique private @Nullable Vector3fc exposure$lensMount;

    @Override public @Nullable Vector3fc exposure$getLensMount() { return exposure$lensMount; }
    @Override public void exposure$setLensMount(@Nullable Vector3fc mount) { exposure$lensMount = mount; }
}

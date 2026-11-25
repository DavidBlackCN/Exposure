package io.github.mortuusars.exposure.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.mortuusars.exposure.client.animation.CameraModelPoses;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerModel.class)
abstract class PlayerModelMixin {
    @WrapMethod(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V")
    private void exposure$finishSelfiePose(AvatarRenderState state, Operation<Void> original) {
        // Animation mods smooth the arm at RETURN of the concrete player model, after super.setupAnim.
        // Run those callbacks first, then finalize only the hand holding the active selfie camera.
        original.call(state);
        CameraModelPoses.applySelfieIfActive((PlayerModel) (Object) this, state);
    }
}

package io.github.mortuusars.exposure.mixin.client;

import io.github.mortuusars.exposure.client.animation.CameraModelPoses;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void exposure$poseSelfieArm(HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState avatar)) return;
        var model = (HumanoidModel<?>) (Object) this;
        // PlayerModel has its own final pass; keep the pose here for other humanoid models (e.g. armor).
        if (!(model instanceof PlayerModel)) CameraModelPoses.applySelfieIfActive(model, avatar);
    }
}

package io.github.mortuusars.exposure.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.mortuusars.exposure.client.animation.SelfieBodyPose;
import io.github.mortuusars.exposure.client.camera.CameraClient;
import io.github.mortuusars.exposure.client.render.SelfieRenderState;
import io.github.mortuusars.exposure.world.camera.CameraInHand;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void exposure$alignHandheldSelfie(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        if (entity != mc.player || entity != mc.getCameraEntity() || !mc.options.getCameraType().isMirrored()
                || entity.isPassenger()) return;

        var viewfinder = CameraClient.viewfinder();
        if (viewfinder == null || !(viewfinder.camera() instanceof CameraInHand held)
                || held.getHolder().asHolderEntity() != entity || !held.isActive() || !held.inSelfieMode()) return;

        // Camera.alignWithEntity uses the local view rotation, not the ticked head yaw. Sample
        // the orbit before the front-view flip and optional viewfinder pan (neither moves the hand).
        var cameraState = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        float frame = cameraState.initialized ? cameraState.cameraEntityPartialTicks : partialTick;
        SelfieBodyPose.alignToView(state, entity.getViewYRot(frame), entity.getViewXRot(frame));
    }

    // Here PoseStack contains the same camera-relative translation, body rotations and scale
    // used by BOTH submitModel and the held-item layer, but not the animated root/shoulder yet.
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;isBodyVisible(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z"))
    private void exposure$locateLensMount(LivingEntityRenderState state, PoseStack poses, SubmitNodeCollector collector,
                                           CameraRenderState lens, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState avatar)) return;
        var selfie = (SelfieRenderState) avatar;
        selfie.exposure$setLensMount(null);
        var mc = Minecraft.getInstance();
        if (mc.player == null || avatar.id != mc.player.getId() || mc.getCameraEntity() != mc.player
                || avatar.isPassenger || !lens.initialized || !mc.options.getCameraType().isMirrored()
                || lens != mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState
                || !(exposure$isSelfieCamera(avatar.rightHandItemStack) || exposure$isSelfieCamera(avatar.leftHandItemStack))) return;

        var model = poses.last().pose();
        if (Math.abs(model.determinant3x3()) < 1e-8f) return;
        // The lens is the origin here. Its physical mount sits below the optical center.
        var mount = new Vector3f(0, -.32f, 0).rotate(lens.orientation);
        selfie.exposure$setLensMount(new Matrix4f(model).invertAffine().transformPosition(mount));
    }

    @Unique
    private static boolean exposure$isSelfieCamera(ItemStack stack) {
        return stack.getItem() instanceof CameraItem camera && camera.isActive(stack) && camera.isInSelfieMode(stack);
    }
}

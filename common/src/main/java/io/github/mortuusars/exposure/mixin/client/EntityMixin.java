package io.github.mortuusars.exposure.mixin.client;

import io.github.mortuusars.exposure.client.input.MouseHandler;
import io.github.mortuusars.exposure.world.entity.CameraStandEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow public abstract Level level();

    // Stand rotation is synchronized separately, without vanilla packet quantization.
    @ModifyVariable(method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V",
            at = @At("HEAD"), argsOnly = true)
    private boolean exposure$applyRotation(boolean rotate) {
        return rotate && !((Object) this instanceof CameraStandEntity);
    }

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void onTurn(double yRot, double xRot, CallbackInfo ci) {
        if (level().isClientSide() && MouseHandler.onTurnPlayer(xRot, yRot)) {
            ci.cancel();
        }
    }
}

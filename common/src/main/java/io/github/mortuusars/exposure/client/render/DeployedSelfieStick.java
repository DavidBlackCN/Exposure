package io.github.mortuusars.exposure.client.render;

import com.mojang.serialization.MapCodec;
import io.github.mortuusars.exposure.client.camera.CameraClient;
import io.github.mortuusars.exposure.world.camera.CameraInHand;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The extended rod belongs to an active third-person hand, never an inventory or first-person item. */
public record DeployedSelfieStick() implements ConditionalItemModelProperty {
    public static final MapCodec<DeployedSelfieStick> MAP_CODEC = MapCodec.unit(new DeployedSelfieStick());

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder,
                       int seed, ItemDisplayContext context) {
        if (holder == null || !(stack.getItem() instanceof CameraItem camera)) return false;
        if (!canDeploy(context, camera.isActive(stack), camera.isInSelfieMode(stack))) return false;

        var mc = Minecraft.getInstance();
        if (holder != mc.player) return true; // Other clients see the synchronized camera and pole.
        var viewfinder = CameraClient.viewfinder();
        return mc.getCameraEntity() == holder && mc.options.getCameraType().isMirrored()
                && viewfinder != null && viewfinder.camera() instanceof CameraInHand held
                && held.getId().matches(stack) && held.isActive();
    }

    static boolean canDeploy(ItemDisplayContext context, boolean active, boolean selfie) {
        return active && selfie && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
    }

    @Override
    public MapCodec<DeployedSelfieStick> type() { return MAP_CODEC; }
}

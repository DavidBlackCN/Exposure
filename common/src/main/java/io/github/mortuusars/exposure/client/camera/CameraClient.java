package io.github.mortuusars.exposure.client.camera;

import io.github.mortuusars.exposure.client.camera.viewfinder.Viewfinder;
import io.github.mortuusars.exposure.client.camera.viewfinder.ViewfinderRegistry;
import io.github.mortuusars.exposure.client.util.Minecrft;
import io.github.mortuusars.exposure.integration.Mods;
import io.github.mortuusars.exposure.integration.compat.ShoulderSurfingCompat;
import io.github.mortuusars.exposure.world.camera.Camera;
import io.github.mortuusars.exposure.network.Packets;
import io.github.mortuusars.exposure.network.packet.common.ActiveCameraDeactivateCommonPacket;
import io.github.mortuusars.exposure.world.entity.CameraOperator;
import io.github.mortuusars.exposure.world.entity.CameraStandEntity;
import net.minecraft.client.CameraType;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CameraClient {
    private static @Nullable Viewfinder activeViewfinder;

    public static void tick() {
        if (activeViewfinder != null) {
            activeViewfinder.tick();
        }
    }

    public static Optional<Camera> getActive() {
        return CameraOperator.of(Minecrft.player()).getActiveExposureCameraOptional();
    }

    public static boolean isActive() {
        return getActive().isPresent();
    }

    public static void deactivate() {
        CameraOperator operator = CameraOperator.of(Minecrft.player());
        operator.getActiveExposureCameraOptional().ifPresent(camera -> {
            camera.map((item, stack) -> item.deactivate(Minecrft.player(), camera.getHolder().asHolderEntity(), stack));
            operator.removeActiveExposureCamera();
        });
        // A claim may reject the stand interaction, so the server never sends a stop packet.
        if (Minecrft.get().getCameraEntity() instanceof CameraStandEntity) {
            resetCameraEntity();
        }
        removeViewfinder();
        Packets.sendToServer(ActiveCameraDeactivateCommonPacket.INSTANCE);
    }

    public static void setCameraEntity(Entity entity) {
        Minecrft.get().setCameraEntity(entity);
    }

    public static void resetCameraEntity() {
        setCameraEntity(Minecrft.player());
    }

    /** Selects the photographing perspective and returns an action to restore the player's view. */
    public static Runnable useCameraPerspective(boolean allowFrontView) {
        if (Mods.SHOULDER_SURFING.isLoaded()) {
            return ShoulderSurfingCompat.useCameraPerspective(allowFrontView);
        }

        CameraType previous = Minecrft.options().getCameraType();
        if (previous == CameraType.THIRD_PERSON_BACK || (previous == CameraType.THIRD_PERSON_FRONT && !allowFrontView)) {
            Minecrft.options().setCameraType(CameraType.FIRST_PERSON);
        }
        return () -> Minecrft.options().setCameraType(previous);
    }

    // --

    public static @Nullable Viewfinder viewfinder() {
        return activeViewfinder;
    }

    public static void setupViewfinder(@NotNull Camera camera) {
        removeViewfinder();
        activeViewfinder = ViewfinderRegistry.get(camera);
        activeViewfinder.setup();
    }

    public static void removeViewfinder() {
        if (activeViewfinder != null) {
            activeViewfinder.close();
            activeViewfinder = null;
        }
    }
}

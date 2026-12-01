package io.github.mortuusars.exposure.client.capture.action;

import io.github.mortuusars.exposure.client.camera.CameraClient;
import io.github.mortuusars.exposure.world.camera.CameraInHand;
import io.github.mortuusars.exposure.world.entity.CameraHolder;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public class ForceRegularOrSelfieCameraTypeAction implements CaptureAction {
    private final @Nullable CameraHolder holder;
    private @Nullable Runnable restorePerspective;

    public ForceRegularOrSelfieCameraTypeAction(@Nullable CameraHolder holder) {
        this.holder = holder;
    }

    @Override
    public void beforeCapture() {
        CameraType current = Minecraft.getInstance().options.getCameraType();
        if (current == CameraType.THIRD_PERSON_BACK || (current == CameraType.THIRD_PERSON_FRONT && !cameraInHandInSelfieMode())) {
            restorePerspective = CameraClient.useCameraPerspective(false);
        }
    }

    protected boolean cameraInHandInSelfieMode() {
        CameraInHand camera = holder != null ? CameraInHand.find(holder) : null;
        return camera != null && camera.map(CameraItem::isInSelfieMode).orElse(false);
    }

    @Override
    public void afterCapture() {
        // Direct capture finishes on a later frame. Keep any view the player switched to meanwhile.
        if (restorePerspective != null && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON) {
            restorePerspective.run();
        }
    }
}

package io.github.mortuusars.exposure.client.render;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

/** The current world pass's lens mount, expressed in the submitted player model's space. */
public interface SelfieRenderState {
    @Nullable Vector3fc exposure$getLensMount();
    void exposure$setLensMount(@Nullable Vector3fc mount);
}

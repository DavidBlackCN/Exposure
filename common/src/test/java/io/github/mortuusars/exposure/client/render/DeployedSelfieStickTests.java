package io.github.mortuusars.exposure.client.render;

import net.minecraft.world.item.ItemDisplayContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeployedSelfieStickTests {
    @Test
    void onlyAnActiveSelfieInAThirdPersonHandCanShowTheExtendedStick() {
        for (ItemDisplayContext context : ItemDisplayContext.values()) {
            boolean thirdPersonHand = context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                    || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            assertEquals(thirdPersonHand, DeployedSelfieStick.canDeploy(context, true, true));
            assertFalse(DeployedSelfieStick.canDeploy(context, false, true), "stale selfie flag after closing");
            assertFalse(DeployedSelfieStick.canDeploy(context, true, false), "ordinary viewfinder");
        }
    }
}

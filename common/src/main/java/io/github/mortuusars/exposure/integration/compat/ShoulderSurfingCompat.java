package io.github.mortuusars.exposure.integration.compat;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import com.github.exopandora.shouldersurfing.api.client.Perspective;

public class ShoulderSurfingCompat {
    public static Runnable useCameraPerspective(boolean allowFrontView) {
        IShoulderSurfing shoulderSurfing = IShoulderSurfing.getInstance();
        Perspective previous = Perspective.current();
        if (previous != Perspective.FIRST_PERSON && !(allowFrontView && previous == Perspective.THIRD_PERSON_FRONT)) {
            shoulderSurfing.changePerspective(Perspective.FIRST_PERSON);
        }
        return () -> shoulderSurfing.changePerspective(previous);
    }
}

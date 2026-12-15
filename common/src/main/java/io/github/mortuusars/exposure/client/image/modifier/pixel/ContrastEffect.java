package io.github.mortuusars.exposure.client.image.modifier.pixel;

import com.google.common.base.Preconditions;
import net.minecraft.util.ARGB;

public class ContrastEffect implements PixelEffect {
    protected final float contrast;

    /**
     * @param contrast 0 means no change.
     */
    public ContrastEffect(float contrast) {
        Preconditions.checkArgument(contrast >= -1 && contrast <= 1, "contrast must be in -1 to 1 range.");
        this.contrast = contrast;
    }

    @Override
    public String getIdentifier() {
        return "contrast-" + contrast;
    }

    public int modify(int colorARGB) {
        if (contrast == 0f) return colorARGB;

        int alpha = ARGB.alpha(colorARGB);
        int red = ARGB.red(colorARGB);
        int green = ARGB.green(colorARGB);
        int blue = ARGB.blue(colorARGB);

        int contrastValue = Math.round(127 * (1f + contrast));
        red = Math.clamp((red - 127) * contrastValue / 127 + 127, 0, 255);
        green = Math.clamp((green - 127) * contrastValue / 127 + 127, 0, 255);
        blue = Math.clamp((blue - 127) * contrastValue / 127 + 127, 0, 255);

        return ARGB.color(alpha, red, green, blue);
    }

    @Override
    public String toString() {
        return "Contrast{contrast=" + contrast + "}";
    }
}

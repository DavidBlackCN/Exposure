package io.github.mortuusars.exposure.client.image;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.image.renderable.RenderableImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;

import java.io.IOException;

public final class ResourceImage {
    private ResourceImage() {}

    public static RenderableImage load(Identifier location) {
        try (TextureContents contents = TextureContents.load(Minecraft.getInstance().getResourceManager(), location)) {
            var image = contents.image();
            return RenderableImage.of(location.toString(), new PixelImage(image.getWidth(), image.getHeight(), image.getPixels()));
        } catch (IOException e) {
            Exposure.LOGGER.error("Cannot load texture {}", location, e);
            return RenderableImage.MISSING;
        }
    }
}

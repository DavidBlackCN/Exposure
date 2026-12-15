package io.github.mortuusars.exposure.client.render.image;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.mortuusars.exposure.client.image.renderable.RenderableImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public class RenderedImageInstance implements AutoCloseable {
    protected final Identifier textureLocation;
    protected RenderableImage image;
    protected final RenderType renderType;
    protected boolean requiresUpload = true;

    RenderedImageInstance(RenderableImage image) {
        this.image = image;
        this.textureLocation = image.getIdentifier().toResourceLocation();
        renderType = RenderTypes.text(textureLocation);
    }

    public void replaceData(RenderableImage image) {
        if (!image.getIdentifier().equals(this.image.getIdentifier())) {
            forceUpload();
        }
        this.image = image;
    }

    public void forceUpload() {
        this.requiresUpload = true;
    }

    protected void updateTexture() {
        RenderableImage source = image;
        Minecraft.getInstance().getTextureManager().registerProvider(textureLocation, new TextureProvider2d() {
            @Override
            public TextureContents prepareState(ResourceManager resources, Identifier id) {
                int width = source.width();
                int height = source.height();
                NativeImage pixels = new NativeImage(width, height, false);
                try {
                    for (int y = 0; y < height; y++) {
                        for (int x = 0; x < width; x++) {
                            pixels.setPixel(x, y, source.getPixelARGB(x, y));
                        }
                    }
                    return new TextureContents(pixels, null);
                } catch (RuntimeException e) {
                    pixels.close();
                    throw e;
                }
            }
        });
    }

    public Identifier prepareTexture() {
        if (this.requiresUpload) {
            this.updateTexture();
            this.requiresUpload = false;
        }
        return textureLocation;
    }

    public void draw(PoseStack poseStack, SubmitNodeCollector collector, float minX, float minY, float maxX, float maxY,
                     float minU, float minV, float maxU, float maxV, int packedLight, int r, int g, int b, int a) {
        prepareTexture();
        collector.submitCustomGeometry(poseStack, this.renderType, (pose, vertices) -> {
            vertices.addVertex(pose, minX, maxY, 0).setColor(r, g, b, a).setUv(minU, maxV).setLight(packedLight);
            vertices.addVertex(pose, maxX, maxY, 0).setColor(r, g, b, a).setUv(maxU, maxV).setLight(packedLight);
            vertices.addVertex(pose, maxX, minY, 0).setColor(r, g, b, a).setUv(maxU, minV).setLight(packedLight);
            vertices.addVertex(pose, minX, minY, 0).setColor(r, g, b, a).setUv(minU, minV).setLight(packedLight);
        });
    }

    public void close() {
        Minecraft.getInstance().getTextureManager().release(textureLocation);
    }
}

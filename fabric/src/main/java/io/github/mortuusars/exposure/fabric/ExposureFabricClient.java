package io.github.mortuusars.exposure.fabric;

import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.ExposureClient;
import io.github.mortuusars.exposure.client.gui.screen.ItemRenameScreen;
import io.github.mortuusars.exposure.client.gui.screen.LightroomScreen;
import io.github.mortuusars.exposure.client.gui.screen.album.AlbumScreen;
import io.github.mortuusars.exposure.client.gui.screen.album.LecternAlbumScreen;
import io.github.mortuusars.exposure.client.gui.screen.camera.CameraAttachmentsScreen;
import io.github.mortuusars.exposure.client.gui.tooltip.CameraStandTooltip;
import io.github.mortuusars.exposure.client.gui.tooltip.PhotographClientTooltip;
import io.github.mortuusars.exposure.client.input.KeyboardHandler;
import io.github.mortuusars.exposure.client.render.CameraGlassTintSource;
import io.github.mortuusars.exposure.client.render.CameraStandEntityRenderer;
import io.github.mortuusars.exposure.client.render.DeployedSelfieStick;
import io.github.mortuusars.exposure.client.render.GlassPhotographFrameEntityRenderer;
import io.github.mortuusars.exposure.client.render.PhotographFrameEntityRenderer;
import io.github.mortuusars.exposure.fabric.resources.ExposureFabricClientReloadListener;
import io.github.mortuusars.exposure.integration.ModCompatibilityClient;
import io.github.mortuusars.exposure.network.fabric.FabricS2CPacketHandler;
import io.github.mortuusars.exposure.world.inventory.tooltip.PhotographTooltip;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class ExposureFabricClient implements ClientModInitializer {
    private static <T extends Entity> void registerRenderer(EntityType<T> type, EntityRendererProvider<T> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityType.getKey(type), provider);
    }

    private static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerScreen(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, S> constructor) {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), constructor);
    }

    @Override
    public void onInitializeClient() {
        ExposureClient.init();

        Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE,
                Exposure.resource("deployed_selfie_stick"), DeployedSelfieStick.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE,
                Exposure.resource("camera_glass"), CameraGlassTintSource.MAP_CODEC);

        ConfigScreenFactoryRegistry.INSTANCE.register(Exposure.ID);

        KeyboardHandler.registerKeymappings(KeyMappingHelper::registerKeyMapping);

        registerScreen(Exposure.MenuTypes.CAMERA_IN_HAND.get(), CameraAttachmentsScreen::new);
        registerScreen(Exposure.MenuTypes.CAMERA_ON_STAND.get(), CameraAttachmentsScreen::new);
        registerScreen(Exposure.MenuTypes.ALBUM.get(), AlbumScreen::new);
        registerScreen(Exposure.MenuTypes.LECTERN_ALBUM.get(), LecternAlbumScreen::new);
        registerScreen(Exposure.MenuTypes.LIGHTROOM.get(), LightroomScreen::new);
        registerScreen(Exposure.MenuTypes.ITEM_RENAME.get(), ItemRenameScreen::new);

        // The lightroom's film slot is intentionally rendered in a tab outside
        // the container panel. REI can consume clicks in that area before the
        // screen sees them, so handle only this tab at Fabric's input boundary.
        ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof LightroomScreen lightroomScreen) {
                ScreenMouseEvents.allowMouseClick(screen).register((currentScreen, event) ->
                        !lightroomScreen.handleFilmSlotTabClick(event));
                ScreenMouseEvents.allowMouseRelease(screen).register((currentScreen, event) ->
                        !lightroomScreen.handleFilmSlotTabRelease());
            }
        });


        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new ExposureFabricClientReloadListener());

        registerRenderer(Exposure.EntityTypes.PHOTOGRAPH_FRAME.get(), PhotographFrameEntityRenderer::new);
        registerRenderer(Exposure.EntityTypes.CLEAR_PHOTOGRAPH_FRAME.get(), GlassPhotographFrameEntityRenderer::new);
        registerRenderer(Exposure.EntityTypes.CAMERA_STAND.get(), CameraStandEntityRenderer::new);

        ClientTooltipComponentCallback.EVENT.register(data -> data instanceof PhotographTooltip photographTooltip
                ? new PhotographClientTooltip(photographTooltip) : null);

        HudElementRegistry.addLast(Exposure.resource("camera_stand_tooltip"), CameraStandTooltip::render);

        FabricS2CPacketHandler.register();

        ModCompatibilityClient.handle();

        if (FabricLoader.getInstance().isDevelopmentEnvironment()
                && Boolean.getBoolean("exposure.auditMixins")) {
            MixinEnvironment.getCurrentEnvironment().audit();
        }
    }
}

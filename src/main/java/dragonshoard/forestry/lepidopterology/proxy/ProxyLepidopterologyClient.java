
package dragonshoard.forestry.lepidopterology.proxy;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.IEventBus;

import dragonshoard.forestry.lepidopterology.render.ModelButterfly;
import dragonshoard.forestry.lepidopterology.render.ModelButterflyItem;
import dragonshoard.forestry.lepidopterology.render.RenderButterflyEntity;
import dragonshoard.forestry.registration.EntityRegistration;

@SuppressWarnings("unused")
public class ProxyLepidopterologyClient extends ProxyLepidopterology {

    public static void registerRenderers(IEventBus modEventBus) {
        modEventBus.addListener(
                ProxyLepidopterologyClient::registerLayerDefinitions
        );
        modEventBus.addListener(
                ProxyLepidopterologyClient::registerEntityRenderers
        );
        modEventBus.addListener(
                ProxyLepidopterologyClient::registerGeometryLoaders
        );
        modEventBus.addListener(
                ProxyLepidopterologyClient::registerAdditionalModels
        );
        modEventBus.addListener(
                ProxyLepidopterologyClient::registerButterflyTextures
        );
    }

    private static void registerLayerDefinitions(
            EntityRenderersEvent.RegisterLayerDefinitions event
    ) {
        event.registerLayerDefinition(
                ModelButterfly.LAYER_LOCATION,
                ModelButterfly::createBodyLayer
        );
    }

    private static void registerEntityRenderers(
            EntityRenderersEvent.RegisterRenderers event
    ) {
        event.registerEntityRenderer(
                EntityRegistration.BUTTERFLY.get(),
                RenderButterflyEntity::new
        );
    }

    private static void registerAdditionalModels(
            ModelEvent.RegisterAdditional event
    ) {
        // This model is never assigned to an item. Its faces declare every
        // butterfly and moth texture so ModelBakery includes them in the
        // vanilla block atlas before species-specific models are baked.
        event.register(new net.minecraft.resources.ResourceLocation(
                "forestry",
                "item/butterfly_texture_stitcher"
        ));
    }

    private static void registerButterflyTextures(TextureStitchEvent.Pre event) {
        // These migrated Extra Trees textures are selected dynamically by
        // the item model. Explicitly stitch them into the block atlas so the
        // sprite getter can resolve them when their genome-specific models
        // are baked.
        if (!event.getAtlas().location().equals(
                net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS
        )) {
            return;
        }

        event.addSprite(new net.minecraft.resources.ResourceLocation(
                "forestry", "item/butterflies/white_admiral"
        ));
        event.addSprite(new net.minecraft.resources.ResourceLocation(
                "forestry", "item/butterflies/golden_birdwing"
        ));
        event.addSprite(new net.minecraft.resources.ResourceLocation(
                "forestry", "item/butterflies/marbled_white"
        ));
    }

    private static void registerGeometryLoaders(
            ModelEvent.RegisterGeometryLoaders event
    ) {
        // Geometry loader names are registered in this mod's namespace.
        // The model JSON uses dragons_hoard:butterfly to match.
        event.register(
                "butterfly",
                ModelButterflyItem.Loader.INSTANCE
        );
    }
}

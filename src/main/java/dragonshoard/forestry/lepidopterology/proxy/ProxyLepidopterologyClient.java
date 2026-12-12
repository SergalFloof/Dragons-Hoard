
package dragonshoard.forestry.lepidopterology.proxy;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflySpecies;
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
                ProxyLepidopterologyClient::registerButterflyItemTextures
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

    private static void registerButterflyItemTextures(
            TextureStitchEvent.Pre event
    ) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        // Add each species-specific butterfly and moth item texture to the
        // block atlas before ModelButterflyItem bakes its genome-selected model.
        for (IAllele allele : AlleleManager.alleleRegistry
                .getRegisteredAlleles(EnumButterflyChromosome.SPECIES)) {
            if (allele instanceof IAlleleButterflySpecies species) {
                event.addSprite(new ResourceLocation(species.getItemTexture()));
            }
        }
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

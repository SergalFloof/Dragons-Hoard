package dragonshoard.misc.pipes.client;

import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.misc.facades.client.model.FacadeBlockerModel;
import dragonshoard.misc.facades.client.model.plug.ModelFacadeItem;
import dragonshoard.misc.facades.item.ItemPluggableFacade;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.misc.pipes.client.model.ModelPipe;
import dragonshoard.misc.pipes.client.model.PipeBaseModelGenStandard;
import dragonshoard.misc.pipes.client.model.PipeModelCacheAll;
import dragonshoard.misc.pipes.client.model.ModelPipeItem;
import dragonshoard.misc.pipes.client.model.PipeModelPipelineLog;
import dragonshoard.registry.BlockReg;
import dragonshoard.registry.FacadeItems;
import dragonshoard.registry.ItemReg;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = net.minecraftforge.api.distmarker.Dist.CLIENT
)
public final class PipeClientEvents {

    private static final ResourceLocation BLOCKER_MODEL =
            new ResourceLocation("dragons_hoard", "plugs/blocker");

    private PipeClientEvents() {
    }

    @SubscribeEvent
    public static void registerAdditionalModels(
            ModelEvent.RegisterAdditional event
    ) {
        event.register(BLOCKER_MODEL);
        FacadeBlockerModel.registerAdditionalModel(event);
    }

    @SubscribeEvent
    public static void onBlockAtlasStitched(TextureStitchEvent.Post event) {
        TextureAtlas atlas = event.getAtlas();
        ResourceLocation atlasLocation = atlas.location();

        if (!TextureAtlas.LOCATION_BLOCKS.equals(atlasLocation)) {
            return;
        }

        // Record the atlas state at the exact point Forge reports stitching complete.
        // Compare a vanilla sprite with a known pipe sprite, and independently check
        // whether the pipe PNG is present in the active resource manager.
        ResourceLocation vanillaId = new ResourceLocation("minecraft", "block/stone");
        ResourceLocation pipeId = new ResourceLocation(
                "dragons_hoard", "pipes/iron_rf_m0");
        ResourceLocation pipeFile = new ResourceLocation(
                "dragons_hoard", "textures/pipes/iron_rf_m0.png");

        var vanillaSprite = atlas.getSprite(vanillaId);
        var pipeSprite = atlas.getSprite(pipeId);
        boolean pipeResourceExists = net.minecraft.client.Minecraft.getInstance()
                .getResourceManager().getResource(pipeFile).isPresent();

        PipeModelPipelineLog.log(0L, "BLOCK_ATLAS_STITCH_POST",
                "atlas=" + atlasLocation
                        + "; atlasObject=" + atlas.getClass().getName()
                        + "; vanillaId=" + vanillaId
                        + "; vanillaSprite=" + vanillaSprite.contents().name()
                        + "; vanillaMissing=" + vanillaSprite.contents().name()
                                .equals(new ResourceLocation("minecraft", "missingno"))
                        + "; pipeId=" + pipeId
                        + "; pipeSprite=" + pipeSprite.contents().name()
                        + "; pipeMissing=" + pipeSprite.contents().name()
                                .equals(new ResourceLocation("minecraft", "missingno"))
                        + "; pipePng=" + pipeFile
                        + "; pipeResourceExists=" + pipeResourceExists);

        // Pipe quads hold TextureAtlasSprite instances. Those instances become
        // stale when the atlas is rebuilt, even though they are not missing sprites.
        PipeBaseModelGenStandard.clearSpriteCache();
        PipeModelCacheAll.clearModels();
    }

    @SubscribeEvent
    public static void onModelsBaked(ModelEvent.BakingCompleted event) {
        FacadeBlockerModel.onModelsBaked(event);
        PipeModelCacheAll.clearModels();
    }

    @SubscribeEvent
    public static void onModifyBakingResult(
            ModelEvent.ModifyBakingResult event
    ) {
        var models = event.getModels();
        long eventTrace = PipeModelPipelineLog.begin(
                "MODEL_BAKE_EVENT",
                "ModifyBakingResult received; model map size=" + models.size()
        );

        ResourceLocation blockId =
                ForgeRegistries.BLOCKS.getKey(BlockReg.PIPE_HOLDER.get());

        if (blockId != null) {
            ModelResourceLocation blockModel =
                    new ModelResourceLocation(blockId, "");
            models.put(blockModel, ModelPipe.INSTANCE);
            PipeModelPipelineLog.log(
                    eventTrace,
                    "PIPE_BLOCK_MODEL_REGISTERED",
                    "model=" + blockModel
                            + "; modelClass=" + ModelPipe.INSTANCE.getClass().getName()
            );
        }

        int found = 0;
        int registered = 0;

        for (var entry : ItemReg.ITEMS.getEntries()) {
            var item = entry.get();
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);

            if (itemId != null && item instanceof ItemPluggableFacade) {
                models.put(
                        new ModelResourceLocation(itemId, "inventory"),
                        ModelFacadeItem.INSTANCE
                );
                continue;
            }

            if (!(item instanceof IItemPipe pipeItem)) {
                continue;
            }

            found++;
            PipeDefinition definition = pipeItem.getDefinition();

            if (itemId == null) {
                PipeModelPipelineLog.log(eventTrace, "MODEL_REGISTER_SKIP",
                        "Pipe item has no registry ID; itemClass=" + item.getClass().getName()
                                + "; " + PipeModelPipelineLog.describe(definition));
                continue;
            }

            ModelResourceLocation inventoryModel =
                    new ModelResourceLocation(itemId, "inventory");
            boolean hadExistingModel = models.containsKey(inventoryModel);

            PipeModelPipelineLog.log(eventTrace, "MODEL_REGISTER_INPUT",
                    "item=" + itemId
                            + "; modelKey=" + inventoryModel
                            + "; existingModel=" + hadExistingModel
                            + "; " + PipeModelPipelineLog.describe(definition));

            models.put(inventoryModel, ModelPipeItem.create(definition));
            registered++;

            PipeModelPipelineLog.log(eventTrace, "MODEL_REGISTER_OUTPUT",
                    "item=" + itemId
                            + "; modelKey=" + inventoryModel
                            + "; replacementPresent=" + models.containsKey(inventoryModel)
                            + "; modelClass=" + models.get(inventoryModel).getClass().getName());
        }


        for (var entry : FacadeItems.ITEMS.getEntries()) {
            var item = entry.get();
            if (!(item instanceof ItemPluggableFacade)) {
                continue;
            }

            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
            if (itemId != null) {
                models.put(
                        new ModelResourceLocation(itemId, "inventory"),
                        ModelFacadeItem.INSTANCE
                );
            }
        }

        PipeModelPipelineLog.end(eventTrace, "MODEL_BAKE_EVENT_END",
                "pipeItemsFound=" + found
                        + "; modelsReplaced=" + registered
                        + "; finalModelMapSize=" + models.size());
    }
}

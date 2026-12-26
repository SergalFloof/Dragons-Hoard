package dragonshoard.misc.pipes.client;

import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.misc.facades.client.model.FacadeBlockerModel;
import dragonshoard.misc.facades.client.model.plug.ModelFacadeItem;
import dragonshoard.misc.facades.item.ItemPluggableFacade;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.misc.pipes.client.model.ModelPipe;
import dragonshoard.misc.pipes.client.PipeRenderDebug;
import dragonshoard.misc.pipes.client.model.PipeBaseModelGenStandard;
import dragonshoard.misc.pipes.client.model.PipeModelCacheAll;
import dragonshoard.misc.pipes.client.model.ModelPipeItem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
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
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        ResourceLocation atlasDefinition =
                new ResourceLocation("minecraft", "atlases/blocks.json");
        ResourceLocation pipeSprite =
                new ResourceLocation("dragons_hoard", "pipes/iron_rf_m0");
        ResourceLocation pipeTexture =
                new ResourceLocation("dragons_hoard", "textures/pipes/iron_rf_m0.png");

        var resourceManager = net.minecraft.client.Minecraft.getInstance()
                .getResourceManager();
        var atlasResources = resourceManager.getResourceStack(atlasDefinition);
        boolean pipeTextureExists = resourceManager.getResource(pipeTexture).isPresent();

        StringBuilder inspection = new StringBuilder();
        var prettyJson = new com.google.gson.GsonBuilder().setPrettyPrinting().create();

        inspection.append("atlasDefinition=").append(atlasDefinition)
                .append(", resourceCount=").append(atlasResources.size())
                .append(", pipeTextureExists=").append(pipeTextureExists)
                .append(System.lineSeparator());

        for (int resourceIndex = 0; resourceIndex < atlasResources.size(); resourceIndex++) {
            var resource = atlasResources.get(resourceIndex);
            boolean effectiveResource = resourceIndex == atlasResources.size() - 1;
            boolean pipeSpriteDeclared = false;
            int sourceCount = 0;
            String resourceJson = "<unreadable>";

            try (var reader = resource.openAsReader()) {
                var json = com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
                resourceJson = prettyJson.toJson(json);
                var sources = json.getAsJsonArray("sources");
                if (sources != null) {
                    sourceCount = sources.size();
                    for (var sourceElement : sources) {
                        if (!sourceElement.isJsonObject()) {
                            continue;
                        }
                        var source = sourceElement.getAsJsonObject();
                        if (source.has("resource")
                                && pipeSprite.toString().equals(
                                        source.get("resource").getAsString())) {
                            pipeSpriteDeclared = true;
                        }
                    }
                }
            } catch (java.io.IOException | RuntimeException exception) {
                resourceJson = "<ERROR: " + exception + ">";
            }

            inspection.append(System.lineSeparator())
                    .append("===== RESOURCE ").append(resourceIndex).append(" =====")
                    .append(System.lineSeparator())
                    .append("pack=").append(resource.sourcePackId())
                    .append(", effectiveResource=").append(effectiveResource)
                    .append(", sourceCount=").append(sourceCount)
                    .append(", pipeSpriteDeclared=").append(pipeSpriteDeclared)
                    .append(System.lineSeparator())
                    .append(resourceJson)
                    .append(System.lineSeparator());
        }

        try {
            Path logFile = net.minecraft.client.Minecraft.getInstance().gameDirectory.toPath()
                    .resolve("logs").resolve("pipe-atlas-inspection.log");
            Files.createDirectories(logFile.getParent());
            Files.writeString(logFile, inspection.toString(),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (java.io.IOException exception) {
            net.minecraft.client.Minecraft.getInstance().execute(() ->
                    net.minecraft.client.Minecraft.getInstance().player.displayClientMessage(
                            net.minecraft.network.chat.Component.literal(
                                    "Could not write pipe-atlas-inspection.log: " + exception.getMessage()),
                            false));
        }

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
        PipeRenderDebug.reset();
        var models = event.getModels();

        ResourceLocation blockId =
                ForgeRegistries.BLOCKS.getKey(BlockReg.PIPE_HOLDER.get());

        if (blockId != null) {
            ModelResourceLocation blockModel =
                    net.minecraft.client.renderer.block.BlockModelShaper
                            .stateToModelLocation(
                                    BlockReg.PIPE_HOLDER.get().defaultBlockState()
                            );
            var previousModel = models.get(blockModel);
            PipeRenderDebug.log(
                    "BAKE blockKey=" + blockModel
                            + ", presentBefore=" + (previousModel != null)
                            + ", previousClass=" + (previousModel == null
                                    ? "<null>" : previousModel.getClass().getName())
            );
            models.put(blockModel, ModelPipe.INSTANCE);
            PipeRenderDebug.log(
                    "BAKE blockKeyAfter=" + blockModel
                            + ", presentAfter=" + (models.get(blockModel) == ModelPipe.INSTANCE)
                            + ", totalModels=" + models.size()
            );
        }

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

            PipeDefinition definition = pipeItem.getDefinition();

            if (itemId == null) {
                continue;
            }

            ModelResourceLocation inventoryModel =
                    new ModelResourceLocation(itemId, "inventory");
            models.put(inventoryModel, ModelPipeItem.create(definition));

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

    }
}

package dragonshoard.misc.pipes.client;

import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.misc.pipes.client.model.ModelPipeItem;
import dragonshoard.misc.pipes.client.model.PipeModelPipelineLog;
import dragonshoard.registry.ItemReg;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = net.minecraftforge.api.distmarker.Dist.CLIENT
)
public final class PipeClientEvents {

    private PipeClientEvents() {
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        long eventTrace = PipeModelPipelineLog.begin(
                "MODEL_BAKE_EVENT",
                "ModifyBakingResult received; model map size=" + models.size()
        );

        int found = 0;
        int registered = 0;

        for (var entry : ItemReg.ITEMS.getEntries()) {
            var item = entry.get();

            if (!(item instanceof IItemPipe pipeItem)) {
                continue;
            }

            found++;
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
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

        PipeModelPipelineLog.end(eventTrace, "MODEL_BAKE_EVENT_END",
                "pipeItemsFound=" + found
                        + "; modelsReplaced=" + registered
                        + "; finalModelMapSize=" + models.size());
    }
}

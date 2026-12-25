package dragonshoard.misc.pipes.client;

import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.misc.pipes.client.model.ModelPipeItem;
import dragonshoard.registry.ItemReg;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class PipeClientEvents {

    private PipeClientEvents() {
    }

    /**
     * Pipe textures are generated from PipeDefinition data rather than
     * ordinary block model JSON files. They must be explicitly added to the
     * block atlas before PipeBaseModelGenStandard can resolve them.
     */
    @SubscribeEvent
    public static void onTextureStitchPre(TextureStitchEvent.Pre event) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        for (var entry : ItemReg.ITEMS.getEntries()) {
            var item = entry.get();

            if (!(item instanceof IItemPipe pipeItem)) {
                continue;
            }

            for (String texture : pipeItem.getDefinition().textures) {
                ResourceLocation location = ResourceLocation.tryParse(texture);
                if (location != null) {
                    event.addSprite(location);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();

        for (var entry : ItemReg.ITEMS.getEntries()) {
            var item = entry.get();

            if (!(item instanceof IItemPipe pipeItem)) {
                continue;
            }

            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
            if (itemId == null) {
                continue;
            }

            ModelResourceLocation inventoryModel =
                    new ModelResourceLocation(itemId, "inventory");

            models.put(
                    inventoryModel,
                    ModelPipeItem.create(pipeItem.getDefinition())
            );
        }
    }
}

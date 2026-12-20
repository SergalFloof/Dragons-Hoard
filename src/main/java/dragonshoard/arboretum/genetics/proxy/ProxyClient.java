
package dragonshoard.arboretum.genetics.proxy;

import net.minecraft.world.item.Item;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.genetics.modules.ModuleCore;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ProxyClient extends Proxy implements IGeneticsProxy {

    public static final ModelManager modelManager =
            ModelManager.getInstance();

    public static ModelManager getModelManager() {
        return modelManager;
    }

    @Override
    public Item registerItem(final Item item) {
        modelManager.registerItemClient(item);
        return super.registerItem(item);
    }

    @Override
    public Block registerBlock(final Block block) {
        modelManager.registerBlockClient(block);
        return super.registerBlock(block);
    }

    @Override
    public void registerModels() {
        modelManager.registerModels();

        // The genetics database's Master edition is stored as damage 1.
        if (ModuleCore.database != null) {
            ItemProperties.register(
                    ModuleCore.database,
                    new ResourceLocation(Constants.ASSETS, "master"),
                    (stack, level, entity, seed) ->
                            stack.getDamageValue() > 0 ? 1.0F : 0.0F
            );
        }
    }

    @Override
    public void registerItemAndBlockColors() {
        modelManager.registerItemAndBlockColors();
    }
}

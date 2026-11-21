package dragonshoard.forestry.botany.proxy;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.binnie.core.models.ModelManager;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ProxyClient extends Proxy implements IBotanyProxy {

    public static final ModelManager MODEL_MANAGER =
            new ModelManager(Constants.BOTANY_MOD_ID);

    @Override
    public Item registerItem(Item item) {
        MODEL_MANAGER.registerItemClient(item);
        return super.registerItem(item);
    }

    @Override
    public Block registerBlock(Block block) {
        MODEL_MANAGER.registerBlockClient(block);
        return super.registerBlock(block);
    }

    @Override
    public void registerModels() {
        MODEL_MANAGER.registerModels();
    }

    @Override
    public void registerItemAndBlockColors() {
        MODEL_MANAGER.registerItemAndBlockColors();
    }
}
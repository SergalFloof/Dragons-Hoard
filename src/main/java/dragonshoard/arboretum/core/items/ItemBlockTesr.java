package dragonshoard.arboretum.core.items;

import java.util.function.Consumer;

import dragonshoard.arboretum.core.render.MachineItemRenderer;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;

/**
 * Block item for machines whose inventory appearance is rendered by a
 * BlockEntityWithoutLevelRenderer.
 */
public class ItemBlockTesr extends ItemBlockForestry<Block> {

    public ItemBlockTesr(Block block) {
        super(block);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return MachineItemRenderer.getInstance();
            }
        });
    }
}

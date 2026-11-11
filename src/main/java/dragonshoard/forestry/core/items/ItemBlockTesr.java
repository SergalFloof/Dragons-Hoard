package dragonshoard.forestry.core.items;

import java.util.function.Consumer;

import net.minecraft.world.level.block.Block;

import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;

import dragonshoard.forestry.core.render.MachineItemRenderer;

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

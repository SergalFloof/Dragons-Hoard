
package dragonshoard.forestry.arboriculture.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDecorativeLeaves;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.ItemBlockForestry;

public class ItemBlockDecorativeLeaves
        extends ItemBlockForestry<BlockDecorativeLeaves>
        implements IColoredItem {

    public ItemBlockDecorativeLeaves(BlockDecorativeLeaves block) {
        super(block);
    }

    @Override
    public Component getName(ItemStack stack) {
        int meta = stack.getDamageValue();

        BlockDecorativeLeaves block = getBlock();
        TreeDefinition treeDefinition = block.getTreeType(meta);

        String unlocalizedSpeciesName =
                treeDefinition.getUnlocalizedName();

        return Component.literal(
                ItemBlockLeaves.getDisplayName(unlocalizedSpeciesName)
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getColorFromItemstack(
            ItemStack stack,
            int tintIndex
    ) {
        int meta = stack.getDamageValue();

        BlockDecorativeLeaves block = getBlock();
        TreeDefinition treeDefinition = block.getTreeType(meta);

        ITreeGenome genome = treeDefinition.getGenome();

        if (tintIndex == BlockAbstractLeaves.FRUIT_COLOR_INDEX) {
            IFruitProvider fruitProvider = genome.getFruitProvider();
            return fruitProvider.getDecorativeColor();
        }

        return genome.getPrimary()
                .getLeafSpriteProvider()
                .getColor(false);
    }
}

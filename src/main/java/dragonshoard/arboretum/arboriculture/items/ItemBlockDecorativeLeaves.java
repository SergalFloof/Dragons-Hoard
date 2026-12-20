
package dragonshoard.arboretum.arboriculture.items;

import dragonshoard.arboretum.api.arboriculture.IFruitProvider;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.arboretum.arboriculture.blocks.BlockDecorativeLeaves;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.items.ItemBlockForestry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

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

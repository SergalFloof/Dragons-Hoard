
package dragonshoard.binnie.extratrees.items;

import dragonshoard.binnie.extratrees.blocks.BlockETDecorativeLeaves;
import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.arboriculture.items.ItemBlockLeaves;
import dragonshoard.forestry.core.ModId;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.ItemBlockForestry;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.FoliageColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBlockETDecorativeLeaves
        extends ItemBlockForestry<BlockETDecorativeLeaves>
        implements IColoredItem {

    public ItemBlockETDecorativeLeaves(BlockETDecorativeLeaves block) {
        super(block);
    }

    @Override
    public Component getName(ItemStack itemStack) {
        int meta = itemStack.getDamageValue();
        BlockETDecorativeLeaves block = getBlock();

        ETTreeDefinition treeDefinition = block.getTreeType(meta);

        if (treeDefinition == null || treeDefinition.getGenome() == null) {
            return Component.literal(
                    Translator.translateToLocal(
                            ModId.EXTRA_TREES.getDomain()
                                    + "grammar.leaves.type"
                    )
            );
        }

        String unlocalizedSpeciesName =
                treeDefinition.getGenome()
                        .getPrimary()
                        .getUnlocalizedName();

        return Component.literal(
                ItemBlockLeaves.getDisplayName(unlocalizedSpeciesName)
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getColorFromItemstack(
            ItemStack itemStack,
            int tintIndex
    ) {
        int meta = itemStack.getDamageValue();
        BlockETDecorativeLeaves block = getBlock();

        ETTreeDefinition treeDefinition = block.getTreeType(meta);

        if (treeDefinition == null || treeDefinition.getGenome() == null) {
            return FoliageColor.getDefaultColor();
        }

        ITreeGenome genome = treeDefinition.getGenome();

        if (tintIndex == 0) {
            return genome.getPrimary()
                    .getLeafSpriteProvider()
                    .getColor(false);
        }

        IFruitProvider fruitProvider = genome.getFruitProvider();
        return fruitProvider.getDecorativeColor();
    }
}


package dragonshoard.binnie.extratrees.blocks;

import dragonshoard.binnie.extratrees.carpentry.DesignSystem;
import dragonshoard.binnie.extratrees.wood.planks.ExtraTreePlanks;
import dragonshoard.binnie.extratrees.wood.planks.VanillaPlanks;
import dragonshoard.forestry.api.design.IDesign;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.design.DesignHelper;

import dragonshoard.forestry.design.blocks.BlockDesign;
import dragonshoard.forestry.design.blocks.DesignBlock;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockCarpentry extends BlockDesign {

    public BlockCarpentry(String name) {
        super(
                DesignSystem.Wood,
                BlockBehaviour.Properties.of()
                        .strength(2.0F, 5.0F)
                        .sound(SoundType.WOOD)
        );
    }

    @Override
    public ItemStack getCreativeStack(final IDesign design) {
        return DesignHelper.getItemStack(
                this,
                ExtraTreePlanks.Apple,
                VanillaPlanks.BIRCH,
                design
        );
    }

    @Override
    public String getBlockName(final DesignBlock design) {
        return Translator.translateToLocalFormatted(
                "extratrees.block.woodentile.name",
                design.getDesign().getName()
        );
    }
}

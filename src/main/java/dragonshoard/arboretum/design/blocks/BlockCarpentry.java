
package dragonshoard.arboretum.design.blocks;

import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.arboretum.design.carpentry.DesignSystem;
import dragonshoard.core.util.Translator;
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
                CarpentryWoodMaterial.APPLE,
                CarpentryWoodMaterial.BIRCH,
                design
        );
    }

    @Override
    public String getBlockName(final DesignBlock design) {
        return Translator.translateToLocalFormatted(
                "dragonshoard.arboretum.block.woodentile.name",
                design.getDesign().getName()
        );
    }
}

package dragonshoard.forestry.botany.blocks;


import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.design.IDesign;
import dragonshoard.forestry.botany.ceramic.CeramicColor;
import dragonshoard.forestry.botany.ceramic.CeramicDesignSystem;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.blocks.BlockDesign;
import dragonshoard.forestry.design.blocks.DesignBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockCeramicPatterned extends BlockDesign {

    public BlockCeramicPatterned() {
        super(
                CeramicDesignSystem.instance,
                BlockBehaviour.Properties.of()
                        .strength(1.0F, 5.0F)
                        .sound(SoundType.STONE)
        );
    }

    @Override
    public ItemStack getCreativeStack(IDesign design) {
        return DesignHelper.getItemStack(
                this,
                CeramicColor.get(EnumFlowerColor.White),
                CeramicColor.get(EnumFlowerColor.Black),
                design
        );
    }

    @Override
    public String getBlockName(DesignBlock design) {
        return Translator.translateToLocalFormatted(
                "botany.ceramic.block.name",
                design.getDesign().getName()
        );
    }
}
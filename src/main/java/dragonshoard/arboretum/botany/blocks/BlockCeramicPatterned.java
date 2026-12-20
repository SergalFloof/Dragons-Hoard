package dragonshoard.arboretum.botany.blocks;


import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.botany.ceramic.CeramicColor;
import dragonshoard.arboretum.botany.ceramic.CeramicDesignSystem;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.arboretum.design.blocks.BlockDesign;
import dragonshoard.arboretum.design.blocks.DesignBlock;
import dragonshoard.core.util.Translator;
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
        return Translator.translateToLocalUnformatted(
                "botany.ceramic.block.name"
        ).replace("%s", design.getDesign().getName());
    }
}
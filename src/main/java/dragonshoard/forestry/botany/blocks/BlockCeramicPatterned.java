package dragonshoard.forestry.botany.blocks;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.ceramic.CeramicColor;
import dragonshoard.binnie.botany.ceramic.CeramicDesignSystem;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.design.DesignHelper;
import dragonshoard.binnie.design.api.IDesign;
import dragonshoard.binnie.design.blocks.BlockDesign;
import dragonshoard.binnie.design.blocks.DesignBlock;
import net.minecraft.block.material.Material;
import net.minecraft.world.item.ItemStack;

public class BlockCeramicPatterned extends BlockDesign {
	public BlockCeramicPatterned() {
		super(CeramicDesignSystem.instance, Material.ROCK);
		setHardness(1.0f);
		setResistance(5.0f);
		setRegistryName("ceramicPattern");
	}

	@Override
	public ItemStack getCreativeStack(IDesign design) {
		return DesignHelper.getItemStack(this, CeramicColor.get(EnumFlowerColor.White), CeramicColor.get(EnumFlowerColor.Black), design);
	}

	@Override
	public String getBlockName(DesignBlock design) {
		return I18N.localise("botany.ceramic.block.name", design.getDesign().getName());
	}
}

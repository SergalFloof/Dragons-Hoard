package dragonshoard.binnie.extratrees.blocks;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.extratrees.CreativeTabCarpentry;
import dragonshoard.binnie.extratrees.carpentry.DesignSystem;
import dragonshoard.binnie.extratrees.wood.planks.ExtraTreePlanks;
import dragonshoard.binnie.extratrees.wood.planks.VanillaPlanks;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.api.IDesign;
import dragonshoard.forestry.design.blocks.BlockDesign;
import dragonshoard.forestry.design.blocks.DesignBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;

public class BlockCarpentry extends BlockDesign {
	public BlockCarpentry(String name) {
		super(DesignSystem.Wood, Material.WOOD);
		this.setCreativeTab(CreativeTabCarpentry.INSTANCE);
		this.setRegistryName(name);
		this.setResistance(5.0f);
		this.setHardness(2.0f);
		this.setSoundType(SoundType.WOOD);
	}

	@Override
	public ItemStack getCreativeStack(final IDesign design) {
		return DesignHelper.getItemStack(this, ExtraTreePlanks.Apple, VanillaPlanks.BIRCH, design);
	}

	@Override
	public String getBlockName(final DesignBlock design) {
		return Translator.translateToLocal("extratrees.block.woodentile.name", design.getDesign().getName());
	}
}

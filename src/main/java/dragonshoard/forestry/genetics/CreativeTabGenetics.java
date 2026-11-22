package dragonshoard.forestry.genetics;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.genetics.item.GeneticsItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class CreativeTabGenetics extends CreativeTabs {
	public static final CreativeTabs INSTANCE = new CreativeTabGenetics();

	public CreativeTabGenetics() {
		super("Genetics");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getTranslationKey() {
		return getTabLabel();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getTabLabel() {
		return Translator.translateToLocal("genetics.tab.genetics");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ItemStack createIcon() {
		return GeneticsItems.EMPTY_SERUM.get(1);
	}
}

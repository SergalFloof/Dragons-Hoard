package dragonshoard.forestry.genetics.item;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.api.gui.IGuiItem;
import dragonshoard.forestry.core.items.ItemCore;
import dragonshoard.forestry.genetics.CreativeTabGenetics;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class ItemMasterRegistry extends ItemCore implements IGuiItem {
	/*@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(final IIconRegister register) {
		this.itemIcon = Genetics.proxy.getIcon(register, "masterRegistry");
	}*/

	public ItemMasterRegistry() {
		super("master_registry");
		this.setCreativeTab(CreativeTabGenetics.INSTANCE);
		this.setTranslationKey("master_registry");
		this.setMaxStackSize(1);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
		if (!dragonshoard.binnie.GENETICS.getActiveSystems().isEmpty()) {
			Genetics.proxy.openGui(GeneticsGUI.MASTER_REGISTRY, playerIn, playerIn.getPosition());
		}
		return super.onItemRightClick(worldIn, playerIn, handIn);
	}

	@Override
	public void openGuiOnRightClick(ItemStack itemStack, World world, EntityPlayer player) {
		if (!dragonshoard.binnie.GENETICS.getActiveSystems().isEmpty()) {
			Genetics.proxy.openGui(GeneticsGUI.MASTER_REGISTRY, player, player.getPosition());
		}
	}

	@Override
	public String getItemStackDisplayName(final ItemStack i) {
		return "Master Registry";
	}
}

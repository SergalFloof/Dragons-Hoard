package dragonshoard.forestry.genetics.item;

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

public class ItemRegistry extends ItemCore implements IGuiItem {
	public ItemRegistry() {
		super("registry");
		this.setCreativeTab(CreativeTabGenetics.INSTANCE);
		this.setTranslationKey("registry");
		this.setMaxStackSize(1);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
		Genetics.proxy.openGui(GeneticsGUI.REGISTRY, playerIn, playerIn.getPosition());
		return super.onItemRightClick(worldIn, playerIn, handIn);
	}

	@Override
	public void openGuiOnRightClick(ItemStack itemStack, World world, EntityPlayer player) {
		Genetics.proxy.openGui(GeneticsGUI.REGISTRY, player, player.getPosition());
	}

	@Override
	public String getItemStackDisplayName(final ItemStack i) {
		return "Registry";
	}
}

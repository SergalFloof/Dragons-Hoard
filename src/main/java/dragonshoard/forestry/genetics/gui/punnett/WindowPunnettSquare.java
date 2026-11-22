package dragonshoard.forestry.genetics.gui.punnett;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.resource.stylesheet.StyleSheetManager;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.binnie.core.resource.IForestryTexture;
import dragonshoard.forestry.core.render.ResourceType;
import dragonshoard.forestry.genetics.Genetics;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public class WindowPunnettSquare extends Window {
	public WindowPunnettSquare(EntityPlayer player, IInventory inventory, Side side) {
		super(245, 205, player, inventory, side);
	}

	public static Window create(EntityPlayer player, IInventory inventory, Side side) {
		return new WindowPunnettSquare(player, inventory, side);
	}

	@Override
	public String getModId() {
		return Genetics.instance.getModId();
	}

	@Override
	public String getBackgroundTextureName() {
		return "Punnett";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void initialiseClient() {
		setTitle("Punnett Square");
		CraftGUI.RENDER.setStyleSheet(StyleSheetManager.getSheet(StyleSheetManager.PUNNETT_SHEET));
	}

	private static class GuiTexture implements IForestryTexture {

		@SideOnly(Side.CLIENT)
		@Nullable
		private BinnieResource resource;

		@Override
		@SideOnly(Side.CLIENT)
		public BinnieResource getTexture() {
			if (resource == null) {
				resource = ForestryResourceManager.getInstance().getPNG(Constants.CORE_MOD_ID, ResourceType.GUI, "punnett");
			}
			return resource;
		}
	}
}

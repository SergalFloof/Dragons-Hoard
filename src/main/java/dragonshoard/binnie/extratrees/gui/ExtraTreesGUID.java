package dragonshoard.binnie.extratrees.gui;

import dragonshoard.binnie.extratrees.gui.database.WindowArboristDatabase;
import dragonshoard.binnie.extratrees.gui.database.WindowLepidopteristDatabase;
import dragonshoard.binnie.extratrees.kitchen.craftgui.WindowBottleRack;
import dragonshoard.binnie.extratrees.machines.brewery.window.WindowBrewery;
import dragonshoard.binnie.extratrees.machines.distillery.window.WindowDistillery;
import dragonshoard.binnie.extratrees.machines.fruitpress.window.WindowPress;
import dragonshoard.binnie.extratrees.machines.lumbermill.window.WindowLumbermill;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.design.gui.WindowDesigner;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

public enum ExtraTreesGUID implements IBinnieGUID {
	DATABASE,
	WOODWORKER,
	LUMBERMILL,
	DATABASE_MASTER,
	INCUBATOR,
	MOTH_DATABASE,
	MOTH_DATABASE_MASTER,
	PRESS,
	BREWERY,
	DISTILLERY,
	KITCHEN_BOTTLE_RACK,
	INFUSER,
	SET_SQUARE;

	@Override
	public Window getWindow(final EntityPlayer player, final World world, final int x, final int y, final int z, final Side side) {
		Window window = null;
		final TileEntity tileEntity = world.getTileEntity(new BlockPos(x, y, z));
		IInventory inventory = null;
		if (tileEntity instanceof IInventory) {
			inventory = (IInventory) tileEntity;
		}
		switch (this) {
			case DATABASE:
			case DATABASE_MASTER: {
				window = WindowArboristDatabase.create(player, side, this != ExtraTreesGUID.DATABASE);
				break;
			}
			case WOODWORKER: {
				window = WindowDesigner.create(player, inventory, side);
				break;
			}
			case LUMBERMILL: {
				window = WindowLumbermill.create(player, inventory, side);
				break;
			}
			case KITCHEN_BOTTLE_RACK: {
				window = WindowBottleRack.create(player, inventory, side);
				break;
			}
			case PRESS: {
				window = WindowPress.create(player, inventory, side);
				break;
			}
			case BREWERY: {
				window = WindowBrewery.create(player, inventory, side);
				break;
			}
			case DISTILLERY: {
				window = WindowDistillery.create(player, inventory, side);
				break;
			}
			case MOTH_DATABASE:
			case MOTH_DATABASE_MASTER: {
				window = WindowLepidopteristDatabase.create(player, side, this != ExtraTreesGUID.MOTH_DATABASE);
				break;
			}
			case SET_SQUARE: {
				window = WindowSetSquare.create(player, world, x, y, z, side);
				break;
			}
			default: {
				break;
			}
		}
		return window;
	}
}

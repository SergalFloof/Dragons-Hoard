
package dragonshoard.arboretum.database.tiles;

import dragonshoard.arboretum.core.tiles.TileBase;
import dragonshoard.arboretum.database.gui.ContainerDatabase;
import dragonshoard.arboretum.database.gui.GuiDatabase;
import dragonshoard.arboretum.database.inventory.InventoryDatabase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileDatabase extends TileBase {

	public TileDatabase(
			BlockEntityType<?> type,
			BlockPos pos,
			BlockState state
			) {
		super(type, pos, state);
		setInternalInventory(new InventoryDatabase(this));
	}


	@Override
	public GuiDatabase getGui(Player player, int data) {
		return new GuiDatabase(this, player.getInventory());
	}


	@Override
	public AbstractContainerMenu getContainer(Player player, int data) {
		return new ContainerDatabase(this, player.getInventory());
	}

	@Override
	public AbstractContainerMenu getContainer(
			Player player,
			int containerId,
			int data
	) {
		return new ContainerDatabase(containerId, player.getInventory(), this);
	}
}


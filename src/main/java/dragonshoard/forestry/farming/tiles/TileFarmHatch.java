
package dragonshoard.forestry.farming.tiles;

import java.io.IOException;
import java.util.List;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import dragonshoard.core.world.AdjacentBlockEntityCache;
import dragonshoard.forestry.api.multiblock.IFarmComponent;
import dragonshoard.forestry.core.inventory.AdjacentInventoryCache;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.utils.InventoryUtil;

public class TileFarmHatch extends TileFarm implements IFarmComponent.Active {

    private static final Direction[] DUMP_DIRECTIONS = {Direction.DOWN};

    private final AdjacentBlockEntityCache tileCache;
    private final AdjacentInventoryCache inventoryCache;

    private LazyOptional<IItemHandler> itemHandler = LazyOptional.empty();

    public TileFarmHatch(
            net.minecraft.world.level.block.entity.BlockEntityType<?> type,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.state.BlockState state) {
        super(type, pos, state);
        this.tileCache = new AdjacentBlockEntityCache(this);
        this.inventoryCache = new AdjacentInventoryCache(
                this,
                tileCache,
                tile -> !(tile instanceof TileFarm)
                        && tile.getBlockPos().getY() < getBlockPos().getY());
    }

    @Override
    public boolean allowsAutomation() {
        return true;
    }

    @Override
    public void updateServer(int tickCount) {
        if (tickCount % 40 != 0 || getMultiblockLogic().getController() == null) {
            return;
        }

        var productInventory = getMultiblockLogic()
                .getController()
                .getFarmInventory()
                .getProductInventory();

        IItemHandler productHandler = new InvWrapper(productInventory);

        List<IItemHandler> dumpInventories = new java.util.ArrayList<>();

        for (Direction direction : DUMP_DIRECTIONS) {
            IItemHandler inventory = inventoryCache.getAdjacentInventory(direction);
            if (inventory != null) {
                dumpInventories.add(inventory);
            }
        }

        if (!InventoryUtil.moveItemStack(productHandler, dumpInventories)) {
            InventoryUtil.moveItemStack(
                    productHandler,
                    inventoryCache.getAdjacentInventories()
            );
        }
    }

    @Override
    public void updateClient(int tickCount) {
        // No client-side ticking required.
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            if (!itemHandler.isPresent()) {
                itemHandler = LazyOptional.of(
                        () -> new SidedInvWrapper(this, side));
            }
            return itemHandler.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandler.invalidate();
        itemHandler = LazyOptional.empty();
    }

	@Override
	public void writeGuiData(PacketBufferForestry data) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void readGuiData(PacketBufferForestry data) throws IOException {
		// TODO Auto-generated method stub
		
	}
}

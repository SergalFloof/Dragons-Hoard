package dragonshoard.forestry.farming.gui;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import dragonshoard.forestry.core.fluids.FluidHelper;
import dragonshoard.forestry.core.gui.ContainerSocketed;
import dragonshoard.forestry.core.gui.slots.SlotFiltered;
import dragonshoard.forestry.core.gui.slots.SlotLiquidIn;
import dragonshoard.forestry.core.gui.slots.SlotOutput;
import dragonshoard.forestry.core.network.packets.PacketGuiUpdate;
import dragonshoard.forestry.core.network.packets.PacketTankLevelUpdate;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.farming.multiblock.InventoryFarm;
import dragonshoard.forestry.farming.tiles.TileFarm;
import dragonshoard.forestry.registration.MenuRegistry;

public class ContainerFarm extends ContainerSocketed<TileFarm> {

    private FluidStack previousTankFluid = FluidStack.EMPTY;

    public ContainerFarm(
            int containerId,
            Inventory playerInventory,
            TileFarm tile
    ) {
        super(MenuRegistry.FARM.get(), containerId, tile, playerInventory, 28, 138);

        // Resources
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 2; column++) {
                addSlot(new SlotFiltered(
                        tile,
                        InventoryFarm.SLOT_RESOURCES_1 + column + row * 2,
                        123 + column * 18,
                        22 + row * 18
                ));
            }
        }

        // Germlings
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 2; column++) {
                addSlot(new SlotFiltered(
                        tile,
                        InventoryFarm.SLOT_GERMLINGS_1 + column + row * 2,
                        164 + column * 18,
                        22 + row * 18
                ));
            }
        }

        // Production slots, left group
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 2; column++) {
                addSlot(new SlotOutput(
                        tile,
                        InventoryFarm.SLOT_PRODUCTION_1 + column + row * 2,
                        123 + column * 18,
                        86 + row * 18
                ));
            }
        }

        // Production slots, right group
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 2; column++) {
                addSlot(new SlotOutput(
                        tile,
                        InventoryFarm.SLOT_PRODUCTION_1 + 4 + column + row * 2,
                        164 + column * 18,
                        86 + row * 18
                ));
            }
        }

        // Fertilizer
        addSlot(new SlotFiltered(
                tile,
                InventoryFarm.SLOT_FERTILIZER,
                63,
                95
        ));

        // Fluid container
        addSlot(new SlotLiquidIn(
                tile,
                InventoryFarm.SLOT_CAN,
                15,
                95
        ));
    }

    public ContainerFarm(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        this(containerId, playerInventory, getFarm(playerInventory, data));
    }

    private static TileFarm getFarm(Inventory playerInventory, FriendlyByteBuf data) {
        BlockPos pos = data.readBlockPos();

        if (playerInventory.player.level().getBlockEntity(pos) instanceof TileFarm tile) {
            return tile;
        }

        throw new IllegalStateException("No farm block entity found at " + pos);
    }

    public TileFarm getFarmTile() {
        return tile;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        sendPacketToListeners(new PacketGuiUpdate(tile));

        FluidStack currentFluid = tile.getTankManager().getFluidInTank(0);
        if (!FluidHelper.areFluidStacksEqual(currentFluid, previousTankFluid)) {
            previousTankFluid = currentFluid.copy();

            if (tile.getLevel() != null && !tile.getLevel().isClientSide) {
                NetworkUtil.sendNetworkPacket(
                        new PacketTankLevelUpdate(tile, 0, currentFluid),
                        tile.getBlockPos(),
                        tile.getLevel()
                );
            }
        }
    }

    @Override
    public void removed(net.minecraft.world.entity.player.Player player) {
        super.removed(player);
        previousTankFluid = FluidStack.EMPTY;
    }

    public IFluidTank getTank(int slot) {
        return tile.getTankManager().getTank(slot);
    }
}

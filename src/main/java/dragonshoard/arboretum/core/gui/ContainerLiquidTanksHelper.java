package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;
import dragonshoard.arboretum.api.core.IToolPipette;
import dragonshoard.arboretum.core.network.packets.PacketPipetteClick;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.fluids.FluidStack;

import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ContainerLiquidTanksHelper<T extends BlockEntity & ILiquidTankTile>
        implements IContainerLiquidTanks {

    private final T tile;

    public ContainerLiquidTanksHelper(T tile) {
        this.tile = tile;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handlePipetteClickClient(int slot, Player player) {
        ItemStack itemStack = player.getMainHandItem();

        // The pipette may be held in either hand or carried on the cursor
        // in an inventory menu. Prefer the menu carried stack when available.
        if (itemStack.getItem() instanceof IToolPipette) {
            NetworkUtil.sendToServer(new PacketPipetteClick(slot));
        }
    }

    @Override
    public void handlePipetteClick(int slot, ServerPlayer serverPlayer) {
        ItemStack itemStack = serverPlayer.containerMenu.getCarried();

        if (itemStack.isEmpty() || !(itemStack.getItem() instanceof IToolPipette)) {
            itemStack = serverPlayer.getMainHandItem();

            if (itemStack.isEmpty() || !(itemStack.getItem() instanceof IToolPipette)) {
                return;
            }
        }

        IToolPipette pipette = (IToolPipette) itemStack.getItem();

        IFluidTank tank = tile.getTankManager().getTank(slot);
        if (tank == null) {
            return;
        }

        int liquidAmount = tank.getFluidAmount();
        IFluidHandlerItem fluidHandlerItem = FluidUtil.getFluidHandler(itemStack)
                .orElse(null);

        if (fluidHandlerItem == null) {
            return;
        }

        if (pipette.canPipette(itemStack) && liquidAmount > 0) {
            if (tank instanceof FluidTank fluidTank) {
                FluidStack available = fluidTank.getFluid();
                if (available.isEmpty()) {
                    return;
                }

                FluidStack transfer = available.copy();
                transfer.setAmount(Math.min(transfer.getAmount(), 1000));

                int filled = fluidHandlerItem.fill(transfer, IFluidHandler.FluidAction.EXECUTE);
                if (filled > 0) {
                	tank.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    serverPlayer.containerMenu.setCarried(fluidHandlerItem.getContainer());
                    serverPlayer.containerMenu.broadcastChanges();
                }
            }
        } else {
            FluidStack potential = fluidHandlerItem.drain(
                    Integer.MAX_VALUE,
                    IFluidHandler.FluidAction.SIMULATE
            );

            if (!potential.isEmpty() && tank instanceof FluidTank) {
            	int filled = tank.fill(potential, IFluidHandler.FluidAction.EXECUTE);
                if (filled > 0) {
                    fluidHandlerItem.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    serverPlayer.containerMenu.setCarried(fluidHandlerItem.getContainer());
                    serverPlayer.containerMenu.broadcastChanges();
                }
            }
        }
    }

    @Override
    public IFluidTank getTank(int slot) {
        return tile.getTankManager().getTank(slot);
    }
}
package dragonshoard.misc.tank.tile;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.core.IFluidFilter;
import dragonshoard.api.core.IFluidHandlerAdv;
import dragonshoard.api.tiles.IDebuggable;
import dragonshoard.misc.tank.debug.TankDebug;

import dragonshoard.core.fluid.FluidSmoother;
import dragonshoard.core.fluid.FluidSmoother.FluidStackInterp;
import dragonshoard.core.fluid.Tank;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.tile.TileBC_Neptune;
import dragonshoard.core.util.data.IdAllocator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.LogicalSide;

public class TileTank extends TileBC_Neptune
        implements IDebuggable, IFluidHandlerAdv {

    public static final IdAllocator IDS =
            TileBC_Neptune.IDS.makeChild("tank");

    public static final int NET_FLUID_DELTA =
            IDS.allocId("FLUID_DELTA");

    private static boolean isPlayerInteracting = false;

    public final Tank tank;
    public final FluidSmoother smoothedTank;

    private int lastComparatorLevel;

    public TileTank(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        this(type, pos, state, 16 * 1000);
    }

    protected TileTank(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int capacity
    ) {
        super(type, pos, state);

        tank = new Tank("tank", capacity, this);
        tankManager.add(tank);

        caps.addCapabilityInstance(
                ForgeCapabilities.FLUID_HANDLER,
                this,
                EnumPipePart.VALUES
        );

        smoothedTank = new FluidSmoother(
                writer -> createAndSendMessage(NET_FLUID_DELTA, writer),
                tank
        );
    }

    @Override
    public IdAllocator getIdAllocator() {
        return IDS;
    }

    // ---------------------------------------------------------------------
    // Comparator
    // ---------------------------------------------------------------------

    public int getComparatorLevel() {
        int amount = tank.getFluidAmount();
        int capacity = tank.getCapacity();

        if (capacity <= 0 || amount <= 0) {
            return 0;
        }

        return amount * 14 / capacity + 1;
    }

    // ---------------------------------------------------------------------
    // Tick
    // ---------------------------------------------------------------------

    /**
     * Called by the block entity ticker.
     *
     * This intentionally does not use @Override because TileBC_Neptune
     * does not implement a ticking interface.
     */
    public void tick() {
        if (level == null) {
            return;
        }

        smoothedTank.tick(level);

        if (!level.isClientSide) {
            int comparatorLevel = getComparatorLevel();

            if (comparatorLevel != lastComparatorLevel) {
                lastComparatorLevel = comparatorLevel;
                setChanged();
            }
        }
    }

    // ---------------------------------------------------------------------
    // Placement
    // ---------------------------------------------------------------------

    @Override
    public void onPlacedBy(LivingEntity placer, ItemStack stack) {
        super.onPlacedBy(placer, stack);

        if (level == null || level.isClientSide) {
            return;
        }

        isPlayerInteracting = true;

        try {
            balanceTankFluids();
        } finally {
            isPlayerInteracting = false;
        }
    }


    /**
     * Empties a held fluid container into this tank column.
     * The tile itself is passed to FluidUtil so connected tanks share capacity.
     */
    public boolean tryEmptyContainer(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);

        TankDebug.log("HAND interaction at " + getBlockPos()
                + ", player=" + player.getName().getString()
                + ", hand=" + hand
                + ", side=" + (level == null ? "unknown" : level.isClientSide ? "CLIENT" : "SERVER")
                + ", held=" + held
                + ", heldCount=" + held.getCount()
                + ", tank=" + tank.getContentsString());

        if (held.isEmpty()) {
            TankDebug.log("HAND interaction stopped: empty hand at " + getBlockPos());
            return false;
        }

        // Forestry cans are consumable fluid containers. Always operate on a
        // one-item copy so Forge cannot process the entire held stack at once.
        ItemStack singleContainer = held.copy();
        singleContainer.setCount(1);

        net.minecraftforge.fluids.capability.IFluidHandlerItem containerHandler =
                FluidUtil.getFluidHandler(singleContainer).orElse(null);

        TankDebug.log("HAND handler lookup at " + getBlockPos()
                + ", originalItem=" + held.getItem()
                + ", singleItem=" + singleContainer
                + ", handler=" + (containerHandler == null
                        ? "NONE" : containerHandler.getClass().getName())
                + ", capabilityPresent=" + singleContainer.getCapability(
                        ForgeCapabilities.FLUID_HANDLER_ITEM
                ).isPresent());

        if (containerHandler == null) {
            TankDebug.log("HAND transfer skipped at " + getBlockPos()
                    + ": item has no fluid handler, item=" + held);
            return false;
        }

        FluidStack contained = containerHandler.drain(
                Integer.MAX_VALUE,
                IFluidHandler.FluidAction.SIMULATE
        );

        if (contained.isEmpty()) {
            TankDebug.log("HAND transfer skipped at " + getBlockPos()
                    + ": container is empty, item=" + held);
            return false;
        }

        int simulatedFill = fill(
                contained,
                IFluidHandler.FluidAction.SIMULATE
        );

        TankDebug.log("HAND transfer simulation at " + getBlockPos()
                + ", player=" + player.getName().getString()
                + ", item=" + held
                + ", fluid=" + contained.getFluid()
                + ", containerAmount=" + contained.getAmount() + "mB"
                + ", tankCanAccept=" + simulatedFill + "mB"
                + ", tankBefore=" + tank.getContentsString());

        // Do not consume a can unless the tank accepts all of its contents.
        if (simulatedFill != contained.getAmount()) {
            TankDebug.log("HAND transfer rejected at " + getBlockPos()
                    + ": tank cannot accept the complete can; interaction consumed.");
            // This is still a filled fluid container interaction. Do not let
            // BlockTank fall through and open the GUI just because the tank
            // cannot accept the entire container.
            return true;
        }

        isPlayerInteracting = true;

        try {
            int accepted = fill(
                    contained,
                    IFluidHandler.FluidAction.EXECUTE
            );

            if (accepted != contained.getAmount()) {
                TankDebug.log("HAND transfer failed at " + getBlockPos()
                        + ": execute accepted " + accepted + "mB of "
                        + contained.getAmount() + "mB.");
                return false;
            }

            FluidStack drained = containerHandler.drain(
                    accepted,
                    IFluidHandler.FluidAction.EXECUTE
            );

            if (drained.getAmount() != accepted) {
                TankDebug.log("HAND transfer mismatch at " + getBlockPos()
                        + ": tank accepted " + accepted + "mB but can drained "
                        + drained.getAmount() + "mB.");
                return false;
            }

            ItemStack returnedContainer = containerHandler.getContainer();
            ItemStack remainingHeld = held.copy();

            if (player.getAbilities().instabuild) {
                // Creative players keep their original can.
                player.setItemInHand(hand, held);
            } else {
                remainingHeld.shrink(1);

                if (!returnedContainer.isEmpty()) {
                    returnedContainer.setCount(1);

                    if (remainingHeld.isEmpty()) {
                        player.setItemInHand(hand, returnedContainer);
                    } else {
                        player.setItemInHand(hand, remainingHeld);
                        if (!player.getInventory().add(returnedContainer)) {
                            player.drop(returnedContainer, false);
                        }
                    }
                } else {
                    player.setItemInHand(hand, remainingHeld);
                }
            }

            balanceTankFluids();
            setChanged();

            TankDebug.log("HAND transfer success at " + getBlockPos()
                    + ", transferred=" + accepted + "mB"
                    + ", tankAfter=" + tank.getContentsString()
                    + ", connectedTotal=" + getFluidInTank(0).getAmount()
                    + "mB, returnedItem=" + returnedContainer);
            return true;
        } finally {
            isPlayerInteracting = false;
        }
    }

    // ---------------------------------------------------------------------
    // Tank balancing
    // ---------------------------------------------------------------------

    /**
     * Moves fluids between connected tanks.
     *
     * Gaseous fluids are moved toward the top of the tank column.
     * Other fluids are moved toward the bottom.
     */
    public void balanceTankFluids() {
        List<TileTank> tanks = getConnectedTanks();

        FluidStack fluid = FluidStack.EMPTY;

        for (TileTank tile : tanks) {
            FluidStack held = tile.tank.getFluid();

            if (held.isEmpty()) {
                continue;
            }

            if (fluid.isEmpty()) {
                fluid = held.copy();
            } else if (!fluid.isFluidEqual(held)) {
                return;
            }
        }

        if (fluid.isEmpty()) {
            return;
        }

        if (fluid.getFluid().getFluidType().isLighterThanAir()) {
            Collections.reverse(tanks);
        }

        TileTank previous = null;

        for (TileTank tile : tanks) {
            if (previous != null) {
                moveFluid(tile.tank, previous.tank);
            }

            previous = tile;
        }

        // Balancing can move the newly inserted fluid into a different
        // block entity. Synchronize every tank in the column so each
        // renderer receives the fluid and amount it now stores.
        if (isPlayerInteracting) {
            for (TileTank tile : tanks) {
                tile.sendNetworkUpdate(NET_RENDER_DATA);
            }
        }
    }

    /**
     * Transfers as much compatible fluid as possible from one tank
     * into another.
     */
    private static void moveFluid(Tank source, Tank destination) {
        FluidStack current = source.getFluid();

        if (current.isEmpty()) {
            return;
        }

        int accepted = destination.fill(
                current,
                IFluidHandler.FluidAction.SIMULATE
        );

        if (accepted <= 0) {
            return;
        }

        FluidStack drained = source.drain(
                accepted,
                IFluidHandler.FluidAction.SIMULATE
        );

        if (drained.isEmpty()) {
            return;
        }

        int actuallyAccepted = destination.fill(
                drained,
                IFluidHandler.FluidAction.EXECUTE
        );

        if (actuallyAccepted <= 0) {
            return;
        }

        source.drain(
                actuallyAccepted,
                IFluidHandler.FluidAction.EXECUTE
        );
    }

    // ---------------------------------------------------------------------
    // Tank connections
    // ---------------------------------------------------------------------

    /**
     * Tests whether this tank can connect to another tank.
     */
    public boolean canConnectTo(
            TileTank other,
            Direction direction
    ) {
        return true;
    }

    /**
     * Checks whether two tanks can connect to each other.
     */
    public static boolean canTanksConnect(
            TileTank from,
            TileTank to,
            Direction direction
    ) {
        return from.canConnectTo(to, direction)
                && to.canConnectTo(from, direction.getOpposite());
    }

    /**
     * Gets all vertically connected tanks, ordered from bottom to top.
     *
     * This helper is deliberately named getConnectedTanks because
     * getTanks() is part of Forge's IFluidHandler interface and returns
     * an integer.
     */
    private List<TileTank> getConnectedTanks() {
        Deque<TileTank> connected = new ArrayDeque<>();

        connected.add(this);

        TileTank previous = this;

        while (true) {
            BlockEntity above =
                    previous.getNeighbourTile(Direction.UP);

            if (!(above instanceof TileTank tankAbove)) {
                break;
            }

            if (!canTanksConnect(
                    previous,
                    tankAbove,
                    Direction.UP
            )) {
                break;
            }

            connected.addLast(tankAbove);
            previous = tankAbove;
        }

        previous = this;

        while (true) {
            BlockEntity below =
                    previous.getNeighbourTile(Direction.DOWN);

            if (!(below instanceof TileTank tankBelow)) {
                break;
            }

            if (!canTanksConnect(
                    previous,
                    tankBelow,
                    Direction.DOWN
            )) {
                break;
            }

            connected.addFirst(tankBelow);
            previous = tankBelow;
        }

        return new ArrayList<>(connected);
    }

    // ---------------------------------------------------------------------
    // Fluid handler
    // ---------------------------------------------------------------------

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tankIndex) {
        if (tankIndex != 0) {
            return FluidStack.EMPTY;
        }

        FluidStack total = FluidStack.EMPTY;

        for (TileTank tile : getConnectedTanks()) {
            FluidStack current = tile.tank.getFluid();

            if (current.isEmpty()) {
                continue;
            }

            if (total.isEmpty()) {
                total = current.copy();
            } else if (total.isFluidEqual(current)) {
                total.setAmount(
                        total.getAmount() + current.getAmount()
                );
            }
        }

        return total;
    }

    @Override
    public int getTankCapacity(int tankIndex) {
        if (tankIndex != 0) {
            return 0;
        }

        int capacity = 0;

        for (TileTank tile : getConnectedTanks()) {
            capacity += tile.tank.getCapacity();
        }

        return capacity;
    }

    @Override
    public boolean isFluidValid(
            int tankIndex,
            FluidStack stack
    ) {
        if (tankIndex != 0 || stack == null || stack.isEmpty()) {
            return false;
        }

        for (TileTank tile : getConnectedTanks()) {
            FluidStack current = tile.tank.getFluid();

            if (!current.isEmpty()
                    && !current.isFluidEqual(stack)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int fill(
            FluidStack resource,
            IFluidHandler.FluidAction action
    ) {
        if (resource == null || resource.isEmpty()) {
            TankDebug.log("FILL rejected: empty resource at " + getBlockPos()
                    + ", action=" + action);
            return 0;
        }

        int beforeAmount = tank.getFluidAmount();
        String beforeFluid = tank.getFluid().isEmpty()
                ? "empty"
                : tank.getFluid().getFluid().toString();
        List<TileTank> tanks = getConnectedTanks();

        TankDebug.log("FILL request at " + getBlockPos()
                + ", side=" + (level == null ? "unknown" : level.isClientSide ? "CLIENT" : "SERVER")
                + ", action=" + action
                + ", incoming=" + resource.getFluid()
                + ", requested=" + resource.getAmount() + "mB"
                + ", localBefore=" + beforeFluid + " " + beforeAmount + "mB"
                + ", connectedTanks=" + tanks.size());

        for (TileTank tile : tanks) {
            FluidStack current = tile.tank.getFluid();

            if (!current.isEmpty()
                    && !current.isFluidEqual(resource)) {
                TankDebug.log("FILL rejected: fluid mismatch at "
                        + tile.getBlockPos()
                        + ", existing=" + current.getFluid()
                        + ", incoming=" + resource.getFluid());
                return 0;
            }
        }

        if (resource.getFluid()
                .getFluidType()
                .isLighterThanAir()) {
            Collections.reverse(tanks);
        }

        int remaining = resource.getAmount();
        int filled = 0;

        for (TileTank tile : tanks) {
            if (remaining <= 0) {
                break;
            }

            FluidStack toFill = resource.copy();
            toFill.setAmount(remaining);

            String localBefore = tile.tank.getContentsString();
            boolean validForLocalTank = tile.tank.isFluidValid(0, toFill);
            int accepted = tile.tank.fill(toFill, action);

            TankDebug.log("FILL local tank at " + tile.getBlockPos()
                    + ", action=" + action
                    + ", valid=" + validForLocalTank
                    + ", incoming=" + toFill.getFluid()
                    + " " + toFill.getAmount() + "mB"
                    + ", localBefore=" + localBefore
                    + ", accepted=" + accepted + "mB"
                    + ", localAfter=" + tile.tank.getContentsString());

            if (accepted <= 0) {
                continue;
            }

            remaining -= accepted;
            filled += accepted;

            if (action == IFluidHandler.FluidAction.EXECUTE
                    && isPlayerInteracting) {
                tile.sendNetworkUpdate(NET_RENDER_DATA);
            }
        }

        TankDebug.log("FILL result at " + getBlockPos()
                + ", action=" + action
                + ", accepted=" + filled + "mB"
                + ", localAfter=" + (tank.getFluid().isEmpty()
                        ? "empty" : tank.getFluid().getFluid().toString())
                + " " + tank.getFluidAmount() + "mB"
                + ", connectedTotal=" + getFluidInTank(0).getAmount() + "mB");
        return filled;
    }

    @Override
    public FluidStack drain(
            int maxDrain,
            IFluidHandler.FluidAction action
    ) {
        return drain(
                fluid -> true,
                maxDrain,
                action == IFluidHandler.FluidAction.EXECUTE
        );
    }

    @Override
    public FluidStack drain(
            FluidStack resource,
            IFluidHandler.FluidAction action
    ) {
        if (resource == null || resource.isEmpty()) {
            return FluidStack.EMPTY;
        }

        return drain(
                resource::isFluidEqual,
                resource.getAmount(),
                action == IFluidHandler.FluidAction.EXECUTE
        );
    }

    @Override
    public FluidStack drain(
            IFluidFilter filter,
            int maxDrain,
            boolean doDrain
    ) {
        if (filter == null || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        List<TileTank> tanks = getConnectedTanks();

        boolean gas = false;

        for (TileTank tile : tanks) {
            FluidStack current = tile.tank.getFluid();

            if (!current.isEmpty()) {
                gas = current.getFluid()
                        .getFluidType()
                        .isLighterThanAir();
                break;
            }
        }

        if (!gas) {
            Collections.reverse(tanks);
        }

        IFluidHandler.FluidAction action = doDrain
                ? IFluidHandler.FluidAction.EXECUTE
                : IFluidHandler.FluidAction.SIMULATE;

        FluidStack total = FluidStack.EMPTY;
        int remaining = maxDrain;

        for (TileTank tile : tanks) {
            if (remaining <= 0) {
                break;
            }

            FluidStack drained = tile.tank.drain(
                    filter,
                    remaining,
                    doDrain
            );

            if (drained.isEmpty()) {
                continue;
            }

            if (total.isEmpty()) {
                total = drained.copy();
            } else if (total.isFluidEqual(drained)) {
                total.setAmount(
                        total.getAmount() + drained.getAmount()
                );
            }

            remaining -= drained.getAmount();

            if (doDrain && isPlayerInteracting) {
                tile.sendNetworkUpdate(NET_RENDER_DATA);
            }
        }

        return total;
    }

    // ---------------------------------------------------------------------
    // Networking
    // ---------------------------------------------------------------------

    @Override
    public void writePayload(
            int id,
            PacketBufferBC buffer,
            LogicalSide side
    ) {
        super.writePayload(id, buffer, side);

        if (side == LogicalSide.SERVER) {
            if (id == NET_RENDER_DATA) {
                writePayload(NET_FLUID_DELTA, buffer, side);
            } else if (id == NET_FLUID_DELTA) {
                smoothedTank.writeInit(buffer);
            }
        }
    }

    @Override
    public void readPayload(
            int id,
            PacketBufferBC buffer,
            LogicalSide side,
            @Nullable NetworkEvent.Context context
    ) throws IOException {
        super.readPayload(id, buffer, side, context);

        if (side == LogicalSide.CLIENT) {
            if (id == NET_RENDER_DATA) {
                readPayload(
                        NET_FLUID_DELTA,
                        buffer,
                        side,
                        context
                );

                smoothedTank.resetSmoothing(getLevel());
            } else if (id == NET_FLUID_DELTA) {
                smoothedTank.handleMessage(getLevel(), buffer);

                // Keep the client FluidTank mirror authoritative as well.
                // The smoother's render amount is interpolated, so copy its
                // exact server target rather than the animated amount.
                tank.setFluid(smoothedTank.getSyncedFluid());

                FluidStack renderFluid = smoothedTank.getFluidForRender();
                TankDebug.log("CLIENT received fluid sync at " + getBlockPos()
                        + ", fluid=" + (renderFluid == null || renderFluid.isEmpty()
                                ? "empty" : renderFluid.getFluid().toString())
                        + ", amount=" + (renderFluid == null ? 0 : renderFluid.getAmount())
                        + "mB, localTank=" + tank.getFluidAmount() + "mB");
            }
        }
    }

    // ---------------------------------------------------------------------
    // Debugging
    // ---------------------------------------------------------------------

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        left.add("fluid = " + tank.getDebugString());

        smoothedTank.getDebugInfo(left, right, side);
    }

    // ---------------------------------------------------------------------
    // Rendering
    // ---------------------------------------------------------------------

    @Nullable
    public FluidStackInterp getFluidForRender(float partialTicks) {
        return smoothedTank.getFluidForRender(partialTicks);
    }
}
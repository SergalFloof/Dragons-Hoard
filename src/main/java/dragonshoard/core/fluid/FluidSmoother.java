package dragonshoard.core.fluid;

import java.util.List;

import dragonshoard.api.core.SafeTimeTracker;
import dragonshoard.api.tiles.IDebuggable;
import dragonshoard.core.config.BCCoreConfig;
import dragonshoard.core.network.IPayloadWriter;
import dragonshoard.core.network.PacketBufferBC;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;

public class FluidSmoother implements IDebuggable {

    final IFluidDataSender sender;
    final Tank tank;

    private _Side data;

    public FluidSmoother(IFluidDataSender sender, Tank tank) {
        this.sender = sender;
        this.tank = tank;
    }

    public void tick(Level level) {
        if (data == null) {
            if (level == null) {
                return;
            }

            data = level.isClientSide ? new _Client() : new _Server();
        }

        data.tick(level);
    }

    public void handleMessage(Level level, PacketBufferBC buffer) {
        if (data == null) {
            data = new _Client();
        }

        if (data instanceof _Client client) {
            client.handleMessage(level, buffer);
        } else {
            throw new IllegalStateException(
                    "You can only call this on the client!"
            );
        }
    }

    public void writeInit(PacketBufferBC buffer) {
        if (data == null) {
            data = new _Server();
        }

        if (data instanceof _Server server) {
            server.writeMessage(buffer);
        } else {
            throw new IllegalStateException(
                    "You can only call this on the server!"
            );
        }
    }

    public void resetSmoothing(Level level) {
        if (data == null && level != null && level.isClientSide) {
            data = new _Client();
        }

        if (data instanceof _Client client) {
            client.resetSmoothing(level);
        } else {
            throw new IllegalStateException(
                    "You can only call this on the client!"
            );
        }
    }

    /**
     * Returns the exact fluid amount most recently received from the server.
     * Unlike getFluidForRender(), this is not interpolated for animation.
     */
    public FluidStack getSyncedFluid() {
        if (!(data instanceof _Client client)
                || client.fluid == null
                || client.fluid.isEmpty()
                || client.target <= 0) {
            return FluidStack.EMPTY;
        }

        FluidStack result = client.fluid.copy();
        result.setAmount(client.target);
        return result;
    }

    public FluidStack getFluidForRender() {
        if (!(data instanceof _Client client)
                || client.fluid == null
                || client.fluid.isEmpty()) {
            return null;
        }

        FluidStack fluid = client.fluid;

        if (fluid == null || fluid.isEmpty()) {
            return null;
        }

        FluidStack result = fluid.copy();
        result.setAmount(client.amount);
        return result;
    }

    public FluidStackInterp getFluidForRender(double partialTicks) {
        if (!(data instanceof _Client client)
                || client.fluid == null
                || client.fluid.isEmpty()) {
            return null;
        }

        FluidStack fluid = client.fluid;

        if (fluid == null || fluid.isEmpty()) {
            return null;
        }

        double amount = client.amountLast * (1.0D - partialTicks)
                + client.amount * partialTicks;

        return new FluidStackInterp(fluid, amount);
    }

    public int getCapacity() {
        return tank.getCapacity();
    }

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        if (data != null) {
            data.getDebugInfo(left, right, side);
        }
    }

    @FunctionalInterface
    public interface IFluidDataSender {
        void writePacket(IPayloadWriter writer);
    }

    public static class FluidStackInterp {

        public final FluidStack fluid;
        public final double amount;

        public FluidStackInterp(FluidStack fluid, double amount) {
            this.fluid = fluid;
            this.amount = amount;
        }
    }

    private abstract class _Side implements IDebuggable {

        abstract void tick(Level level);
    }

    private final class _Server extends _Side {

        private int sentAmount = -1;
        private boolean sentHasFluid;
        private final SafeTimeTracker tracker;

        _Server() {
            tracker = new SafeTimeTracker(
                    BCCoreConfig.networkUpdateRate,
                    4L
            );
        }

        @Override
        void tick(Level level) {
            FluidStack fluid = tank.getFluid();
            boolean hasFluid = !fluid.isEmpty();
            int currentAmount = tank.getFluidAmount();

            if ((currentAmount != sentAmount
                    || hasFluid != sentHasFluid)
                    && tracker.markTimeIfDelay(level)) {
                sender.writePacket(this::writeMessage);
            }
        }

        void writeMessage(PacketBufferBC buffer) {
            FluidStack fluid = tank.getFluid();
            boolean hasFluid = !fluid.isEmpty();

            sentAmount = tank.getFluidAmount();
            sentHasFluid = hasFluid;

            buffer.writeInt(sentAmount);

            if (hasFluid) {
                ResourceLocation fluidId =
                        ForgeRegistries.FLUIDS.getKey(fluid.getFluid());

                if (fluidId == null) {
                    throw new IllegalStateException(
                            "Tank contains an unregistered fluid: " + fluid
                    );
                }

                buffer.writeBoolean(true);
                buffer.writeResourceLocation(fluidId);
                buffer.writeNbt(fluid.getTag());
            } else {
                buffer.writeBoolean(false);
            }
        }

        @Override
        public void getDebugInfo(
                List<String> left,
                List<String> right,
                Direction side
        ) {
            String contents = tank.getFluid().isEmpty()
                    ? "Nothing"
                    : "Something";

            left.add(
                    "current = " + tank.getFluidAmount()
                            + " of " + contents
            );

            left.add(
                    "lastSent = " + sentAmount
                            + " of " + (sentHasFluid
                            ? "Something"
                            : "Nothing")
            );
        }
    }

    private final class _Client extends _Side {

        private int target;
        private int amount;
        private int amountLast;

        private long lastMessage;
        private long lastMessageMinus1;

        private FluidStack fluid = FluidStack.EMPTY;

        @Override
        void tick(Level level) {
            amountLast = amount;

            if (amount != target) {
                int delta = target - amount;

                long messageDelta = lastMessage - lastMessageMinus1;
                messageDelta = net.minecraft.util.Mth.clamp(
                        (int) messageDelta,
                        1,
                        10
                );

                if (Math.abs(delta) < messageDelta) {
                    amount += delta;
                } else {
                    amount += delta / (int) messageDelta;
                }
            }
        }

        void handleMessage(Level level, PacketBufferBC buffer) {
            target = buffer.readInt();

            if (buffer.readBoolean()) {
                ResourceLocation fluidId = buffer.readResourceLocation();
                var fluidType = ForgeRegistries.FLUIDS.getValue(fluidId);

                if (fluidType == null) {
                    throw new IllegalStateException(
                            "Received unknown tank fluid: " + fluidId
                    );
                }

                CompoundTag tag = buffer.readNbt();
                fluid = new FluidStack(fluidType, 1, tag);
            } else {
                fluid = FluidStack.EMPTY;
            }

            lastMessageMinus1 = lastMessage;
            lastMessage = level.getGameTime();
        }

        void resetSmoothing(Level level) {
            if (level == null) {
                return;
            }

            lastMessage = level.getGameTime();
            lastMessageMinus1 = lastMessage - 1;
        }

        @Override
        public void getDebugInfo(
                List<String> left,
                List<String> right,
                Direction side
        ) {
            left.add(
                    "shown = " + amount + ", target = " + target
            );

            left.add(
                    "lastMsg = " + lastMessage
                            + ", lastMsg-1 = " + lastMessageMinus1
                            + ", diff = "
                            + (lastMessage - lastMessageMinus1)
            );
        }
    }
}
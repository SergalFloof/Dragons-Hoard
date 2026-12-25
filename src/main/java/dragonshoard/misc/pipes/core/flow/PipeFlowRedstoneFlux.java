
package dragonshoard.misc.pipes.core.flow;

import java.io.IOException;
import java.util.EnumMap;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.api.pipes.core.IFlowRedstoneFlux;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeEventRedstoneFlux;
import dragonshoard.api.pipes.core.PipeFlow;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fml.LogicalSide;

public class PipeFlowRedstoneFlux extends PipeFlow implements IFlowRedstoneFlux {

    private static final int DEFAULT_MAX_POWER = 100;

    /**
     * Display values are normalized to this scale.
     * Renderers should divide displayPower by this value.
     */
    public static final int DISPLAY_POWER_SCALE = 1000;

    public static final int NET_POWER_AMOUNTS = 2;

    public Vec3 clientDisplayFlowCentre = new Vec3(0.5, 0.5, 0.5);
    public Vec3 clientDisplayFlowCentreLast = new Vec3(0.5, 0.5, 0.5);

    private int maxPower = -1;
    private boolean disabled;
    private boolean isReceiver;

    private long currentWorldTime = Long.MIN_VALUE;

    private final EnumMap<Direction, Section> sections =
            new EnumMap<>(Direction.class);

    public PipeFlowRedstoneFlux(IPipe pipe) {
        super(pipe);
        initializeSections();
    }

    public PipeFlowRedstoneFlux(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);
        isReceiver = nbt.getBoolean("isReceiver");
        initializeSections();
    }

    private void initializeSections() {
        for (Direction direction : Direction.values()) {
            sections.put(direction, new Section(direction));
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();
        nbt.putBoolean("isReceiver", isReceiver);
        return nbt;
    }

    @Override
    public void writePayload(
            int id,
            FriendlyByteBuf buffer,
            LogicalSide side
    ) {
        super.writePayload(id, buffer, side);

        if (side != LogicalSide.SERVER) {
            return;
        }

        if (id == NET_POWER_AMOUNTS || id == NET_ID_FULL_STATE) {
            for (Direction direction : Direction.values()) {
                Section section = sections.get(direction);
                buffer.writeInt(section.displayPower);
                buffer.writeEnum(section.displayFlow);
            }
        }
    }

    @Override
    public void readPayload(
            int id,
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        super.readPayload(id, buffer, side);

        if (side != LogicalSide.CLIENT) {
            return;
        }

        if (id == NET_POWER_AMOUNTS || id == NET_ID_FULL_STATE) {
            for (Direction direction : Direction.values()) {
                Section section = sections.get(direction);
                section.displayPower = buffer.readInt();
                section.displayFlow = buffer.readEnum(EnumFlow.class);
            }
        }
    }

    @Override
    public boolean canConnect(Direction direction, PipeFlow otherFlow) {
        return otherFlow instanceof PipeFlowRedstoneFlux;
    }

    @Override
    public boolean canConnect(Direction direction, BlockEntity otherTile) {
        return otherTile.getCapability(
                ForgeCapabilities.ENERGY,
                direction.getOpposite()
        ).isPresent();
    }

    @Override
    public void reconfigure() {
        PipeEventRedstoneFlux.Configure configure =
                new PipeEventRedstoneFlux.Configure(pipe.getHolder(), this);

        PipeApi.RedstoneFluxTransferInfo info =
                PipeApi.getRfTransferInfo(pipe.getDefinition());

        configure.setReceiver(info.isReceiver);
        configure.setMaxPower(info.transferPerTick);

        pipe.getHolder().fireEvent(configure);

        isReceiver = configure.isReceiver();
        maxPower = configure.getMaxPower();
        disabled = configure.isTransferDisabled();

        if (maxPower <= 0) {
            maxPower = DEFAULT_MAX_POWER;
        }
    }

    @Override
    public int tryExtractPower(int maxExtracted, Direction from) {
        if (!isReceiver || disabled || from == null || maxExtracted <= 0) {
            return 0;
        }

        IEnergyStorage storage = pipe.getHolder().getCapabilityFromPipe(
                from,
                ForgeCapabilities.ENERGY
        );

        if (storage == null || !storage.canExtract()) {
            return 0;
        }

        Section section = sections.get(from);
        step();

        int available = maxPower - section.internalPower
                - section.internalNextPower;

        if (available <= 0) {
            return 0;
        }

        int requested = Math.min(maxExtracted, available);
        int extracted = storage.extractEnergy(requested, false);

        if (extracted <= 0) {
            return 0;
        }

        int leftover = section.receivePowerInternal(extracted);
        int accepted = extracted - leftover;

        if (leftover > 0) {
            // Return energy that could not fit into the pipe.
            // This is best-effort because some handlers do not
            // support reinsertion.
            storage.receiveEnergy(leftover, false);
        }

        return accepted;
    }

    public Section getSection(Direction side) {
        return sections.get(side);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> LazyOptional<T> getCapability(
            @Nonnull Capability<T> capability,
            Direction facing
    ) {
        if (facing == null || capability != ForgeCapabilities.ENERGY || !isReceiver) {
            return LazyOptional.empty();
        }

        return LazyOptional.of(() -> (T) sections.get(facing));
    }

    @Override
    public void onTick() {
        if (maxPower == -1) {
            reconfigure();
        }

        Level world = pipe.getHolder().getPipeWorld();

        if (world.isClientSide) {
            tickClient();
            return;
        }

        EnumFlow[] previousFlows = new EnumFlow[6];
        int[] previousDisplayPower = new int[6];

        for (Direction direction : Direction.values()) {
            Section section = sections.get(direction);
            int index = direction.ordinal();

            previousFlows[index] = section.displayFlow;
            previousDisplayPower[index] = section.displayPower;
        }

        step();

        // Distribute stored power according to the requests
        // received from the other sides during the previous tick.
        for (Direction direction : Direction.values()) {
            Section source = sections.get(direction);

            if (source.internalPower <= 0) {
                continue;
            }

            int totalQuery = 0;

            for (Direction other : Direction.values()) {
                if (other != direction) {
                    totalQuery += sections.get(other).powerQuery;
                }
            }

            boolean returnPower = false;

            if (totalQuery <= 0 && source.powerQuery > 0) {
                totalQuery = source.powerQuery;
                returnPower = true;
            }

            if (totalQuery <= 0) {
                continue;
            }

            int unusedQuery = totalQuery;

            for (Direction targetDirection : Direction.values()) {
                if (targetDirection == direction && !returnPower) {
                    continue;
                }

                Section target = sections.get(targetDirection);

                if (target.powerQuery <= 0) {
                    continue;
                }

                int amount = (int) Math.min(
                        source.internalPower
                                * (long) target.powerQuery
                                / unusedQuery,
                        source.internalPower
                );

                unusedQuery -= target.powerQuery;

                if (amount <= 0) {
                    continue;
                }

                int leftover = amount;

                IPipe neighbour = pipe.getConnectedPipe(targetDirection);

                if (neighbour != null
                        && neighbour.getFlow() instanceof PipeFlowRedstoneFlux
                        && neighbour.isConnected(targetDirection.getOpposite())) {

                    PipeFlowRedstoneFlux neighbourFlow =
                            (PipeFlowRedstoneFlux) neighbour.getFlow();

                    leftover = neighbourFlow.sections
                            .get(targetDirection.getOpposite())
                            .receivePowerInternal(amount);

                } else {
                    IEnergyStorage receiver =
                            pipe.getHolder().getCapabilityFromPipe(
                                    targetDirection,
                                    ForgeCapabilities.ENERGY
                            );

                    if (receiver != null && receiver.canReceive()) {
                        int accepted = receiver.receiveEnergy(amount, false);
                        leftover = amount - accepted;
                    }
                }

                int used = amount - leftover;

                source.internalPower -= used;
                target.debugPowerOutput += used;

                source.powerAverage = used;
                target.powerAverage = used;

                source.displayFlow = EnumFlow.OUT;
                target.displayFlow = EnumFlow.IN;
            }
        }

        // Update display intensity.
        for (Section section : sections.values()) {
            double ratio = maxPower <= 0
                    ? 0
                    : section.powerAverage / (double) maxPower;

            ratio = Math.sqrt(Math.max(0, Math.min(1, ratio)));

            section.displayPower =
                    (int) (ratio * DISPLAY_POWER_SCALE);
        }

        // Request energy from adjacent energy handlers.
        for (Direction direction : Direction.values()) {
            if (pipe.getConnectedType(direction)
                    != IPipe.ConnectedType.TILE) {
                continue;
            }

            IEnergyStorage receiver =
                    pipe.getHolder().getCapabilityFromPipe(
                            direction,
                            ForgeCapabilities.ENERGY
                    );

            if (receiver == null || !receiver.canReceive()) {
                continue;
            }

            int requested = receiver.getMaxEnergyStored()
                    - receiver.getEnergyStored();

            if (requested > 0) {
                requestPower(direction, requested);
            }
        }

        // Calculate requests that need to be forwarded
        // through each connected pipe.
        int[] transferQueries = new int[6];

        for (Direction direction : Direction.values()) {
            if (!pipe.isConnected(direction)) {
                continue;
            }

            int query = 0;

            for (Direction other : Direction.values()) {
                if (other != direction) {
                    query += sections.get(other).powerQuery;
                }
            }

            transferQueries[direction.ordinal()] = query;
        }

        // Forward requests to neighbouring RF pipes.
        if (!disabled) {
            for (Direction direction : Direction.values()) {
                int query = transferQueries[direction.ordinal()];

                if (query <= 0 || !pipe.isConnected(direction)) {
                    continue;
                }

                IPipe neighbour = pipe.getHolder()
                        .getNeighbourPipe(direction);

                if (neighbour == null
                        || !(neighbour.getFlow()
                        instanceof PipeFlowRedstoneFlux)) {
                    continue;
                }

                PipeFlowRedstoneFlux neighbourFlow =
                        (PipeFlowRedstoneFlux) neighbour.getFlow();

                neighbourFlow.requestPower(
                        direction.getOpposite(),
                        query
                );
            }
        }

        // Send display changes to clients.
        boolean changed = false;

        for (Direction direction : Direction.values()) {
            Section section = sections.get(direction);
            int index = direction.ordinal();

            if (previousFlows[index] != section.displayFlow
                    || previousDisplayPower[index] != section.displayPower) {
                changed = true;
                break;
            }
        }

        if (changed) {
            sendPayload(NET_POWER_AMOUNTS);
        }
    }

    private void tickClient() {
        clientDisplayFlowCentreLast = clientDisplayFlowCentre;

        for (Direction direction : Direction.values()) {
            Section section = sections.get(direction);

            section.clientDisplayFlowLast =
                    section.clientDisplayFlow;

            double difference = section.displayFlow.value
                    * 2.4
                    * direction.getAxisDirection().getStep();

            section.clientDisplayFlow =
                    (section.clientDisplayFlow + 16 + difference) % 16;

            double centreValue = getAxisValue(
                    clientDisplayFlowCentre,
                    direction.getAxis()
            );

            centreValue = (centreValue + 16 + difference / 2) % 16;

            clientDisplayFlowCentre = replaceAxisValue(
                    clientDisplayFlowCentre,
                    direction.getAxis(),
                    centreValue
            );
        }
    }

    private static double getAxisValue(
            Vec3 vector,
            Direction.Axis axis
    ) {
        return switch (axis) {
            case X -> vector.x;
            case Y -> vector.y;
            case Z -> vector.z;
        };
    }

    private static Vec3 replaceAxisValue(
            Vec3 vector,
            Direction.Axis axis,
            double value
    ) {
        return switch (axis) {
            case X -> new Vec3(value, vector.y, vector.z);
            case Y -> new Vec3(vector.x, value, vector.z);
            case Z -> new Vec3(vector.x, vector.y, value);
        };
    }

    private void step() {
        long now = pipe.getHolder().getPipeWorld().getGameTime();

        if (currentWorldTime != now) {
            currentWorldTime = now;

            for (Section section : sections.values()) {
                section.step();
            }
        }
    }

    private void requestPower(Direction from, int amount) {
        if (from == null || amount <= 0 || maxPower <= 0) {
            return;
        }

        step();

        Section section = sections.get(from);

        section.nextPowerQuery = Math.min(
                maxPower,
                section.nextPowerQuery + amount
        );
    }

    public int getPowerRequested(@Nullable Direction side) {
        int requested = 0;

        for (Direction direction : Direction.values()) {
            if (side == null || direction != side) {
                requested += sections.get(direction).powerQuery;
            }
        }

        return requested;
    }

    public double getMaxTransferForRender(float partialTicks) {
        return maxPower <= 0
                ? 0
                : maxPower / (double) DISPLAY_POWER_SCALE;
    }

    public class Section implements IEnergyStorage {

        public final Direction side;

        public double clientDisplayFlow;
        public double clientDisplayFlowLast;

        public int displayPower;
        public EnumFlow displayFlow = EnumFlow.STATIONARY;

        public int nextPowerQuery;
        public int internalNextPower;

        int powerQuery;
        int internalPower;

        int debugPowerInput;
        int debugPowerOutput;
        int debugPowerOffered;

        int powerAverage;

        public Section(Direction side) {
            this.side = side;

            clientDisplayFlow =
                    (side.getAxisDirection()
                            == Direction.AxisDirection.POSITIVE
                            ? 7 : 1) / 8.0;
        }

        void step() {
            powerQuery = nextPowerQuery;
            nextPowerQuery = 0;

            internalPower += internalNextPower;
            internalNextPower = 0;

            debugPowerInput = 0;
            debugPowerOutput = 0;
            debugPowerOffered = 0;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return isReceiver;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (!isReceiver || maxReceive <= 0) {
                return 0;
            }

            if (simulate) {
                int available = maxPower - internalPower
                        - internalNextPower;

                return Math.max(0, Math.min(maxReceive, available));
            }

            return maxReceive - receivePowerInternal(maxReceive);
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return internalPower + internalNextPower;
        }

        @Override
        public int getMaxEnergyStored() {
            return Math.max(0, maxPower);
        }

        int receivePowerInternal(int sent) {
            if (sent <= 0 || !isReceiver) {
                return sent;
            }

            PipeFlowRedstoneFlux.this.step();

            int available = maxPower
                    - internalNextPower
                    - internalPower;

            if (available <= 0) {
                return sent;
            }

            int accepted = Math.min(available, sent);

            debugPowerOffered += accepted;
            debugPowerInput += accepted;
            internalNextPower += accepted;

            return sent - accepted;
        }
    }

    public enum EnumFlow {
        IN(-1),
        OUT(1),
        STATIONARY(0);

        public final int value;

        EnumFlow(int value) {
            this.value = value;
        }
    }
}

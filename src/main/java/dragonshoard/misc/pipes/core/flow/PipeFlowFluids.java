package dragonshoard.misc.pipes.core.flow;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.api.core.IFluidFilter;
import dragonshoard.api.core.IFluidHandlerAdv;
import dragonshoard.api.core.SafeTimeTracker;
import dragonshoard.api.pipes.core.IFlowFluid;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeApi.FluidTransferInfo;
import dragonshoard.api.pipes.core.PipeEventFluid;
import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.api.tiles.IDebuggable;
import dragonshoard.core.config.BCCoreConfig;
import dragonshoard.core.util.MathUtil;
import dragonshoard.core.util.StringUtilBC;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fml.LogicalSide;

public class PipeFlowFluids extends PipeFlow implements IFlowFluid, IDebuggable {

    private static final int DIRECTION_COOLDOWN = 60;
    private static final int COOLDOWN_INPUT = -DIRECTION_COOLDOWN;
    private static final int COOLDOWN_OUTPUT = DIRECTION_COOLDOWN;

    private static final int BUCKET_VOLUME = 1000;

    public static final int NET_FLUID_AMOUNTS = 2;
    public static final double FLOW_MULTIPLIER = 0.016;

    private final FluidTransferInfo fluidTransferInfo =
            PipeApi.getFluidTransferInfo(pipe.getDefinition());

    public final int capacity = Math.max(
            BUCKET_VOLUME,
            fluidTransferInfo.transferPerTick * 10
    );

    private final Map<EnumPipePart, Section> sections =
            new EnumMap<>(EnumPipePart.class);

    @Nullable
    private FluidStack currentFluid;

    private int currentDelay;

    private final SafeTimeTracker tracker =
            new SafeTimeTracker(BCCoreConfig.networkUpdateRate, 4);

    private long lastMessage;
    private long lastMessageMinus1;

    @Nullable
    private FluidStack clientFluid;

    public PipeFlowFluids(IPipe pipe) {
        super(pipe);

        for (EnumPipePart part : EnumPipePart.VALUES) {
            sections.put(part, new Section(part));
        }

        setFluid(null);
    }

    public PipeFlowFluids(IPipe pipe, CompoundTag nbt) {
        super(pipe, nbt);

        for (EnumPipePart part : EnumPipePart.VALUES) {
            sections.put(part, new Section(part));
        }

        if (nbt.contains("fluid", CompoundTag.TAG_COMPOUND)) {
            setFluid(FluidStack.loadFluidStackFromNBT(
                    nbt.getCompound("fluid")
            ));
        } else {
            setFluid(null);
        }

        for (EnumPipePart part : EnumPipePart.VALUES) {
            String key = "tank[" + part.getIndex() + "]";

            if (!nbt.contains(key, CompoundTag.TAG_COMPOUND)) {
                continue;
            }

            CompoundTag sectionTag = nbt.getCompound(key);

            if (sectionTag.contains("FluidName")) {
                FluidStack storedFluid =
                        FluidStack.loadFluidStackFromNBT(sectionTag);

                if (currentFluid == null && !storedFluid.isEmpty()) {
                    setFluid(storedFluid);
                }

                if (!storedFluid.isEmpty()
                        && currentFluid != null
                        && storedFluid.isFluidEqual(currentFluid)) {
                    sections.get(part).readFromNbt(sectionTag);
                }
            } else {
                sections.get(part).readFromNbt(sectionTag);
            }
        }

        // The holder's initial/update NBT is the transport for pipe state.
        // Seed the client render snapshot from the server's persisted section
        // amounts so the renderer has fluid immediately after every update.
        if (pipe.getHolder().getPipeWorld() != null
                && pipe.getHolder().getPipeWorld().isClientSide) {
            clientFluid = currentFluid == null ? null : currentFluid.copy();

            for (Section section : sections.values()) {
                section.target = section.amount;
                section.clientAmountLast = section.amount;
                section.clientAmountThis = section.amount;
            }
        }
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();

        if (currentFluid != null && !currentFluid.isEmpty()) {
            nbt.put("fluid", currentFluid.writeToNBT(new CompoundTag()));

            for (EnumPipePart part : EnumPipePart.VALUES) {
                CompoundTag sectionTag = new CompoundTag();
                sections.get(part).writeToNbt(sectionTag);
                nbt.put("tank[" + part.getIndex() + "]", sectionTag);
            }
        }

        return nbt;
    }

    @Override
    public boolean canConnect(Direction face, PipeFlow other) {
        return other instanceof IFlowFluid;
    }

    @Override
    public boolean canConnect(Direction face, BlockEntity tile) {
        return tile != null
                && tile.getCapability(
                        ForgeCapabilities.FLUID_HANDLER,
                        face.getOpposite()
                ).isPresent();
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction facing
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            Section section = sections.get(EnumPipePart.fromFacing(facing));

            if (section != null) {
                return LazyOptional.of(() -> section).cast();
            }
        }

        return super.getCapability(capability, facing);
    }

    @Override
    public void addDrops(NonNullList<ItemStack> drops, int fortune) {
        super.addDrops(drops, fortune);

        /*
         * Fluid shard drops are handled by the fluid item integration.
         * Do not create a replacement item here unless that item has been
         * registered in the current Dragons-Hoard item registry.
         */
    }

    public boolean doesContainFluid() {
        for (Section section : sections.values()) {
            if (section.amount > 0) {
                return true;
            }
        }

        return false;
    }

    @Override
    public FluidStack tryExtractFluid(
            int millibuckets,
            Direction from,
            FluidStack filter,
            boolean simulate
    ) {
        FluidExtractor extractor = (amount, current, handler) -> {
            FluidStack requested = filter == null ? current : filter;

            if (requested == null) {
                return handler.drain(amount, simulate
                        ? FluidAction.SIMULATE
                        : FluidAction.EXECUTE);
            }

            return extractSimple(
                    amount,
                    requested,
                    handler,
                    simulate
            );
        };

        InteractionResultHolder<FluidStack> result =
                tryExtractFluidInternal(
                        millibuckets,
                        from,
                        extractor,
                        simulate
                );

        return result.getObject();
    }

    @Override
    public InteractionResultHolder<FluidStack> tryExtractFluidAdv(
            int millibuckets,
            Direction from,
            IFluidFilter filter,
            boolean simulate
    ) {
        FluidExtractor extractor = (amount, current, handler) -> {
            if (current != null && !current.isEmpty()) {
                if (!filter.matches(current)) {
                    return FluidStack.EMPTY;
                }

                return extractSimple(
                        amount,
                        current,
                        handler,
                        simulate
                );
            }

            if (handler instanceof IFluidHandlerAdv advanced) {
                return advanced.drain(
                        filter,
                        amount,
                        !simulate
                );
            }

            for (int tank = 0; tank < handler.getTanks(); tank++) {
                FluidStack contents = handler.getFluidInTank(tank);

                if (contents != null
                        && !contents.isEmpty()
                        && filter.matches(contents)) {
                    FluidStack extracted = extractSimple(
                            amount,
                            contents,
                            handler,
                            simulate
                    );

                    if (extracted != null && !extracted.isEmpty()) {
                        return extracted;
                    }
                }
            }

            return FluidStack.EMPTY;
        };

        return tryExtractFluidInternal(
                millibuckets,
                from,
                extractor,
                simulate
        );
    }

    @FunctionalInterface
    private interface FluidExtractor {
        @Nullable
        FluidStack extract(
                int amount,
                @Nullable FluidStack current,
                IFluidHandler handler
        );
    }

    private InteractionResultHolder<FluidStack> tryExtractFluidInternal(
            int millibuckets,
            @Nullable Direction from,
            FluidExtractor extractor,
            boolean simulate
    ) {
        if (from == null || millibuckets <= 0) {
            return new InteractionResultHolder<>(
                    InteractionResult.FAIL,
                    FluidStack.EMPTY
            );
        }

        IFluidHandler handler =
                pipe.getHolder().getCapabilityFromPipe(
                        from,
                        ForgeCapabilities.FLUID_HANDLER
                );

        if (handler == null) {
            return new InteractionResultHolder<>(
                    InteractionResult.PASS,
                    FluidStack.EMPTY
            );
        }

        Section section = sections.get(EnumPipePart.fromFacing(from));
        Section centre = sections.get(EnumPipePart.CENTER);

        int availableSpace =
                capacity * 2 - section.amount - centre.amount;

        millibuckets = Math.min(millibuckets, availableSpace);

        if (millibuckets <= 0) {
            return new InteractionResultHolder<>(
                    InteractionResult.FAIL,
                    FluidStack.EMPTY
            );
        }

        FluidStack extracted = extractor.extract(
                millibuckets,
                currentFluid,
                handler
        );

        if (extracted == null || extracted.isEmpty()) {
            return new InteractionResultHolder<>(
                    InteractionResult.FAIL,
                    FluidStack.EMPTY
            );
        }

        int amount = extracted.getAmount();

        if (currentFluid == null && !simulate) {
            setFluid(extracted.copy());
        }

        int inserted = section.fillInternal(amount, !simulate);
        int remaining = amount - inserted;

        inserted += centre.fillInternal(remaining, !simulate);

        if (!simulate) {
            section.ticksInDirection = COOLDOWN_INPUT;
        }

        if (inserted != amount) {
            throw new IllegalStateException(
                    "Pipe fluid extraction accepted " + inserted
                    + " of " + amount
                    + " mB from " + handler.getClass().getName()
            );
        }

        return new InteractionResultHolder<>(
                InteractionResult.SUCCESS,
                extracted
        );
    }

    @Nullable
    private static FluidStack extractSimple(
            int amount,
            FluidStack filter,
            IFluidHandler handler,
            boolean simulate
    ) {
        if (filter == null || filter.isEmpty()) {
            return handler.drain(
                    amount,
                    simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE
            );
        }

        FluidStack request = filter.copy();
        request.setAmount(amount);

        FluidStack drained = handler.drain(
                request,
                simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE
        );

        if (drained != null && !drained.isEmpty()
                && !request.isFluidEqual(drained)) {
            throw new IllegalStateException(
                    "Fluid handler drained a different fluid than requested. "
                    + "Requested: " + StringUtilBC.fluidToString(request)
                    + ", drained: " + StringUtilBC.fluidToString(drained)
                    + ", handler: " + handler.getClass().getName()
            );
        }

        return drained;
    }

    @Override
    public int insertFluidsForce(
            FluidStack fluid,
            @Nullable Direction from,
            boolean simulate
    ) {
        if (fluid == null || fluid.isEmpty()) {
            return 0;
        }

        if (currentFluid != null && !currentFluid.isFluidEqual(fluid)) {
            return 0;
        }

        Section centre = sections.get(EnumPipePart.CENTER);

        if (currentFluid == null && !simulate) {
            setFluid(fluid.copy());
        }

        int filled = centre.fill(fluid.getAmount(), !simulate);

        if (filled <= 0 || simulate) {
            return filled;
        }

        if (from != null) {
            sections.get(EnumPipePart.fromFacing(from))
                    .ticksInDirection = COOLDOWN_INPUT;
        }

        return filled;
    }

    @Override
    @Nullable
    public FluidStack extractFluidsForce(
            int millibuckets,
            int tank,
            @Nullable Direction from,
            boolean simulate
    ) {
        if (millibuckets <= 0 || currentFluid == null) {
            return null;
        }

        EnumPipePart part = tank >= 0 && tank < EnumPipePart.VALUES.length
                ? EnumPipePart.VALUES[tank]
                : from == null
                        ? EnumPipePart.CENTER
                        : EnumPipePart.fromFacing(from);

        Section section = sections.get(part);

        if (section == null || section.amount < millibuckets) {
            return null;
        }

        int drained = section.drainInternal(millibuckets, !simulate);

        if (drained <= 0) {
            return null;
        }

        FluidStack result = currentFluid.copy();
        result.setAmount(drained);

        if (!simulate && section.amount == 0) {
            clearFluidIfEmpty();
        }

        return result;
    }

    private void clearFluidIfEmpty() {
        for (Section section : sections.values()) {
            if (section.amount > 0) {
                return;
            }
        }

        setFluid(null);
    }

    @Override
    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        boolean client = pipe.getHolder().getPipeWorld().isClientSide;

        FluidStack fluid = client ? getFluidStackForRender() : currentFluid;

        left.add(" - FluidType = "
                + (fluid == null || fluid.isEmpty()
                        ? "empty"
                        : fluid.getDisplayName().getString()));

        for (EnumPipePart part : EnumPipePart.VALUES) {
            Section section = sections.get(part);

            if (section == null) {
                continue;
            }

            StringBuilder line = new StringBuilder(
                    " - " + (part.face == null
                            ? "Centre"
                            : part.face.getName()) + " = "
            );

            int amount = client ? section.target : section.amount;

            line.append(amount);
            line.append("mB ");
            line.append(section.getCurrentDirection());
            line.append(" (").append(section.ticksInDirection).append(")");

            line.append(" [");

            int last = -1;
            int skipped = 0;

            for (int incoming : section.incoming) {
                if (incoming != last) {
                    if (skipped > 0) {
                        line.append("...").append(skipped).append("... ");
                        skipped = 0;
                    }

                    last = incoming;
                    line.append(incoming).append(", ");
                } else {
                    skipped++;
                }
            }

            if (skipped > 0) {
                line.append("...").append(skipped).append("... ");
            }

            line.append("0]");
            left.add(line.toString());
        }
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    public FluidStack getFluidStackForRender() {
        return clientFluid;
    }

    @OnlyIn(Dist.CLIENT)
    public double[] getAmountsForRender(float partialTicks) {
        double[] amounts = new double[7];

        for (EnumPipePart part : EnumPipePart.VALUES) {
            Section section = sections.get(part);

            amounts[part.getIndex()] =
                    section.clientAmountLast * (1 - partialTicks)
                    + section.clientAmountThis * partialTicks;
        }

        return amounts;
    }

    @OnlyIn(Dist.CLIENT)
    public Vec3[] getOffsetsForRender(float partialTicks) {
        Vec3[] offsets = new Vec3[7];

        for (EnumPipePart part : EnumPipePart.VALUES) {
            Section section = sections.get(part);

            if (section.offsetLast != null && section.offsetThis != null) {
                offsets[part.getIndex()] = section.offsetLast
                        .scale(1 - partialTicks)
                        .add(section.offsetThis.scale(partialTicks));
            }
        }

        return offsets;
    }

    private void setFluid(@Nullable FluidStack fluid) {
        currentFluid = fluid == null || fluid.isEmpty()
                ? null
                : fluid.copy();

        currentDelay = Math.max(
                1,
                (int) fluidTransferInfo.transferDelayMultiplier
        );

        for (Section section : sections.values()) {
            section.incoming = new int[currentDelay];
            section.currentTime = 0;
            section.incomingTotalCache = 0;
            section.ticksInDirection = 0;
        }
    }

    @Override
    public void onTick() {
        Level level = pipe.getHolder().getPipeWorld();

        if (level.isClientSide) {
            for (EnumPipePart part : EnumPipePart.VALUES) {
                sections.get(part).tickClient();
            }

            return;
        }

        if (currentFluid != null) {
            int totalFluid = 0;
            boolean canOutput = false;

            for (EnumPipePart part : EnumPipePart.VALUES) {
                Section section = sections.get(part);

                section.currentTime =
                        (section.currentTime + 1) % currentDelay;

                section.advanceForMovement();

                totalFluid += section.amount;

                if (section.getCurrentDirection().canOutput()) {
                    canOutput = true;
                }
            }

            if (totalFluid == 0) {
                setFluid(null);
            } else {
                if (canOutput) {
                    moveFromPipe();
                }

                moveFromCenter();
                moveToCenter();
            }

            for (Section section : sections.values()) {
                if (section.ticksInDirection > 0) {
                    section.ticksInDirection--;
                } else if (section.ticksInDirection < 0) {
                    section.ticksInDirection++;
                }
            }
        }

        boolean send = false;

        for (Section section : sections.values()) {
            if (section.amount != section.lastSentAmount
                    || section.lastSentDirection
                            != Dir.get(section.ticksInDirection)) {
                send = true;
                break;
            }
        }

        if (send && tracker.markTimeIfDelay(level)) {
            sendPayload(NET_FLUID_AMOUNTS);
        }
    }

    private void moveFromPipe() {
        for (EnumPipePart part : EnumPipePart.FACES) {
            Section section = sections.get(part);

            if (!section.getCurrentDirection().canOutput()) {
                continue;
            }

            int maxDrain = section.drainInternal(
                    fluidTransferInfo.transferPerTick,
                    false
            );

            if (maxDrain <= 0) {
                continue;
            }

            PipeEventFluid.SideCheck sideCheck =
                    new PipeEventFluid.SideCheck(
                            pipe.getHolder(),
                            this,
                            currentFluid
                    );

            sideCheck.disallowAllExcept(part.face);
            pipe.getHolder().fireEvent(sideCheck);

            if (sideCheck.getOrder().size() != 1) {
                continue;
            }

            IFluidHandler handler =
                    pipe.getHolder().getCapabilityFromPipe(
                            part.face,
                            ForgeCapabilities.FLUID_HANDLER
                    );

            if (handler == null) {
                continue;
            }

            FluidStack fluidToPush = currentFluid.copy();
            fluidToPush.setAmount(maxDrain);

            int filled = handler.fill(
                    fluidToPush,
                    FluidAction.SIMULATE
            );

            if (filled > 0) {
                section.drainInternal(filled, true);
                section.ticksInDirection = COOLDOWN_OUTPUT;
            }
        }
    }

    private void moveFromCenter() {
        Section centre = sections.get(EnumPipePart.CENTER);

        int totalAvailable = centre.getMaxDrained();

        if (totalAvailable < 1) {
            return;
        }

        int flowRate = fluidTransferInfo.transferPerTick;

        Set<Direction> realDirections =
                EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.values()) {
            Section section = sections.get(
                    EnumPipePart.fromFacing(direction)
            );

            if (!section.getCurrentDirection().canOutput()) {
                continue;
            }

            if (section.getMaxFilled() > 0
                    && pipe.getHolder().getCapabilityFromPipe(
                            direction,
                            ForgeCapabilities.FLUID_HANDLER
                    ) != null) {
                realDirections.add(direction);
            }
        }

        if (realDirections.isEmpty()) {
            return;
        }

        PipeEventFluid.SideCheck sideCheck =
                new PipeEventFluid.SideCheck(
                        pipe.getHolder(),
                        this,
                        currentFluid
                );

        sideCheck.disallowAllExcept(realDirections);
        pipe.getHolder().fireEvent(sideCheck);

        List<Direction> directions =
                new ArrayList<>(sideCheck.getOrder());

        Collections.shuffle(directions);

        float minimum = Math.min(
                flowRate * realDirections.size(),
                totalAvailable
        ) / (float) flowRate / realDirections.size();

        for (Direction direction : directions) {
            Section section = sections.get(
                    EnumPipePart.fromFacing(direction)
            );

            int available = section.fill(flowRate, false);
            int amountToPush = (int) (available * minimum);

            if (amountToPush < 1) {
                amountToPush++;
            }

            amountToPush = centre.drainInternal(
                    amountToPush,
                    false
            );

            if (amountToPush <= 0) {
                continue;
            }

            int filled = section.fill(amountToPush, true);

            if (filled > 0) {
                centre.drainInternal(filled, true);
                section.ticksInDirection = COOLDOWN_OUTPUT;
            }
        }
    }

    private void moveToCenter() {
        int transferInCount = 0;

        Section centre = sections.get(EnumPipePart.CENTER);

        int spaceAvailable = capacity - centre.amount;

        if (spaceAvailable <= 0 || centre.getMaxFilled() <= 0) {
            return;
        }

        int flowRate = fluidTransferInfo.transferPerTick;

        List<EnumPipePart> faces = new ArrayList<>(
                Arrays.asList(EnumPipePart.FACES)
        );

        Collections.shuffle(faces);

        int[] inputPerTick = new int[6];

        for (EnumPipePart part : faces) {
            Section section = sections.get(part);

            inputPerTick[part.getIndex()] = 0;

            if (section.getCurrentDirection().canInput()) {
                inputPerTick[part.getIndex()] =
                        section.drainInternal(flowRate, false);

                if (inputPerTick[part.getIndex()] > 0) {
                    transferInCount++;
                }
            }
        }

        if (transferInCount == 0) {
            return;
        }

        int[] totalOffered = Arrays.copyOf(inputPerTick, 6);

        PipeEventFluid.PreMoveToCentre preMove =
                new PipeEventFluid.PreMoveToCentre(
                        pipe.getHolder(),
                        this,
                        currentFluid,
                        Math.min(flowRate, spaceAvailable),
                        totalOffered,
                        inputPerTick
                );

        pipe.getHolder().fireEvent(preMove);

        int[] fluidLeavingSide = new int[6];

        int left = Math.min(flowRate, spaceAvailable);

        float minimum = Math.min(
                flowRate * transferInCount,
                spaceAvailable
        ) / (float) flowRate / transferInCount;

        for (EnumPipePart part : EnumPipePart.FACES) {
            Section section = sections.get(part);
            int index = part.getIndex();

            if (inputPerTick[index] <= 0) {
                continue;
            }

            int amountToDrain = (int) (inputPerTick[index] * minimum);

            if (amountToDrain < 1) {
                amountToDrain++;
            }

            amountToDrain = Math.min(amountToDrain, left);

            int amountToPush = section.drainInternal(
                    amountToDrain,
                    false
            );

            if (amountToPush > 0) {
                fluidLeavingSide[index] = amountToPush;
                left -= amountToPush;
            }
        }

        int[] fluidEnteringCentre =
                Arrays.copyOf(fluidLeavingSide, 6);

        PipeEventFluid.OnMoveToCentre move =
                new PipeEventFluid.OnMoveToCentre(
                        pipe.getHolder(),
                        this,
                        currentFluid,
                        fluidLeavingSide,
                        fluidEnteringCentre
                );

        pipe.getHolder().fireEvent(move);

        for (EnumPipePart part : EnumPipePart.FACES) {
            Section section = sections.get(part);
            int index = part.getIndex();

            int leaving = fluidLeavingSide[index];

            if (leaving <= 0) {
                continue;
            }

            int actuallyDrained = section.drainInternal(
                    leaving,
                    true
            );

            if (actuallyDrained != leaving) {
                throw new IllegalStateException(
                        "Could not drain " + leaving + " mB from "
                        + part + ", drained " + actuallyDrained
                );
            }

            if (actuallyDrained > 0) {
                section.ticksInDirection = COOLDOWN_INPUT;
            }

            int entering = fluidEnteringCentre[index];

            if (entering > 0) {
                int actuallyFilled = centre.fill(
                        entering,
                        true
                );

                if (actuallyFilled != entering) {
                    throw new IllegalStateException(
                            "Could not fill " + entering + " mB from "
                            + part + ", filled " + actuallyFilled
                    );
                }
            }
        }
    }

    @Override
    public void writePayload(
            int id,
            FriendlyByteBuf buffer,
            LogicalSide side
    ) {
        if (side != LogicalSide.SERVER
                || (id != NET_FLUID_AMOUNTS
                    && id != NET_ID_FULL_STATE)) {
            return;
        }

        boolean full = id == NET_ID_FULL_STATE;

        buffer.writeBoolean(
                currentFluid != null && !currentFluid.isEmpty()
        );

        if (currentFluid != null && !currentFluid.isEmpty()) {
            currentFluid.writeToPacket(buffer);
        }

        for (EnumPipePart part : EnumPipePart.VALUES) {
            Section section = sections.get(part);

            if (full) {
                buffer.writeShort(section.amount);
            } else if (section.amount == section.lastSentAmount) {
                buffer.writeBoolean(false);
            } else {
                buffer.writeBoolean(true);
                buffer.writeShort(section.amount);
                section.lastSentAmount = section.amount;
            }

            Dir direction = Dir.get(section.ticksInDirection);

            buffer.writeEnum(direction);
            section.lastSentDirection = direction;
        }
    }

    @Override
    public void readPayload(
            int id,
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
        if (side != LogicalSide.CLIENT
                || (id != NET_FLUID_AMOUNTS
                    && id != NET_ID_FULL_STATE)) {
            return;
        }

        boolean full = id == NET_ID_FULL_STATE;

        if (buffer.readBoolean()) {
            clientFluid = FluidStack.readFromPacket(buffer);
        } else {
            clientFluid = null;
        }

        for (EnumPipePart part : EnumPipePart.VALUES) {
            Section section = sections.get(part);

            if (full || buffer.readBoolean()) {
                section.target = buffer.readShort();

                if (full) {
                    section.clientAmountLast = section.target;
                    section.clientAmountThis = section.target;
                }
            }

            Dir direction = buffer.readEnum(Dir.class);

            section.ticksInDirection = switch (direction) {
                case NONE -> 0;
                case IN -> COOLDOWN_INPUT;
                case OUT -> COOLDOWN_OUTPUT;
            };
        }

        lastMessageMinus1 = lastMessage;
        lastMessage = pipe.getHolder().getPipeWorld().getGameTime();
    }

    private class Section implements IFluidHandler {

        final EnumPipePart part;

        int amount;
        int lastSentAmount;

        Dir lastSentDirection = Dir.NONE;

        int currentTime;

        int[] incoming = new int[1];

        int incomingTotalCache;

        int ticksInDirection;

        int clientAmountThis;
        int clientAmountLast;

        int target;

        Vec3 offsetLast;
        Vec3 offsetThis;

        Section(EnumPipePart part) {
            this.part = part;
        }

        void writeToNbt(CompoundTag nbt) {
            nbt.putShort("capacity", (short) amount);
            nbt.putShort("lastSentAmount", (short) lastSentAmount);
            nbt.putShort("ticksInDirection", (short) ticksInDirection);

            for (int i = 0; i < incoming.length; i++) {
                nbt.putShort("in[" + i + "]", (short) incoming[i]);
            }
        }

        void readFromNbt(CompoundTag nbt) {
            amount = nbt.getShort("capacity");
            lastSentAmount = nbt.getShort("lastSentAmount");
            ticksInDirection = nbt.getShort("ticksInDirection");

            incomingTotalCache = 0;

            for (int i = 0; i < incoming.length; i++) {
                incoming[i] = nbt.getShort("in[" + i + "]");
                incomingTotalCache += incoming[i];
            }
        }

        int getMaxFilled() {
            int availableTotal = capacity - amount;

            int availableThisTick =
                    fluidTransferInfo.transferPerTick
                    - incoming[currentTime];

            return Math.min(availableTotal, availableThisTick);
        }

        int getMaxDrained() {
            return Math.min(
                    amount - incomingTotalCache,
                    fluidTransferInfo.transferPerTick
            );
        }

        int fill(int maxFill, boolean doFill) {
            int amountToFill = Math.min(
                    getMaxFilled(),
                    maxFill
            );

            if (amountToFill <= 0) {
                return 0;
            }

            if (doFill) {
                incoming[currentTime] += amountToFill;
                incomingTotalCache += amountToFill;
                amount += amountToFill;
            }

            return amountToFill;
        }

        int fillInternal(int maxFill, boolean doFill) {
            int amountToFill = Math.min(
                    capacity - amount,
                    maxFill
            );

            if (amountToFill <= 0) {
                return 0;
            }

            if (doFill) {
                incoming[currentTime] += amountToFill;
                incomingTotalCache += amountToFill;
                amount += amountToFill;
            }

            return amountToFill;
        }

        int drainInternal(int maxDrain, boolean doDrain) {
            maxDrain = Math.min(maxDrain, getMaxDrained());

            if (maxDrain <= 0) {
                return 0;
            }

            if (doDrain) {
                amount -= maxDrain;
            }

            return maxDrain;
        }

        void advanceForMovement() {
            incomingTotalCache -= incoming[currentTime];
            incoming[currentTime] = 0;
        }

        Dir getCurrentDirection() {
            return Dir.get(ticksInDirection);
        }

        boolean tickClient() {
            clientAmountLast = clientAmountThis;

            if (target != clientAmountThis) {
                int delta = target - clientAmountThis;

                long messageDelta = lastMessage - lastMessageMinus1;
                messageDelta = MathUtil.clamp(
                        (int) messageDelta,
                        1,
                        60
                );

                if (Math.abs(delta) < messageDelta) {
                    clientAmountThis += delta;
                } else {
                    clientAmountThis += delta / (int) messageDelta;
                }
            }

            if (offsetThis == null
                    || (clientAmountThis == 0 && clientAmountLast == 0)) {
                offsetThis = Vec3.ZERO;
            }

            offsetLast = offsetThis;

            if (part.face == null) {
                Vec3 direction = Vec3.ZERO;

                for (EnumPipePart candidate : EnumPipePart.FACES) {
                    Section section = sections.get(candidate);

                    if (section.ticksInDirection > 0) {
                        direction = direction.add(
                                candidate.face.getStepX(),
                                candidate.face.getStepY(),
                                candidate.face.getStepZ()
                        );
                    }
                }

                for (EnumPipePart candidate : EnumPipePart.FACES) {
                    Section section = sections.get(candidate);

                    if (section.ticksInDirection < 0) {
                        direction = direction.add(
                                -candidate.face.getStepX(),
                                -candidate.face.getStepY(),
                                -candidate.face.getStepZ()
                        );
                    }
                }

                direction = new Vec3(
                        Math.signum(direction.x),
                        Math.signum(direction.y),
                        Math.signum(direction.z)
                );

                offsetThis = offsetThis.add(
                        direction.scale(-FLOW_MULTIPLIER)
                );
            } else {
                double multiplier = Math.signum(ticksInDirection);

                offsetThis = offsetThis.add(
                        part.face.getStepX() * -FLOW_MULTIPLIER * multiplier,
                        part.face.getStepY() * -FLOW_MULTIPLIER * multiplier,
                        part.face.getStepZ() * -FLOW_MULTIPLIER * multiplier
                );
            }

            double dx = offsetThis.x >= 0.5 ? -1
                    : offsetThis.x <= -0.5 ? 1 : 0;
            double dy = offsetThis.y >= 0.5 ? -1
                    : offsetThis.y <= -0.5 ? 1 : 0;
            double dz = offsetThis.z >= 0.5 ? -1
                    : offsetThis.z <= -0.5 ? 1 : 0;

            if (dx != 0 || dy != 0 || dz != 0) {
                offsetThis = offsetThis.add(dx, dy, dz);
                offsetLast = offsetLast.add(dx, dy, dz);
            }

            return clientAmountThis > 0 || clientAmountLast > 0;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            if (tank != 0 || currentFluid == null || amount <= 0) {
                return FluidStack.EMPTY;
            }

            FluidStack stack = currentFluid.copy();
            stack.setAmount(amount);
            return stack;
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? capacity : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0
                    && stack != null
                    && !stack.isEmpty()
                    && (currentFluid == null
                        || currentFluid.isFluidEqual(stack));
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource == null || resource.isEmpty()
                    || !getCurrentDirection().canInput()
                    || !pipe.isConnected(part.face)) {
                return 0;
            }

            FluidStack offered = resource.copy();

            PipeEventFluid.TryInsert event =
                    new PipeEventFluid.TryInsert(
                            pipe.getHolder(),
                            PipeFlowFluids.this,
                            part.face,
                            offered
                    );

            pipe.getHolder().fireEvent(event);

            if (event.isCanceled()) {
                return 0;
            }

            if (currentFluid != null
                    && !currentFluid.isFluidEqual(offered)) {
                return 0;
            }

            boolean execute = action.execute();

            if (currentFluid == null && execute) {
                setFluid(offered.copy());
            }

            int filled = Section.this.fill(
                    offered.getAmount(),
                    execute
            );

            if (filled > 0 && execute) {
                ticksInDirection = COOLDOWN_INPUT;
            }

            return filled;
        }

        @Override
        public FluidStack drain(
                FluidStack resource,
                FluidAction action
        ) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(
                int maxDrain,
                FluidAction action
        ) {
            return FluidStack.EMPTY;
        }
    }

    private enum Dir {
        IN(-1),
        NONE(0),
        OUT(1);

        final byte nbtValue;

        Dir(int value) {
            nbtValue = (byte) value;
        }

        public boolean isInput() {
            return this == IN;
        }

        public boolean canInput() {
            return this != OUT;
        }

        public boolean isOutput() {
            return this == OUT;
        }

        public boolean canOutput() {
            return this != IN;
        }

        static Dir get(int direction) {
            if (direction == 0) {
                return NONE;
            }

            return direction < 0 ? IN : OUT;
        }
    }
}
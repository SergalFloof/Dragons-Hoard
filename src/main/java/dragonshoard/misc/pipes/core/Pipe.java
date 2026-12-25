
package dragonshoard.misc.pipes.core;

import java.util.EnumMap;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.api.core.InvalidInputDataException;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeConnectionAPI;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeEventConnectionChange;
import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.api.pipes.pluggable.PipePluggable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

public final class Pipe implements IPipe {

    private static final float DEFAULT_CONNECTION_DISTANCE = 0.25F;

    public final IPipeHolder holder;
    public final PipeDefinition definition;
    public final PipeBehaviour behaviour;
    public final PipeFlow flow;

    private DyeColor colour;
    private boolean updateMarked = true;

    private final EnumMap<Direction, Float> connected =
            new EnumMap<>(Direction.class);

    private final EnumMap<Direction, ConnectedType> types =
            new EnumMap<>(Direction.class);

    public Pipe(IPipeHolder holder, PipeDefinition definition) {
        this.holder = holder;
        this.definition = definition;
        this.behaviour = definition.logicConstructor.createBehaviour(this);
        this.flow = definition.flowType.creator.createFlow(this);
    }

    public Pipe(IPipeHolder holder, CompoundTag tag)
            throws InvalidInputDataException {

        this.holder = holder;

        String identifier = tag.getString("def");
        PipeDefinition loadedDefinition =
                PipeRegistry.INSTANCE.loadDefinition(identifier);

        this.definition = loadedDefinition;

        if (tag.contains("col", Tag.TAG_INT)) {
            this.colour = DyeColor.byId(tag.getInt("col"));
        }

        if (!definition.canBeColoured) {
            colour = null;
        }

        this.behaviour = definition.logicLoader.loadBehaviour(
                this,
                tag.getCompound("beh")
        );

        this.flow = definition.flowType.loader.loadFlow(
                this,
                tag.getCompound("flow")
        );

        ListTag connections = tag.getList("connections", Tag.TAG_COMPOUND);

        for (int i = 0; i < connections.size(); i++) {
            CompoundTag entry = connections.getCompound(i);

            Direction direction = Direction.byName(
                    entry.getString("direction")
            );

            if (direction == null) {
                continue;
            }

            int type = entry.getInt("type");

            if (type == 1) {
                connected.put(direction, DEFAULT_CONNECTION_DISTANCE);
                types.put(direction, ConnectedType.PIPE);
            } else if (type == 2) {
                connected.put(direction, DEFAULT_CONNECTION_DISTANCE);
                types.put(direction, ConnectedType.TILE);
            }
        }
    }

    public CompoundTag writeToNbt() {
        CompoundTag tag = new CompoundTag();

        tag.putString("def", definition.identifier.toString());

        if (colour != null) {
            tag.putInt("col", colour.getId());
        }

        tag.put("beh", behaviour.writeToNbt());
        tag.put("flow", flow.writeToNbt());

        ListTag connections = new ListTag();

        for (Direction direction : Direction.values()) {
            ConnectedType type = types.get(direction);

            if (type == null) {
                continue;
            }

            CompoundTag entry = new CompoundTag();
            entry.putString("direction", direction.getName());
            entry.putInt(
                    "type",
                    type == ConnectedType.PIPE ? 1 : 2
            );

            connections.add(entry);
        }

        tag.put("connections", connections);

        return tag;
    }

    @Override
    public IPipeHolder getHolder() {
        return holder;
    }

    @Override
    public PipeDefinition getDefinition() {
        return definition;
    }

    @Override
    public PipeBehaviour getBehaviour() {
        return behaviour;
    }

    @Override
    public PipeFlow getFlow() {
        return flow;
    }

    @Override
    public DyeColor getColour() {
        return colour;
    }

    @Override
    public void setColour(DyeColor colour) {
        if (definition.canBeColoured) {
            this.colour = colour;
            markForUpdate();
            holder.scheduleRenderUpdate();
            holder.scheduleNetworkUpdate(
                    IPipeHolder.PipeMessageReceiver.BEHAVIOUR
            );
        }
    }

    @Override
    @Nonnull
    public <T> LazyOptional<T> getCapability(
            @Nonnull Capability<T> capability,
            @Nullable Direction direction
    ) {
        LazyOptional<T> value =
                behaviour.getCapability(capability, direction);

        if (value.isPresent()) {
            return value;
        }

        return flow.getCapability(capability, direction);
    }

    public void onLoad() {
        markForUpdate();
    }

    public void onTick() {
        if (updateMarked) {
            updateConnections();
        }

        behaviour.onTick();
        flow.onTick();

        if (updateMarked) {
            updateConnections();
        }
    }

    public void postPluggableTick() {
        flow.postPluggableTick();
    }

    private void updateConnections() {
        if (holder.getPipeWorld().isClientSide) {
            return;
        }

        updateMarked = false;

        EnumMap<Direction, Float> oldConnections =
                new EnumMap<>(connected);

        connected.clear();
        types.clear();

        for (Direction direction : Direction.values()) {
            PipePluggable plug = holder.getPluggable(direction);

            if (plug != null && plug.isBlocking()) {
                continue;
            }

            BlockEntity neighbourTile =
                    holder.getNeighbourTile(direction);

            if (neighbourTile == null) {
                continue;
            }

            IPipe neighbourPipe =
                    holder.getNeighbourPipe(direction);

            if (neighbourPipe != null) {
                PipePluggable neighbourPlug =
                        neighbourTile.getCapability(
                                PipeApi.CAP_PLUG,
                                direction.getOpposite()
                        ).orElse(null);

                if (neighbourPlug == null || !neighbourPlug.isBlocking()) {
                    if (canPipesConnect(
                            direction,
                            this,
                            neighbourPipe
                    )) {
                        connected.put(
                                direction,
                                DEFAULT_CONNECTION_DISTANCE
                        );
                        types.put(direction, ConnectedType.PIPE);
                    }

                    continue;
                }
            }

            BlockPos neighbourPos =
                    holder.getPipePos().relative(direction);

            var level = holder.getPipeWorld();
            var state = level.getBlockState(neighbourPos);

            var customConnection =
                    PipeConnectionAPI.getCustomConnection(state.getBlock());

            float extension = DEFAULT_CONNECTION_DISTANCE;

            if (customConnection != null) {
                extension += customConnection.getExtension(
                        level,
                        neighbourPos,
                        direction.getOpposite(),
                        state
                );
            }

            boolean forced =
                    behaviour.shouldForceConnection(
                            direction,
                            neighbourTile
                    )
                    || flow.shouldForceConnection(
                            direction,
                            neighbourTile
                    );

            boolean allowed =
                    behaviour.canConnect(direction, neighbourTile)
                    && flow.canConnect(direction, neighbourTile);

            if (forced || allowed) {
                connected.put(direction, extension);
                types.put(direction, ConnectedType.TILE);
            }
        }

        if (!oldConnections.equals(connected)) {
            for (Direction direction : Direction.values()) {
                boolean wasConnected =
                        oldConnections.containsKey(direction);

                boolean isConnected =
                        connected.containsKey(direction);

                if (wasConnected != isConnected) {
                    IPipe neighbour =
                            holder.getNeighbourPipe(direction);

                    if (neighbour != null) {
                        neighbour.markForUpdate();
                    }

                    holder.fireEvent(
                            new PipeEventConnectionChange(
                                    holder,
                                    direction
                            )
                    );
                }
            }
        }

        holder.scheduleNetworkUpdate(
                IPipeHolder.PipeMessageReceiver.BEHAVIOUR
        );
    }

    public void addDrops(NonNullList<ItemStack> drops, int fortune) {
        var pipeItem = PipeApi.pipeRegistry.getItemForPipe(definition);

        if (pipeItem instanceof Item item) {
            ItemStack stack = new ItemStack(item);

            if (colour != null) {
                stack.getOrCreateTag().putInt("colour", colour.getId());
            }

            drops.add(stack);
        }

        flow.addDrops(drops, fortune);
        behaviour.addDrops(drops, fortune);
    }

    public static boolean canPipesConnect(
            Direction direction,
            IPipe first,
            IPipe second
    ) {
        return canColoursConnect(
                first.getColour(),
                second.getColour()
        )
        && canBehavioursConnect(
                direction,
                first.getBehaviour(),
                second.getBehaviour()
        )
        && canFlowsConnect(
                direction,
                first.getFlow(),
                second.getFlow()
        );
    }

    public static boolean canColoursConnect(
            DyeColor first,
            DyeColor second
    ) {
        return first == null || second == null || first == second;
    }

    public static boolean canBehavioursConnect(
            Direction direction,
            PipeBehaviour first,
            PipeBehaviour second
    ) {
        return first.canConnect(direction, second)
                && second.canConnect(direction.getOpposite(), first);
    }

    public static boolean canFlowsConnect(
            Direction direction,
            PipeFlow first,
            PipeFlow second
    ) {
        return first.canConnect(direction, second)
                && second.canConnect(direction.getOpposite(), first);
    }

    @Override
    public void markForUpdate() {
        updateMarked = true;
    }

    @Override
    public BlockEntity getConnectedTile(Direction direction) {
        if (!connected.containsKey(direction)) {
            return null;
        }

        BlockEntity neighbour = holder.getNeighbourTile(direction);

        if (neighbour == null && !holder.getPipeWorld().isClientSide) {
            markForUpdate();
        }

        return neighbour;
    }

    @Override
    public IPipe getConnectedPipe(Direction direction) {
        if (!connected.containsKey(direction)
                || getConnectedType(direction) != ConnectedType.PIPE) {
            return null;
        }

        IPipe neighbour = holder.getNeighbourPipe(direction);

        if (neighbour == null && !holder.getPipeWorld().isClientSide) {
            markForUpdate();
        }

        return neighbour;
    }

    @Override
    public boolean isConnected(Direction direction) {
        return connected.containsKey(direction);
    }

    @Override
    public ConnectedType getConnectedType(Direction direction) {
        return types.get(direction);
    }

    public float getConnectedDist(Direction direction) {
        return connected.getOrDefault(direction, 0.0F);
    }

    public void getDebugInfo(
            List<String> left,
            List<String> right,
            Direction side
    ) {
        left.add("Colour = " + colour);
        left.add("Definition = " + definition.identifier);

        if (behaviour instanceof dragonshoard.api.tiles.IDebuggable debug) {
            left.add("Behaviour:");
            debug.getDebugInfo(left, right, side);
            left.add("");
        } else {
            left.add("Behaviour = " + behaviour.getClass());
        }

        if (flow instanceof dragonshoard.api.tiles.IDebuggable debug) {
            left.add("Flow:");
            debug.getDebugInfo(left, right, side);
            left.add("");
        } else {
            left.add("Flow = " + flow.getClass());
        }

        for (Direction direction : Direction.values()) {
            right.add(
                    direction + " = "
                    + types.get(direction)
                    + ", "
                    + getConnectedDist(direction)
            );
        }
    }
}

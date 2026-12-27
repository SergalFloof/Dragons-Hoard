
package dragonshoard.misc.pipes.tile;

import java.io.IOException;
import java.util.EnumMap;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeEvent;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.misc.pipes.core.Pipe;
import dragonshoard.misc.pipes.core.PipeEventBus;
import dragonshoard.misc.pipes.core.PluggableHolder;

import dragonshoard.core.network.IPayloadReceiver;
import dragonshoard.core.network.MessageUpdateTile;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.util.MessageUtil;
import dragonshoard.registry.BlockEntityReg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import io.netty.buffer.Unpooled;

import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

public class TilePipeHolder extends BlockEntity implements IPipeHolder, IPayloadReceiver {

    private final EnumMap<Direction, PluggableHolder> pluggables =
            new EnumMap<>(Direction.class);
    
    public static final ModelProperty<TilePipeHolder> MODEL_DATA =
            new ModelProperty<>();

    private final PipeEventBus eventBus = new PipeEventBus();

    @Nullable
    private Pipe pipe;

    @Nullable
    private GameProfile owner;
    
    @Override
    public ModelData getModelData() {
        return ModelData.builder()
                .with(MODEL_DATA, this)
                .build();
    }

    private final int[] redstoneValues = new int[6];

    private boolean renderUpdateScheduled = true;
    private boolean connectionsDirty = true;

    public TilePipeHolder(
            BlockPos pos,
            BlockState state
    ) {
        super(BlockEntityReg.PIPE_HOLDER.get(), pos, state);

        for (Direction direction : Direction.values()) {
            pluggables.put(
                    direction,
                    new PluggableHolder(this, direction)
            );
        }
    }

    // Client synchronization

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // Persistence

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        if (pipe != null) {
            tag.put("pipe", pipe.writeToNbt());
        }

        CompoundTag plugs = new CompoundTag();

        for (Direction direction : Direction.values()) {
            CompoundTag plugTag =
                    pluggables.get(direction).writeToNbt();

            if (!plugTag.isEmpty()) {
                plugs.put(direction.getName(), plugTag);
            }
        }

        tag.put("plugs", plugs);

        tag.putIntArray("redstone", redstoneValues);

        if (owner != null) {
            tag.putUUID("owner", owner.getId());
            tag.putString("ownerName", owner.getName());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        pipe = null;

        if (tag.contains("pipe", CompoundTag.TAG_COMPOUND)) {
            try {
                pipe = new Pipe(
                        this,
                        tag.getCompound("pipe")
                );

                registerPipeHandlers();
            } catch (Exception exception) {
                pipe = null;
            }
        }

        CompoundTag plugs = tag.getCompound("plugs");

        for (Direction direction : Direction.values()) {
            pluggables.get(direction).readFromNbt(
                    plugs.getCompound(direction.getName())
            );
        }

        if (tag.contains("redstone")) {
            int[] saved = tag.getIntArray("redstone");

            if (saved.length == redstoneValues.length) {
                System.arraycopy(
                        saved,
                        0,
                        redstoneValues,
                        0,
                        redstoneValues.length
                );
            }
        }

        if (tag.hasUUID("owner")) {
            owner = new GameProfile(
                    tag.getUUID("owner"),
                    tag.getString("ownerName")
            );
        }

        connectionsDirty = true;

        // Pipe data arrives from the server through this NBT load on the client.
        // Refresh model data and explicitly rebuild this block's chunk render.
        requestModelDataUpdate();

        if (level != null && level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(
                    worldPosition,
                    state,
                    state,
                    0
            );
        }
    }

    private void registerPipeHandlers() {
        if (pipe == null) {
            return;
        }

        eventBus.registerHandler(pipe.getBehaviour());
        eventBus.registerHandler(pipe.getFlow());
    }

    // Pipe placement

    public void setPipe(IPipe pipe) {
        if (pipe == null) {
            this.pipe = null;
            setChanged();
            scheduleRenderUpdate();
            return;
        }

        if (!(pipe instanceof Pipe actualPipe)) {
            throw new IllegalArgumentException(
                    "Unsupported pipe implementation: "
                            + pipe.getClass().getName()
            );
        }

        this.pipe = actualPipe;
        registerPipeHandlers();
        requestModelDataUpdate();

        connectionsDirty = true;
        setChanged();
        scheduleRenderUpdate();
    }

    public void setOwner(GameProfile owner) {
        this.owner = owner;
        setChanged();
    }

    // Lifecycle and ticking

    @Override
    public void onLoad() {
        super.onLoad();

        if (pipe != null) {
            pipe.onLoad();
        }

        connectionsDirty = true;
    }

    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            TilePipeHolder tile
    ) {
        tile.tick();
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            TilePipeHolder tile
    ) {
        if (tile.pipe != null) {
            // Fluid flow packets update interpolation targets. Advance the
            // client flow every tick so every fluid pipe renders those updates.
            tile.pipe.getFlow().onTick();
        }
    }

    public void tick() {
        if (level == null || level.isClientSide) {
            return;
        }

        if (pipe != null) {
            pipe.onTick();
            pipe.postPluggableTick();
        }

        for (PluggableHolder holder : pluggables.values()) {
            holder.onTick();
        }

        if (connectionsDirty && pipe != null) {
            pipe.markForUpdate();
            connectionsDirty = false;
        }

        if (renderUpdateScheduled) {
            renderUpdateScheduled = false;
            level.sendBlockUpdated(
                    worldPosition,
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }

        setChanged();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();

        eventBus.fireEvent(
                new dragonshoard.api.pipes.core.PipeEventTileState.Invalidate(this)
        );
    }

    // IPipeHolder

    @Override
    public Level getPipeWorld() {
        return level;
    }

    @Override
    public BlockPos getPipePos() {
        return worldPosition;
    }

    @Override
    public BlockEntity getPipeTile() {
        return this;
    }

    @Override
    @Nullable
    public IPipe getPipe() {
        return pipe;
    }

    @Override
    public boolean canPlayerInteract(Player player) {
        return level != null
                && !player.isSpectator()
                && player.mayBuild();
    }

    @Override
    @Nullable
    public PipePluggable getPluggable(Direction direction) {
        if (direction == null) {
            return null;
        }

        PluggableHolder holder = pluggables.get(direction);
        return holder == null ? null : holder.pluggable;
    }

    @Override
    @Nullable
    public BlockEntity getNeighbourTile(Direction direction) {
        if (level == null || direction == null) {
            return null;
        }

        return level.getBlockEntity(
                worldPosition.relative(direction)
        );
    }

    @Override
    @Nullable
    public IPipe getNeighbourPipe(Direction direction) {
        BlockEntity neighbour = getNeighbourTile(direction);

        if (neighbour == null) {
            return null;
        }

        return neighbour.getCapability(
                PipeApi.CAP_PIPE,
                direction.getOpposite()
        ).orElse(null);
    }

    @Override
    @Nullable
    public <T> T getCapabilityFromPipe(
            Direction direction,
            @Nonnull Capability<T> capability
    ) {
        PipePluggable plug = getPluggable(direction);

        if (plug != null) {
            LazyOptional<T> plugCapability =
                    plug.getInternalCapability(capability);

            if (plugCapability.isPresent()) {
                return plugCapability.orElse(null);
            }

            if (plug.isBlocking()) {
                return null;
            }
        }

        if (pipe != null && pipe.isConnected(direction)) {
            BlockEntity neighbour = getNeighbourTile(direction);

            if (neighbour != null) {
                return neighbour.getCapability(
                        capability,
                        direction.getOpposite()
                ).orElse(null);
            }
        }

        return null;
    }

    @Override
    public GameProfile getOwner() {
        return owner;
    }

    @Override
    public boolean fireEvent(PipeEvent event) {
        return eventBus.fireEvent(event);
    }

    @Override
    public void scheduleRenderUpdate() {
        renderUpdateScheduled = true;
    }

    @Override
    public void scheduleNetworkUpdate(
            PipeMessageReceiver... receivers
    ) {
        setChanged();
        scheduleRenderUpdate();
    }

    @Override
    public void scheduleNetworkGuiUpdate(
            PipeMessageReceiver... receivers
    ) {
        setChanged();
    }

    @Override
    public void sendMessage(
            PipeMessageReceiver receiver,
            IWriter writer
    ) {
        setChanged();

        if (level == null || level.isClientSide) {
            return;
        }

        if (receiver == PipeMessageReceiver.FLOW) {
            // Flow updates are frequent and already have a compact payload.
            // Send that payload directly instead of relying on a block-entity
            // update tag, which is intended for state synchronization.
            PacketBufferBC payload = new PacketBufferBC(Unpooled.buffer());
            writer.write(payload);

            MessageUtil.sendToAllWatching(
                    level,
                    worldPosition,
                    new MessageUpdateTile(worldPosition, payload)
            );
            return;
        }

        // Other holder state still uses the normal block-entity update path.
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, 3);
    }

    @Override
    public void receivePayload(
            NetworkEvent.Context context,
            PacketBufferBC buffer
    ) throws IOException {
        if (context.getDirection().getReceptionSide() != LogicalSide.CLIENT) {
            return;
        }

        if (pipe == null || pipe.getFlow() == null) {
            return;
        }

        // PipeFlow.sendCustomPayload writes a presence flag followed by the
        // flow-specific payload id and its compact state data.
        if (!buffer.readBoolean()) {
            return;
        }

        int payloadId = buffer.readUnsignedShort();
        pipe.getFlow().readPayload(payloadId, buffer, LogicalSide.CLIENT);

        requestModelDataUpdate();
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 2);
        }
    }

    @Override
    public void sendGuiMessage(
            PipeMessageReceiver receiver,
            IWriter writer
    ) {
        setChanged();
    }

    @Override
    public void onPlayerOpen(Player player) {
    }

    @Override
    public void onPlayerClose(Player player) {
    }

    // Pluggables

    @Nullable
    public PipePluggable replacePluggable(
            Direction direction,
            @Nullable PipePluggable replacement
    ) {
        PluggableHolder holder = pluggables.get(direction);

        if (holder == null) {
            return null;
        }

        PipePluggable previous = holder.pluggable;

        if (previous == replacement) {
            return previous;
        }

        eventBus.unregisterHandler(previous);

        if (previous != null) {
            previous.onRemove();
        }

        holder.pluggable = replacement;
        eventBus.registerHandler(replacement);

        if (pipe != null) {
            pipe.markForUpdate();
        }

        connectionsDirty = true;
        scheduleRenderUpdate();
        setChanged();

        if (level != null) {
            level.updateNeighborsAt(
                    worldPosition,
                    getBlockState().getBlock()
            );
        }

        return previous;
    }

    public PipeEventBus getEventBus() {
        return eventBus;
    }

    // Redstone

    @Override
    public int getRedstoneInput(Direction direction) {
        if (level == null) {
            return 0;
        }

        if (direction == null) {
            return level.getBestNeighborSignal(worldPosition);
        }

        return level.getSignal(
                worldPosition.relative(direction),
                direction
        );
    }

    @Override
    public boolean setRedstoneOutput(
            Direction direction,
            int value
    ) {
        if (direction == null) {
            for (Direction face : Direction.values()) {
                redstoneValues[face.ordinal()] = value;
            }
        } else {
            redstoneValues[direction.ordinal()] = value;
        }

        if (level != null) {
            level.updateNeighborsAt(
                    worldPosition,
                    getBlockState().getBlock()
            );
        }

        setChanged();
        return true;
    }

    public int getRedstoneOutput(Direction direction) {
        return redstoneValues[direction.ordinal()];
    }

    // Capabilities

    @Override
    @Nonnull
    public <T> LazyOptional<T> getCapability(
            @Nonnull Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (direction != null) {
            PipePluggable plug = getPluggable(direction);

            if (plug != null) {
                LazyOptional<T> plugHolderCapability =
                        PipeApi.CAP_PLUG.orEmpty(
                                capability,
                                LazyOptional.of(() -> plug)
                        );

                if (plugHolderCapability.isPresent()) {
                    return plugHolderCapability;
                }

                LazyOptional<T> plugCapability =
                        plug.getCapability(capability);

                if (plugCapability.isPresent()) {
                    return plugCapability;
                }

                if (plug.isBlocking()) {
                    return LazyOptional.empty();
                }
            }
        }

        if (pipe != null) {
            LazyOptional<T> pipeHolderCapability =
                    PipeApi.CAP_PIPE.orEmpty(
                            capability,
                            LazyOptional.of(() -> pipe)
                    );

            if (pipeHolderCapability.isPresent()) {
                return pipeHolderCapability;
            }

            LazyOptional<T> pipeCapability =
                    pipe.getCapability(capability, direction);

            if (pipeCapability.isPresent()) {
                return pipeCapability;
            }
        }

        LazyOptional<T> holderCapability =
                PipeApi.CAP_PIPE_HOLDER.orEmpty(
                        capability,
                        LazyOptional.of(() -> this)
                );

        if (holderCapability.isPresent()) {
            return holderCapability;
        }

        return super.getCapability(capability, direction);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
    }
}

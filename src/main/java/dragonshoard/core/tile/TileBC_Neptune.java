
package dragonshoard.core.tile;

import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.IPlayerOwned;
import dragonshoard.arboretum.core.utils.BlockUtil;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.core.cache.CachedChunk;
import dragonshoard.core.cache.IChunkCache;
import dragonshoard.core.cache.ITileCache;
import dragonshoard.core.cache.TileCacheRet;
import dragonshoard.core.cache.TileCacheType;
import dragonshoard.core.cap.CapabilityHelper;
import dragonshoard.core.client.render.DetachedRenderer;
import dragonshoard.core.debug.BCAdvDebugging;
import dragonshoard.core.debug.IAdvDebugTarget;
import dragonshoard.core.delta.DeltaManager;
import dragonshoard.core.fluid.TankManager;
import dragonshoard.core.migrate.BCVersion;
import dragonshoard.core.network.IPayloadReceiver;
import dragonshoard.core.network.IPayloadWriter;
import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.MessageUpdateTile;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.tile.item.ItemHandlerManager;
import dragonshoard.core.util.ChunkUtil;
import dragonshoard.core.util.FakePlayerProvider;
import dragonshoard.core.util.MessageUtil;
import dragonshoard.core.util.PermissionUtil;
import dragonshoard.core.util.StringUtilBC;
import dragonshoard.core.util.data.IdAllocator;

import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.io.IOException;
import java.util.Set;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.joml.Vector3f;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.LogicalSide;

public abstract class TileBC_Neptune extends BlockEntity
        implements IPayloadReceiver, IAdvDebugTarget, IPlayerOwned {

    public static final boolean DEBUG =
            BCDebugging.shouldDebugLog("lib.tile");

    protected static final IdAllocator IDS = new IdAllocator("tile");

    public static final int NET_RENDER_DATA = IDS.allocId("RENDER_DATA");
    public static final int NET_GUI_DATA = IDS.allocId("GUI_DATA");
    public static final int NET_GUI_TICK = IDS.allocId("GUI_TICK");

    public static final int NET_REN_DELTA_SINGLE =
            IDS.allocId("REN_DELTA_SINGLE");
    public static final int NET_REN_DELTA_CLEAR =
            IDS.allocId("REN_DELTA_CLEAR");
    public static final int NET_GUI_DELTA_SINGLE =
            IDS.allocId("GUI_DELTA_SINGLE");
    public static final int NET_GUI_DELTA_CLEAR =
            IDS.allocId("GUI_DELTA_CLEAR");

    public static final int NET_ADV_DEBUG = IDS.allocId("DEBUG_DATA");
    public static final int NET_ADV_DEBUG_DISABLE =
            IDS.allocId("DEBUG_DISABLE");

    public static final int NET_REDRAW = IDS.allocId("REDRAW");

    protected final CapabilityHelper caps = new CapabilityHelper();
    protected final ItemHandlerManager itemManager =
            new ItemHandlerManager(this::onSlotChange);
    protected final TankManager tankManager = new TankManager();

    private final Set<Player> usingPlayers = Sets.newIdentityHashSet();

    private GameProfile owner;

    private final IChunkCache chunkCache = new CachedChunk(this);
    private final ITileCache tileCache =
            TileCacheType.NEIGHBOUR_CACHE.create(this);

    protected final DeltaManager deltaManager;

    protected TileBC_Neptune(BlockEntityType<?> type, BlockPos pos,
            BlockState state) {
        super(type, pos, state);

        this.deltaManager = new DeltaManager((gui, messageType, writer) -> {
            int id;

            if (messageType == DeltaManager.EnumDeltaMessage.ADD_SINGLE) {
                id = gui ? NET_GUI_DELTA_SINGLE : NET_REN_DELTA_SINGLE;
            } else if (messageType
                    == DeltaManager.EnumDeltaMessage.SET_VALUE) {
                id = gui ? NET_GUI_DELTA_CLEAR : NET_REN_DELTA_CLEAR;
            } else {
                throw new IllegalArgumentException(
                        "Unknown delta message type " + messageType
                );
            }

            if (gui) {
                createAndSendGuiMessage(id, writer);
            } else {
                createAndSendMessage(id, writer);
            }
        });

        caps.addProvider(itemManager);
    }

    public final BlockState getCurrentState() {
        Level level = getLevel();

        if (level == null) {
            return Blocks.AIR.defaultBlockState();
        }

        return BlockUtil.getBlockState(level, getBlockPos());
    }

    @Nullable
    public final BlockState getCurrentStateForBlock(Block expectedBlock) {
        BlockState state = getCurrentState();
        return state.getBlock() == expectedBlock ? state : null;
    }

    public final BlockState getNeighbourState(Direction offset) {
        return getOffsetState(offset.getNormal());
    }

    public final BlockState getOffsetState(Vec3i offset) {
        return getLocalState(getBlockPos().offset(offset));
    }

    public final BlockState getLocalState(BlockPos pos) {
        Level level = getLevel();

        if (level == null) {
            return Blocks.AIR.defaultBlockState();
        }

        if (DEBUG && !level.hasChunkAt(pos)) {
            BCLog.logger.warn(
                    "[lib.tile] Ghost-loading block at "
                            + StringUtilBC.blockPosToString(pos)
                            + " (from "
                            + StringUtilBC.blockPosToString(getBlockPos())
                            + ")"
            );
        }

        return BlockUtil.getBlockState(level, pos, true);
    }

    @Nullable
    public final BlockEntity getNeighbourTile(Direction offset) {
        TileCacheRet cached = tileCache.getTile(offset);

        if (cached != null) {
            return cached.tile;
        }

        Level level = getLevel();

        if (level == null) {
            return null;
        }

        BlockPos pos = getBlockPos().relative(offset);

        if (DEBUG && !level.hasChunkAt(pos)) {
            BCLog.logger.warn(
                    "[lib.tile] Ghost-loading tile at "
                            + StringUtilBC.blockPosToString(pos)
                            + " (from "
                            + StringUtilBC.blockPosToString(getBlockPos())
                            + ")"
            );
        }

        return BlockUtil.getTileEntity(level, pos, true);
    }

    @Nullable
    public final BlockEntity getOffsetTile(Vec3i offset) {
        return getLocalTile(getBlockPos().offset(offset));
    }

    @Nullable
    public final BlockEntity getLocalTile(BlockPos pos) {
        TileCacheRet cached = tileCache.getTile(pos);

        if (cached != null) {
            return cached.tile;
        }

        Level level = getLevel();

        if (level == null) {
            return null;
        }

        if (DEBUG && !level.hasChunkAt(pos)) {
            BCLog.logger.warn(
                    "[lib.tile] Ghost-loading tile at "
                            + StringUtilBC.blockPosToString(pos)
                            + " (from "
                            + StringUtilBC.blockPosToString(getBlockPos())
                            + ")"
            );
        }

        return BlockUtil.getTileEntity(level, pos, true);
    }

    @Nullable
    public final LevelChunk getContainingChunk() {
        return getChunk(getBlockPos());
    }

    @Nullable
    public final LevelChunk getChunk(BlockPos pos) {
        LevelChunk chunk = chunkCache.getChunk(pos);

        if (chunk == null) {
            Level level = getLevel();
            if (level == null) {
                return null;
            }

            return ChunkUtil.getChunk(level, pos, true);
        }

        return chunk;
    }

    public IdAllocator getIdAllocator() {
        return IDS;
    }

    public boolean cannotUpdate() {
        return !hasLevel();
    }

    public boolean shouldRefresh(Level level, BlockPos pos,
            BlockState oldState, BlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public void onExplode(Explosion explosion) {
    }

    public void onRemove() {
        Level level = getLevel();

        if (level == null || level.isClientSide) {
            return;
        }

        NonNullList<ItemStack> toDrop = NonNullList.create();
        addDrops(toDrop, 0);
        InventoryUtil.dropAll(level, getBlockPos(), toDrop);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        chunkCache.invalidate();
        tileCache.invalidate();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        chunkCache.invalidate();
        tileCache.invalidate();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        chunkCache.invalidate();
        tileCache.invalidate();
    }

    public void onChunkUnload() {
        chunkCache.invalidate();
        tileCache.invalidate();
    }

    public void addDrops(NonNullList<ItemStack> toDrop, int fortune) {
        itemManager.addDrops(toDrop);
    }

    public void onPlacedBy(LivingEntity placer, ItemStack stack) {
        Level level = getLevel();

        if (level == null || level.isClientSide) {
            return;
        }

        if (!(placer instanceof Player player)) {
            throw new IllegalArgumentException(
                    "Not a Player! (placer = " + placer + ")"
            );
        }

        owner = player.getGameProfile();

        if (owner.getId() == null) {
            throw new IllegalArgumentException(
                    "No UUID for owner! (" + placer + " -> " + owner + ")"
            );
        }
    }

    public void onPlayerOpen(Player player) {
        if (owner == null || owner == FakePlayerProvider.NULL_PROFILE) {
            owner = player.getGameProfile();

            if (owner.getId() == null) {
                throw new IllegalArgumentException(
                        "No UUID for owner! (" + player + " -> " + owner + ")"
                );
            }
        }

        sendNetworkUpdate(NET_GUI_DATA, player);
        usingPlayers.add(player);
    }

    public void onPlayerClose(Player player) {
        usingPlayers.remove(player);
    }

    public boolean onActivated(Player player, InteractionHand hand,
            Direction facing, float hitX, float hitY, float hitZ) {
        return false;
    }

    public void onNeighbourBlockChanged(Block block, BlockPos neighbour) {
        tileCache.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction facing
    ) {
        LazyOptional<T> result = caps.getCapability(capability, facing);

        if (result.isPresent()) {
            return result;
        }

        return super.getCapability(capability, facing);
    }

    protected void onSlotChange(IItemHandlerModifiable handler, int slot,
            @Nonnull ItemStack before, @Nonnull ItemStack after) {
        Level level = getLevel();

        if (level == null || !level.hasChunkAt(getBlockPos())) {
            return;
        }

        if (getCurrentState().hasBlockEntity()) {
            setChanged();
        } else {
            markChunkDirty();
        }
    }

    public void markChunkDirty() {
        Level level = getLevel();

        if (level != null) {
            setChanged();
            level.getChunkAt(getBlockPos()).setUnsaved(true);
        }
    }

    protected boolean hasOwner() {
        return owner != null;
    }

    @Override
    public GameProfile getOwner() {
        if (owner == null) {
            BCLog.logger.warn(
                    "[lib.tile] Unknown owner for " + getClass()
                            + " at "
                            + StringUtilBC.blockPosToString(getBlockPos())
            );

            owner = FakePlayerProvider.NULL_PROFILE;
        }

        return owner;
    }

    public PermissionUtil.PermissionBlock getPermBlock() {
        return new PermissionUtil.PermissionBlock(this, getBlockPos());
    }

    public boolean canEditOther(BlockPos other) {
        Level level = getLevel();

        return level != null && PermissionUtil.hasPermission(
                PermissionUtil.PERM_EDIT,
                getPermBlock(),
                PermissionUtil.createFrom(level, other)
        );
    }

    public boolean canPlayerEdit(Player player) {
        return PermissionUtil.hasPermission(
                PermissionUtil.PERM_EDIT,
                player,
                getPermBlock()
        );
    }

    public boolean canInteractWith(Player player) {
        Level level = getLevel();

        if (level == null || level.getBlockEntity(getBlockPos()) != this) {
            return false;
        }

        if (player.distanceToSqr(
                getBlockPos().getX() + 0.5D,
                getBlockPos().getY() + 0.5D,
                getBlockPos().getZ() + 0.5D
        ) > 64.0D) {
            return false;
        }

        return canPlayerEdit(player);
    }

    public final void redrawBlock() {
        if (!hasLevel()) {
            return;
        }

        Level level = getLevel();
        BlockState state = level.getBlockState(getBlockPos());

        if (level.isClientSide) {
            level.sendBlockUpdated(
                    getBlockPos(),
                    state,
                    state,
                    Block.UPDATE_CLIENTS
            );

            if (DEBUG) {
                Vec3 center = Vec3.atCenterOf(getBlockPos());
                level.addParticle(
                        ParticleTypes.HEART,
                        center.x,
                        center.y,
                        center.z,
                        0,
                        0,
                        0
                );
            }
        } else {
            sendNetworkUpdate(NET_REDRAW);
        }
    }

    public final void sendNetworkUpdate(int id) {
        if (!hasLevel()) {
            return;
        }

        MessageUpdateTile message = createNetworkUpdate(id);

        if (message == null) {
            return;
        }

        Level level = getLevel();

        if (level.isClientSide) {
            MessageManager.sendToServer(message);
        } else {
            MessageUtil.sendToAllWatching(level, getBlockPos(), message);
        }
    }

    public final void sendNetworkGuiTick(Player player) {
        if (!hasLevel() || getLevel().isClientSide
                || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        MessageUpdateTile message = createNetworkUpdate(NET_GUI_TICK);

        if (message == null || message.getPayloadSize() <= 2) {
            return;
        }

        MessageManager.sendTo(message, serverPlayer);
    }

    public final void sendNetworkGuiUpdate(int id) {
        if (!hasLevel()) {
            return;
        }

        for (Player player : usingPlayers) {
            sendNetworkUpdate(id, player);
        }
    }

    public final void sendNetworkUpdate(int id, Player target) {
        if (!hasLevel() || !(target instanceof ServerPlayer serverPlayer)) {
            return;
        }

        MessageUpdateTile message = createNetworkUpdate(id);

        if (message != null) {
            MessageManager.sendTo(message, serverPlayer);
        }
    }

    public final MessageUpdateTile createNetworkUpdate(int id) {
        if (!hasLevel()) {
            BCLog.logger.warn(
                    "Did not have a level at " + getBlockPos() + "!"
            );
            return null;
        }

        LogicalSide side = getLevel().isClientSide
                ? LogicalSide.CLIENT
                : LogicalSide.SERVER;

        return createMessage(id, buffer -> writePayload(id, buffer, side));
    }

    public final void createAndSendMessage(int id, IPayloadWriter writer) {
        if (!hasLevel()) {
            return;
        }

        MessageUpdateTile message = createMessage(id, writer);

        if (getLevel().isClientSide) {
            MessageManager.sendToServer(message);
        } else {
            MessageUtil.sendToAllWatching(
                    getLevel(),
                    getBlockPos(),
                    message
            );
        }
    }

    public final void createAndSendGuiMessage(int id, IPayloadWriter writer) {
        if (!hasLevel()) {
            return;
        }

        MessageUpdateTile message = createMessage(id, writer);

        if (getLevel().isClientSide) {
            MessageManager.sendToServer(message);
        } else {
            MessageUtil.sendToPlayers(usingPlayers, message);
        }
    }

    public final void createAndSendMessage(int id, ServerPlayer player,
            IPayloadWriter writer) {
        if (hasLevel()) {
            MessageManager.sendTo(
                    createMessage(id, writer),
                    player
            );
        }
    }

    public final void createAndSendGuiMessage(int id, ServerPlayer player,
            IPayloadWriter writer) {
        if (usingPlayers.contains(player)) {
            createAndSendMessage(id, player, writer);
        }
    }

    public final MessageUpdateTile createMessage(int id,
            IPayloadWriter writer) {
        PacketBufferBC buffer = new PacketBufferBC(Unpooled.buffer());
        buffer.writeShort(id);
        writer.write(buffer);
        return new MessageUpdateTile(getBlockPos(), buffer);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return super.getUpdateTag();
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        readUpdateData(tag);
    }

    private void writeUpdateData(CompoundTag tag) {
        if (!hasLevel()) {
            return;
        }

        ByteBuf buffer = Unpooled.buffer();
        buffer.writeShort(NET_RENDER_DATA);

        writePayload(
                NET_RENDER_DATA,
                new PacketBufferBC(buffer),
                getLevel().isClientSide
                        ? LogicalSide.CLIENT
                        : LogicalSide.SERVER
        );

        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.readBytes(bytes);
        tag.putByteArray("d", bytes);
    }

    private void readUpdateData(CompoundTag tag) {
        if (!tag.contains("d", CompoundTag.TAG_BYTE_ARRAY)) {
            return;
        }

        byte[] bytes = tag.getByteArray("d");

        if (bytes.length < 2) {
            BCLog.logger.warn(
                    "[lib.tile] Received an update tag without data: " + tag
            );
            return;
        }

        ByteBuf byteBuf = Unpooled.copiedBuffer(bytes);
        PacketBufferBC buffer = new PacketBufferBC(byteBuf);

        try {
            int id = buffer.readUnsignedShort();

            readPayload(
                    id,
                    buffer,
                    getLevel() != null && getLevel().isClientSide
                            ? LogicalSide.CLIENT
                            : LogicalSide.SERVER,
                    null
            );

            MessageUtil.ensureEmpty(
                    buffer,
                    getLevel() != null && getLevel().isClientSide,
                    getClass() + ", id = " + IDS.getNameFor(id)
            );

            spawnReceiveParticles(id);
        } catch (IOException exception) {
            throw new RuntimeException(
                    "Received an update tag that failed to read correctly!",
                    exception
            );
        } finally {
            buffer.release();
        }
    }

    private void spawnReceiveParticles(int id) {
        if (!DEBUG || getLevel() == null) {
            return;
        }

        String name = IDS.getNameFor(id);

        double x = getBlockPos().getX() + 0.5D;
        double y = getBlockPos().getY() + 0.5D;
        double z = getBlockPos().getZ() + 0.5D;

        double r = 0.01D + (id & 0x3) / 4.0D;
        double g = 0.01D + (id / 4 & 0x3) / 4.0D;
        double b = 0.01D + (id / 16 & 0x3) / 4.0D;

        new DustParticleOptions(
        	    new Vector3f((float) r, (float) g, (float) b),
        	    1.0F
        	);
    }

    @Override
    public void receivePayload(NetworkEvent.Context context,
            PacketBufferBC buffer) throws IOException {
        int id = buffer.readUnsignedShort();

        readPayload(
                id,
                buffer,
                context.getDirection().getReceptionSide(),
                context
        );

        MessageUtil.ensureEmpty(
                buffer,
                context.getDirection().getReceptionSide()
                        == LogicalSide.CLIENT,
                getClass() + ", id = " + IDS.getNameFor(id)
        );

        if (context.getDirection().getReceptionSide()
                == LogicalSide.CLIENT) {
            spawnReceiveParticles(id);
        }
    }

    public void writePayload(int id, PacketBufferBC buffer,
            LogicalSide side) {
        if (id == NET_GUI_DATA) {
            writePayload(NET_RENDER_DATA, buffer, side);

            if (side == LogicalSide.SERVER) {
                MessageUtil.writeGameProfile(buffer, owner);
            }
        }

        if (side == LogicalSide.SERVER) {
            if (id == NET_RENDER_DATA) {
                deltaManager.writeDeltaState(false, buffer);
            } else if (id == NET_GUI_DATA) {
                deltaManager.writeDeltaState(true, buffer);
            }
        }
    }

    public void readPayload(int id, PacketBufferBC buffer,
            LogicalSide side, @Nullable NetworkEvent.Context context)
            throws IOException {
        if (id == NET_GUI_DATA) {
            readPayload(NET_RENDER_DATA, buffer, side, context);

            if (side == LogicalSide.CLIENT) {
                owner = MessageUtil.readGameProfile(buffer);
            }
        }

        if (side == LogicalSide.CLIENT) {
            if (id == NET_RENDER_DATA) {
                deltaManager.receiveDeltaData(
                        false,
                        DeltaManager.EnumDeltaMessage.CURRENT_STATE,
                        buffer
                );
            } else if (id == NET_GUI_DATA) {
                deltaManager.receiveDeltaData(
                        true,
                        DeltaManager.EnumDeltaMessage.CURRENT_STATE,
                        buffer
                );
            } else if (id == NET_REN_DELTA_SINGLE) {
                deltaManager.receiveDeltaData(
                        false,
                        DeltaManager.EnumDeltaMessage.ADD_SINGLE,
                        buffer
                );
            } else if (id == NET_GUI_DELTA_SINGLE) {
                deltaManager.receiveDeltaData(
                        true,
                        DeltaManager.EnumDeltaMessage.ADD_SINGLE,
                        buffer
                );
            } else if (id == NET_REN_DELTA_CLEAR) {
                deltaManager.receiveDeltaData(
                        false,
                        DeltaManager.EnumDeltaMessage.SET_VALUE,
                        buffer
                );
            } else if (id == NET_GUI_DELTA_CLEAR) {
                deltaManager.receiveDeltaData(
                        true,
                        DeltaManager.EnumDeltaMessage.SET_VALUE,
                        buffer
                );
            } else if (id == NET_REDRAW) {
                redrawBlock();
            } else if (id == NET_ADV_DEBUG) {
                BCAdvDebugging.setClientDebugTarget(this);
            } else if (id == NET_ADV_DEBUG_DISABLE) {
                if (BCAdvDebugging.INSTANCE.targetClient == this) {
                    BCAdvDebugging.setClientDebugTarget(null);
                }
            }
        }
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);

        migrateOldNBT(nbt.getInt("data-version"), nbt);

        deltaManager.readFromNBT(nbt.getCompound("deltas"));

        if (nbt.contains("owner", CompoundTag.TAG_COMPOUND)) {
            owner = NbtUtils.readGameProfile(nbt.getCompound("owner"));
        }

        if (nbt.contains("items", CompoundTag.TAG_COMPOUND)) {
            itemManager.deserializeNBT(nbt.getCompound("items"));
        }

        if (nbt.contains("tanks", CompoundTag.TAG_COMPOUND)) {
            tankManager.deserializeNBT(nbt.getCompound("tanks"));
        }
    }

    protected void migrateOldNBT(int version, CompoundTag tag) {
        CompoundTag oldTank = tag.getCompound("tank");

        if (!oldTank.isEmpty()) {
            CompoundTag tanks = new CompoundTag();
            tanks.put("tank", oldTank.copy());
            tag.put("tanks", tanks);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt); 

        nbt.putInt("data-version", BCVersion.CURRENT.dataVersion);
        nbt.put("deltas", deltaManager.writeToNBT());

        if (owner != null && owner.isComplete()
                && owner != FakePlayerProvider.NULL_PROFILE) {
            nbt.put("owner", NbtUtils.writeGameProfile(new CompoundTag(), owner));
        }

        CompoundTag items = itemManager.serializeNBT();

        if (!items.isEmpty()) {
            nbt.put("items", items);
        }

        CompoundTag tanks = tankManager.serializeNBT();

        if (!tanks.isEmpty()) {
            nbt.put("tanks", tanks);
        }
    }

    public boolean isBeingDebugged() {
        return BCAdvDebugging.isBeingDebugged(this);
    }

    public void enableDebugging() {
        if (level == null || level.isClientSide) {
            return;
        }
        BCAdvDebugging.setCurrentDebugTarget(this);
    }

    @Override
    public void disableDebugging() {
        sendNetworkUpdate(NET_ADV_DEBUG_DISABLE);
    }

    @Override
    public boolean doesExistInWorld() {
        return hasLevel()
                && !isRemoved()
                && getLevel().getBlockEntity(getBlockPos()) == this;
    }

    @Override
    public void sendDebugState() {
        sendNetworkUpdate(NET_ADV_DEBUG);
    }

    @Override
    public DetachedRenderer.IDetachedRenderer getDebugRenderer() {
        return null;
    }
}

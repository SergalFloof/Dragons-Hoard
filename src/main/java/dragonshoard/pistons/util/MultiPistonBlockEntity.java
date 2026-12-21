package dragonshoard.pistons.tileEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import dragonshoard.pistons.blocks.ExtendedPistonBlock;
import dragonshoard.pistons.blocks.PistonRod;
import dragonshoard.registry.BlockEntitieReg;
import dragonshoard.registry.BlockReg;

import java.util.HashSet;
import java.util.Set;

public class MultiPistonBlockEntity extends BlockEntity {

    private BlockState storedState = Blocks.AIR.defaultBlockState();
    private Direction facing = Direction.NORTH;
    private boolean extending;
    private boolean isHeadCarrier;
    private int travelDistance;

    private float progress;
    private float prevProgress;
    private boolean finished;

    public MultiPistonBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntitieReg.PISTONS.get(), pos, state);
    }

    public void initMovement(
            BlockState storedState,
            Direction facing,
            boolean extending,
            boolean isHeadCarrier,
            int travelDistance) {

        this.storedState = storedState != null ? storedState : Blocks.AIR.defaultBlockState();
        this.facing = facing;
        this.extending = extending;
        this.isHeadCarrier = isHeadCarrier;
        this.travelDistance = Math.max(1, travelDistance);
        this.progress = 0.0F;
        this.prevProgress = 0.0F;
        this.finished = false;

        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public BlockState getStoredState() {
        return storedState;
    }

    public Direction getFacing() {
        return facing;
    }

    public boolean isExtending() {
        return extending;
    }

    public boolean isHeadCarrier() {
        return isHeadCarrier;
    }

    public int getTravelDistance() {
        return travelDistance;
    }

    public float getInterpolatedProgress(float partialTick) {
        float raw = prevProgress + (progress - prevProgress) * partialTick;
        return Math.max(0.0F, Math.min(1.0F, raw));
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MultiPistonBlockEntity be) {
        if (be.finished) {
            return;
        }

        be.prevProgress = be.progress;

        if (be.prevProgress >= 1.0F) {
            if (!level.isClientSide) {
                be.completeMovement(level, pos);
            }
            return;
        }

        float step = Math.max(0.25F, 0.5F / Math.max(1.0F, be.travelDistance * 0.35F));
        be.progress = Math.min(1.0F, be.progress + step);

        if (!level.isClientSide) {
            if (be.extending) {
                be.pushEntitiesAlongSweep(level, pos, step * be.travelDistance);
            }
            be.setChanged();
        }
    }

    private void completeMovement(Level level, BlockPos pos) {
        if (finished || level.getBlockEntity(pos) != this) {
            return;
        }
        finished = true;

        if (isHeadCarrier && extending && travelDistance > 1) {
            BlockState rodState = BlockReg.PISTON_ROD.get().defaultBlockState()
                    .setValue(PistonRod.FACING, facing);
            for (int i = 1; i != travelDistance; i++) {
                BlockPos rodPos = pos.relative(facing.getOpposite(), i);
                BlockState existing = level.getBlockState(rodPos);
                if (existing.isAir() || existing.is(BlockReg.PISTON_ROD.get())) {
                    level.setBlock(rodPos, rodState, Block.UPDATE_ALL);
                }
            }
        }

        if (!level.getBlockState(pos).isAir()) {
            level.setBlock(pos, storedState, Block.UPDATE_ALL);
            if (storedState.getBlock() instanceof ExtendedPistonBlock piston) {
                piston.evaluateRedstone(level, pos, storedState);
            }
        }
    }

    private void pushEntitiesAlongSweep(Level level, BlockPos destPos, float deltaBlocks) {
        if (deltaBlocks <= 0.0F) {
            return;
        }

        Vec3 delta = new Vec3(
                facing.getStepX() * (deltaBlocks + 0.05D),
                facing.getStepY() * (deltaBlocks + 0.05D),
                facing.getStepZ() * (deltaBlocks + 0.05D)
        );

        Set<Entity> moved = new HashSet<>();
        BlockPos cursor = destPos;

        for (int i = 0; i != travelDistance + 1; i++) {
            VoxelShape shape = storedState.getCollisionShape(level, cursor, CollisionContext.empty());
            for (AABB box : shape.toAabbs()) {
                AABB worldBox = box.move(cursor.getX(), cursor.getY(), cursor.getZ());
                for (Entity entity : level.getEntities(null, worldBox)) {
                    if (moved.add(entity)) {
                        entity.move(MoverType.PISTON, delta);
                        entity.hurtMarked = true;
                    }
                }
            }
            cursor = cursor.relative(facing.getOpposite());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("StoredState", NbtUtils.writeBlockState(storedState));
        tag.putInt("Facing", facing.get3DDataValue());
        tag.putBoolean("Extending", extending);
        tag.putBoolean("HeadCarrier", isHeadCarrier);
        tag.putInt("TravelDistance", travelDistance);
        tag.putFloat("Progress", progress);
        tag.putFloat("PrevProgress", prevProgress);
        tag.putBoolean("Finished", finished);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("StoredState", CompoundTag.TAG_COMPOUND)) {
            var lookup = level != null
                    ? level.holderLookup(Registries.BLOCK)
                    : BuiltInRegistries.BLOCK.asLookup();
            storedState = NbtUtils.readBlockState(lookup, tag.getCompound("StoredState"));
        } else {
            storedState = Blocks.AIR.defaultBlockState();
        }
        facing = Direction.from3DDataValue(tag.getInt("Facing"));
        extending = tag.getBoolean("Extending");
        isHeadCarrier = tag.getBoolean("HeadCarrier");
        travelDistance = Math.max(1, tag.getInt("TravelDistance"));
        progress = Math.max(0.0F, Math.min(1.0F, tag.getFloat("Progress")));
        prevProgress = Math.max(0.0F, Math.min(1.0F, tag.getFloat("PrevProgress")));
        finished = tag.getBoolean("Finished");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            load(pkt.getTag());
        }
    }
}

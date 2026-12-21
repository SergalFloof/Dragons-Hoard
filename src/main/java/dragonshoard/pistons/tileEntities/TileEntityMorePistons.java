package dragonshoard.pistons.tileEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashSet;
import java.util.Set;

import dragonshoard.pistons.blocks.GenericPistonBlock;
import dragonshoard.pistons.blocks.PistonRod;
import dragonshoard.registry.BlockEntitieReg;


public class TileEntityMorePistons extends BlockEntity {

    private BlockState storedBlockState = Blocks.AIR.defaultBlockState();
    private Direction orientation = Direction.NORTH;

    private boolean extending;
    private boolean shouldHeadBeRendered;
    private boolean isBlockPiston;

    public int distance;

    private float progress;
    private float lastProgress;

    private boolean movementFinished;

    public TileEntityMorePistons(BlockPos pos, BlockState state) {
        super(BlockEntitieReg.MORE_PISTONS.get(), pos, state);
    }

    public void setMovementData(
            BlockState storedBlockState,
            Direction orientation,
            boolean extending,
            boolean shouldHeadBeRendered,
            int distance,
            boolean isBlockPiston) {

        this.storedBlockState = storedBlockState == null
                ? Blocks.AIR.defaultBlockState()
                : storedBlockState;

        this.orientation = orientation;
        this.extending = extending;
        this.shouldHeadBeRendered = shouldHeadBeRendered;
        this.distance = Math.max(0, distance);
        this.isBlockPiston = isBlockPiston;

        this.progress = 0.0F;
        this.lastProgress = 0.0F;
        this.movementFinished = false;

        setChanged();

        if (level != null) {
            level.sendBlockUpdated(
                    worldPosition,
                    getBlockState(),
                    getBlockState(),
                    Block.UPDATE_ALL
            );
        }
    }

    public BlockState getStoredBlockState() {
        return storedBlockState;
    }

    public Direction getOrientation() {
        return orientation;
    }

    public boolean isExtending() {
        return extending;
    }

    public boolean shouldRenderHead() {
        return shouldHeadBeRendered;
    }

    public boolean isBlockPiston() {
        return isBlockPiston;
    }

    public int getDistance() {
        return distance;
    }

    public float getProgress(float partialTick) {
        return Math.max(
                0.0F,
                Math.min(
                        1.0F,
                        lastProgress + (progress - lastProgress) * partialTick
                )
        );
    }

    public static void tick(
            Level level,
            BlockPos pos,
            BlockState state,
            TileEntityMorePistons blockEntity) {

        if (blockEntity.movementFinished) {
            return;
        }

        blockEntity.lastProgress = blockEntity.progress;

        // The legacy piston finishes on the tick after progress reaches 1.
        if (blockEntity.lastProgress >= 1.0F) {
            if (!level.isClientSide) blockEntity.finishMovement(level, pos);
            return;
        }

        blockEntity.progress = Math.min(1.0F, blockEntity.progress + 0.5F);

        if (!level.isClientSide) {
            if (blockEntity.isBlockPiston) blockEntity.updatePistonRods();
            if (blockEntity.extending) blockEntity.pushEntities(level, pos);
            blockEntity.setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }

    private void finishMovement(Level level, BlockPos pos) {
        if (movementFinished) {
            return;
        }

        movementFinished = true;

        if (level.getBlockEntity(pos) != this) {
            return;
        }

        if (isBlockPiston && distance > 0) {
            if (extending) placeAllPistonRods();
            else removeAllPistonRods();
        }

        if (!level.getBlockState(pos).isAir()) {
            BlockState finishedState = storedBlockState;
            level.setBlock(pos, finishedState, Block.UPDATE_ALL);

            // The legacy piston rechecked its redstone state after its base
            // was restored, allowing a powered piston to reactivate.
            if (finishedState.getBlock() instanceof GenericPistonBlock piston) {
                piston.checkForMovement(level, pos, finishedState);
            }
        }
    }


    private void updatePistonRods() {
        if (level == null || distance <= 0) {
            return;
        }

        int moved = Math.min(distance, (int) Math.floor(progress * distance));

        if (extending) {
            BlockPos basePos = worldPosition.relative(orientation, -distance);

            for (int i = 1; i <= moved && i < distance; i++) {
                BlockPos rodPos = basePos.relative(orientation, i);
                BlockState existing = level.getBlockState(rodPos);

                if (existing.isAir() || existing.is(dragonshoard.registry.BlockReg.PISTON_ROD.get())) {
                    level.setBlock(
                            rodPos,
                            dragonshoard.registry.BlockReg.PISTON_ROD.get().defaultBlockState()
                                    .setValue(PistonRod.FACING, orientation),
                            Block.UPDATE_ALL
                    );
                }
            }
        } else {
            for (int i = distance; i >= distance - moved; i--) {
                if (i <= 0) {
                    continue;
                }

                BlockPos rodPos = worldPosition.relative(orientation, i);
                BlockState existing = level.getBlockState(rodPos);

                if (existing.is(dragonshoard.registry.BlockReg.PISTON_ROD.get())
                        || existing.is(dragonshoard.registry.BlockReg.PISTON_EXTENSION.get())) {
                    level.removeBlock(rodPos, false);
                }
            }
        }
    }

    private void placeAllPistonRods() {
        if (level == null) return;
        BlockPos basePos = worldPosition.relative(orientation, -distance);
        for (int i = 1; i < distance; i++) {
            BlockPos rodPos = basePos.relative(orientation, i);
            BlockState existing = level.getBlockState(rodPos);
            if (existing.isAir() || existing.is(dragonshoard.registry.BlockReg.PISTON_ROD.get())) {
                level.setBlock(rodPos,
                		dragonshoard.registry.BlockReg.PISTON_ROD.get().defaultBlockState()
                                .setValue(PistonRod.FACING, orientation),
                        Block.UPDATE_ALL);
            }
        }
    }

    private void removeAllPistonRods() {
        if (level == null) return;
        for (int i = 1; i <= distance; i++) {
            BlockPos rodPos = worldPosition.relative(orientation, i);
            BlockState existing = level.getBlockState(rodPos);
            if (existing.is(dragonshoard.registry.BlockReg.PISTON_ROD.get())
                    || existing.is(dragonshoard.registry.BlockReg.PISTON_EXTENSION.get())) {
                level.removeBlock(rodPos, false);
            }
        }
    }

    private void pushEntities(Level level, BlockPos pos) {
        if (distance <= 0 || !extending) {
            return;
        }

        // The original renderer tested the moving block's collision shape at
        // every position along its travel path, rather than applying a fixed
        // velocity to every entity inside one large cuboid.
        double push = (progress - lastProgress) + 0.0625D;
        if (push <= 0.0D) {
            return;
        }

        net.minecraft.world.phys.Vec3 movement = new net.minecraft.world.phys.Vec3(
                orientation.getStepX() * push,
                orientation.getStepY() * push,
                orientation.getStepZ() * push
        );

        Set<Entity> pushedEntities = new HashSet<>();
        BlockPos segmentPos = worldPosition;

        for (int i = 0; i <= distance; i++) {
            VoxelShape collisionShape = storedBlockState.getCollisionShape(
                    level,
                    segmentPos,
                    CollisionContext.empty()
            );

            for (AABB localBox : collisionShape.toAabbs()) {
                AABB worldBox = localBox.move(
                        segmentPos.getX(),
                        segmentPos.getY(),
                        segmentPos.getZ()
                );

                for (Entity entity : level.getEntities(null, worldBox)) {
                    if (pushedEntities.add(entity)) {
                        entity.move(MoverType.PISTON, movement);
                        entity.hurtMarked = true;
                    }
                }
            }

            segmentPos = segmentPos.relative(orientation.getOpposite());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("StoredBlockState", NbtUtils.writeBlockState(storedBlockState));
        tag.putInt("Orientation", orientation.get3DDataValue());
        tag.putBoolean("Extending", extending);
        tag.putBoolean("RenderHead", shouldHeadBeRendered);
        tag.putBoolean("IsBlockPiston", isBlockPiston);
        tag.putInt("Distance", distance);
        tag.putFloat("Progress", progress);
        tag.putFloat("LastProgress", lastProgress);
        tag.putBoolean("MovementFinished", movementFinished);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("StoredBlockState", CompoundTag.TAG_COMPOUND)) {
            storedBlockState = NbtUtils.readBlockState(
            	    level != null
                    ? level.holderLookup(net.minecraft.core.registries.Registries.BLOCK)
                    : net.minecraft.core.HolderLookup.Provider.create(
                        java.util.stream.Stream.empty()
                    ).lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag
            );
        } else {
            storedBlockState = Blocks.AIR.defaultBlockState();
        }

        orientation = Direction.from3DDataValue(
                tag.getInt("Orientation")
        );

        extending = tag.getBoolean("Extending");
        shouldHeadBeRendered = tag.getBoolean("RenderHead");
        isBlockPiston = tag.getBoolean("IsBlockPiston");
        distance = Math.max(0, tag.getInt("Distance"));
        progress = Math.max(0.0F, Math.min(1.0F, tag.getFloat("Progress")));
        lastProgress = Math.max(
                0.0F,
                Math.min(1.0F, tag.getFloat("LastProgress"))
        );
        movementFinished = tag.getBoolean("MovementFinished");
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
    public void onDataPacket(
            Connection connection,
            ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) {
            load(tag);
        }
    }
}

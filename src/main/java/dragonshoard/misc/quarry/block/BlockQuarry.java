
package dragonshoard.misc.quarry.block;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.api.core.BCLog;
import dragonshoard.api.properties.BuildCraftProperties;
import dragonshoard.core.block.BlockBCTile_Neptune;
import dragonshoard.core.block.IBlockWithFacing;
import dragonshoard.core.util.AdvancementUtil;
import dragonshoard.core.util.data.Box;
import dragonshoard.core.marker.VolumeCache;
import dragonshoard.core.marker.VolumeConnection;
import dragonshoard.core.marker.VolumeSubCache;
import dragonshoard.misc.quarry.tile.TileQuarry;
import dragonshoard.registry.BlockEntityReg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.common.capabilities.ForgeCapabilities;

public class BlockQuarry extends BlockBCTile_Neptune
        implements IBlockWithFacing {

    private static final ResourceLocation ADVANCEMENT =
            new ResourceLocation(
                    "dragons_hoard",
                    "shaping_the_world"
            );

    public BlockQuarry(Properties properties, String id) {
        super(properties, id);
    }

    @Override
    protected void addProperties(List<Property<?>> properties) {
        super.addProperties(properties);
        properties.addAll(BuildCraftProperties.CONNECTED_MAP.values());
    }

    private boolean isConnected(
            LevelReader level,
            BlockPos pos,
            BlockState state,
            Direction side
    ) {
        Direction direction = side;

        if (side.getAxis().isHorizontal()) {
            Direction facing = state.getValue(getFacingProperty());

            int horizontalIndex =
                    (side.get2DDataValue()
                            + 2
                            + facing.get2DDataValue()) & 3;

            direction = Direction.from2DDataValue(horizontalIndex);
        }

        BlockEntity neighbour =
                level.getBlockEntity(pos.relative(direction));

        return neighbour != null
                && neighbour.getCapability(
                        ForgeCapabilities.ITEM_HANDLER,
                        direction.getOpposite()
                ).isPresent();
    }

    private BlockState updateConnections(
            LevelReader level,
            BlockPos pos,
            BlockState state
    ) {
        for (Direction side : Direction.values()) {
            Property<Boolean> property =
                    BuildCraftProperties.CONNECTED_MAP.get(side);

            boolean connected = isConnected(
                    level,
                    pos,
                    state,
                    side
            );

            if (state.getValue(property) != connected) {
                state = state.setValue(property, connected);
            }
        }

        return state;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);

        if (state == null) {
            return null;
        }

        return updateConnections(
                context.getLevel(),
                context.getClickedPos(),
                state
        );
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighbourState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighbourPos
    ) {
        state = super.updateShape(
                state,
                direction,
                neighbourState,
                level,
                pos,
                neighbourPos
        );

        return updateConnections(level, pos, state);
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighbourPos,
            boolean isMoving
    ) {
        super.neighborChanged(
                state,
                level,
                pos,
                neighborBlock,
                neighbourPos,
                isMoving
        );

        if (!level.isClientSide) {
            BlockState updated = updateConnections(level, pos, state);

            if (updated != state) {
                level.setBlock(pos, updated, 3);
            }
        }
    }

    @Nullable
    @Override
    protected TileQuarry createTileEntity(
            BlockPos pos,
            BlockState state
    ) {
        return new TileQuarry(
                BlockEntityReg.QUARRY.get(),
                pos,
                state
        );
    }

    @Override
    public boolean canBeRotated(
            Level level,
            BlockPos pos,
            BlockState state
    ) {
        return false;
    }

    @Override
    public SoundType getSoundType(
            BlockState state,
            LevelReader level,
            BlockPos pos,
            @Nullable Entity entity
    ) {
        return SoundType.ANVIL;
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (!level.isClientSide) {
            BlockState updated = updateConnections(level, pos, state);

            if (updated != state) {
                level.setBlock(pos, updated, 3);
            }
        }

        if (!level.isClientSide
                && level.getBlockEntity(pos) instanceof TileQuarry quarry) {
            VolumeSubCache volumeCache =
                    VolumeCache.INSTANCE.getSubCache(level);

            int connectionCount = 0;
            boolean matched = false;

            BCLog.logger.info(
                    "[quarry.init] Placement detected at {}. Checking volume connections.",
                    pos
            );

            for (VolumeConnection connection : volumeCache.getConnections()) {
                connectionCount++;
                Box area = connection.getBox();

                Direction adjacentCorner = null;

                if (area.isInitialized()) {
                    for (Direction direction : Direction.values()) {
                        if (area.isCorner(pos.relative(direction))) {
                            adjacentCorner = direction;
                            break;
                        }
                    }
                }

                BCLog.logger.info(
                        "[quarry.init] Connection {}: initialized={}, min={}, max={}, quarryAdjacentToCorner={}",
                        connectionCount,
                        area.isInitialized(),
                        area.isInitialized() ? area.min() : "uninitialized",
                        area.isInitialized() ? area.max() : "uninitialized",
                        adjacentCorner
                );

                // The quarry is placed directly beside a corner of the
                // volume, not on the marker's exact block position.
                if (adjacentCorner != null) {
                    matched = true;
                    BCLog.logger.info(
                            "[quarry.init] Matched connection {} beside corner {} (direction {}). Initializing frame with min={} max={} facing={}.",
                            connectionCount,
                            pos.relative(adjacentCorner),
                            adjacentCorner,
                            area.min(),
                            area.max(),
                            state.getValue(getFacingProperty())
                    );

                    quarry.initializeFrame(
                            area.min(),
                            area.max(),
                            state.getValue(getFacingProperty())
                    );
                    break;
                }
            }

            BCLog.logger.info(
                    "[quarry.init] Checked {} volume connection(s). Match found={}.",
                    connectionCount,
                    matched
            );
        }

        if (!level.isClientSide && placer instanceof ServerPlayer player) {
            AdvancementUtil.unlockAdvancement(player, ADVANCEMENT);
        }
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (type != BlockEntityReg.QUARRY.get()) {
            return null;
        }

        return (tickLevel, pos, tickState, blockEntity) ->
                ((TileQuarry) blockEntity).tick();
    }
}


package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.wood.EnumShrubLog;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockShrubLog extends Block
        implements IWoodTyped, IStateMapperRegister, IItemModelRegister {

    public static final BooleanProperty FIREPROOF =
            BooleanProperty.create("fireproof");
    public static final BooleanProperty NORTH =
            BooleanProperty.create("north");
    public static final BooleanProperty EAST =
            BooleanProperty.create("east");
    public static final BooleanProperty SOUTH =
            BooleanProperty.create("south");
    public static final BooleanProperty WEST =
            BooleanProperty.create("west");

    private static final VoxelShape PILLAR_SHAPE =
            box(6.0D, 0.0D, 6.0D, 10.0D, 16.0D, 10.0D);

    private static final VoxelShape NORTH_SHAPE =
            box(6.0D, 0.0D, 0.0D, 10.0D, 16.0D, 6.0D);
    private static final VoxelShape EAST_SHAPE =
            box(10.0D, 0.0D, 6.0D, 16.0D, 16.0D, 10.0D);
    private static final VoxelShape SOUTH_SHAPE =
            box(6.0D, 0.0D, 10.0D, 10.0D, 16.0D, 16.0D);
    private static final VoxelShape WEST_SHAPE =
            box(0.0D, 0.0D, 6.0D, 6.0D, 16.0D, 10.0D);

    public BlockShrubLog() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(EnumShrubLog.INSTANCE.getHardness())
                .noOcclusion());

        registerDefaultState(defaultBlockState()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(FIREPROOF, false));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, FIREPROOF);
    }

    private static VoxelShape getShrubShape(BlockState state) {
        VoxelShape shape = PILLAR_SHAPE;

        if (state.getValue(NORTH)) {
            shape = Shapes.or(shape, NORTH_SHAPE);
        }
        if (state.getValue(EAST)) {
            shape = Shapes.or(shape, EAST_SHAPE);
        }
        if (state.getValue(SOUTH)) {
            shape = Shapes.or(shape, SOUTH_SHAPE);
        }
        if (state.getValue(WEST)) {
            shape = Shapes.or(shape, WEST_SHAPE);
        }

        return shape;
    }

    private BlockState getConnectedState(BlockState state, BlockGetter world,
                                         BlockPos pos) {
        return state
                .setValue(NORTH, canConnectTo(world, pos, Direction.NORTH))
                .setValue(EAST, canConnectTo(world, pos, Direction.EAST))
                .setValue(SOUTH, canConnectTo(world, pos, Direction.SOUTH))
                .setValue(WEST, canConnectTo(world, pos, Direction.WEST));
    }

    private boolean canConnectTo(BlockGetter world, BlockPos pos,
                                 Direction direction) {
        BlockState neighbor = world.getBlockState(pos.relative(direction));

        return neighbor.is(this)
                || neighbor.is(net.minecraft.tags.BlockTags.LEAVES);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world,
                               BlockPos pos, CollisionContext context) {
        return getShrubShape(getConnectedState(state, world, pos));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world,
                                        BlockPos pos, CollisionContext context) {
        return getShrubShape(getConnectedState(state, world, pos));
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState,
                                  Direction direction) {
        // The original shrub log always rendered its sides.
        return false;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter world,
                                  BlockPos pos, Direction direction) {
        if (state.getValue(FIREPROOF)) {
            return 0;
        }

        if (direction == Direction.DOWN) {
            return 20;
        } else if (direction != Direction.UP) {
            return 10;
        }

        return 5;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter world,
                               BlockPos pos, Direction direction) {
        return state.getValue(FIREPROOF) ? 0 : 5;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state
                .setValue(NORTH, state.getValue(getProperty(rotation.rotate(Direction.NORTH))))
                .setValue(EAST, state.getValue(getProperty(rotation.rotate(Direction.EAST))))
                .setValue(SOUTH, state.getValue(getProperty(rotation.rotate(Direction.SOUTH))))
                .setValue(WEST, state.getValue(getProperty(rotation.rotate(Direction.WEST))));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state
                .setValue(NORTH, state.getValue(getProperty(mirror.mirror(Direction.NORTH))))
                .setValue(EAST, state.getValue(getProperty(mirror.mirror(Direction.EAST))))
                .setValue(SOUTH, state.getValue(getProperty(mirror.mirror(Direction.SOUTH))))
                .setValue(WEST, state.getValue(getProperty(mirror.mirror(Direction.WEST))));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        RandomSource random = builder.getLevel().getRandom();

        float chance = 0.75F;
        int amount = 2;

        while (chance >= random.nextFloat()) {
            chance -= 0.25F;
            amount++;
        }

        return Collections.singletonList(new ItemStack(Items.STICK, amount));
    }


    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos,
                         BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            BlockPos min = pos.offset(-5, -5, -5);
            BlockPos max = pos.offset(5, 5, 5);

            if (serverLevel.hasChunksAt(min, max)) {
                BlockPos.betweenClosedStream(
                        pos.offset(-4, -4, -4),
                        pos.offset(4, 4, 4)
                ).forEach(leafPos -> {
                    BlockState leafState = serverLevel.getBlockState(leafPos);

                    if (leafState.getBlock() instanceof BlockAbstractLeaves
                            && leafState.hasProperty(
                                    BlockAbstractLeaves.CHECK_DECAY)) {
                        serverLevel.setBlock(
                                leafPos,
                                leafState.setValue(
                                        BlockAbstractLeaves.CHECK_DECAY, true),
                                Block.UPDATE_ALL
                        );
                    }
                });
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public WoodBlockKind getBlockKind() {
        return WoodBlockKind.LOG;
    }

    @Override
    public boolean isFireproof() {
        // Fireproof status is stored per block state.
        return false;
    }

    @Override
    public IWoodType getWoodType(int meta) {
        return EnumShrubLog.INSTANCE;
    }

    @Override
    public Collection<? extends IWoodType> getWoodTypes() {
        return Collections.singletonList(EnumShrubLog.INSTANCE);
    }

    @Override
    public void registerStateMapper() {
        // Blockstate variants are handled by the modern resource system.
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        // Item models are handled by the modern resource system.
    }
    
    private static BooleanProperty getProperty(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> throw new IllegalArgumentException(
                    "Unsupported direction: " + direction
            );
        };
    }
}

package dragonshoard.forestry.core.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.forestry.api.core.ITextureManager;
import dragonshoard.forestry.api.core.ISpriteRegister;
import net.minecraftforge.fluids.FluidUtil;

import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.core.circuits.ISocketable;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.FactoryDiagnostics;
import dragonshoard.forestry.core.utils.InventoryUtil;

public class BlockBase<P extends Enum<P> & IBlockType & StringRepresentable>
        extends BlockForestry
        implements ISpriteRegister, IStateMapperRegister, IBlockRotatable {

    public static final EnumProperty<Direction> FACING =
            EnumProperty.create("facing", Direction.class,
                    Direction.NORTH,
                    Direction.EAST,
                    Direction.SOUTH,
                    Direction.WEST,
                    Direction.DOWN,
                    Direction.UP);

    private final boolean hasTESR;
    private final boolean hasCustom;

    public final P blockType;

    public BlockBase(P blockType, BlockBehaviour.Properties properties) {
        super(properties);

        this.blockType = blockType;
        blockType.getMachineProperties().setBlock(this);

        this.hasTESR = blockType instanceof IBlockTypeTesr;
        this.hasCustom = blockType instanceof IBlockTypeCustom;

        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public BlockBase(P blockType) {
        this(blockType, BlockBehaviour.Properties.of()
                .strength(5.0F, 6.0F)
                .sound(SoundType.METAL));
    }

    private IMachineProperties<?> getDefinition() {
        return blockType.getMachineProperties();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        BlockEntity blockEntity = getDefinition().createTileEntity(pos, state);

        return blockEntity;
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {

        AABB bounds = getDefinition().getBoundingBox(level, pos, state);
        return Shapes.create(bounds);
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {

        AABB bounds = getDefinition().getBoundingBox(level, pos, state);
        return Shapes.create(bounds);
    }

    @Override
    public boolean isCollisionShapeFullBlock(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return getDefinition().isFullCube(state);
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return hasTESR || hasCustom;
    }

    @Override
    public boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return hasTESR || hasCustom;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return hasTESR ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        BlockEntity blockEntity = level.getBlockEntity(pos);

        String blockName = blockType.getSerializedName();
        boolean naturalistChest = blockName.equals("api_chest")
                || blockName.equals("arb_chest")
                || blockName.equals("lepi_chest");
        if (naturalistChest && !level.isClientSide) {
            FactoryDiagnostics.log(
                    "Naturalist chest interaction: block=" + blockName
                            + ", pos=" + pos
                            + ", blockEntity=" + (blockEntity == null
                                    ? "null"
                                    : blockEntity.getClass().getName())
                            + ", removed=" + (blockEntity != null && blockEntity.isRemoved())
            );
        }

        if (!(blockEntity instanceof TileBase tile)) {
            return InteractionResult.PASS;
        }

        boolean usable = TileUtil.isUsableByPlayer(player, tile);
        if (naturalistChest && !level.isClientSide) {
            FactoryDiagnostics.log(
                    "Naturalist chest usability: block=" + blockName
                            + ", usable=" + usable
                            + ", levelPresent=" + (tile.getLevel() != null)
                            + ", sameBlockEntity=" + (tile.getLevel() != null
                                    && tile.getLevel().getBlockEntity(pos) == tile)
                            + ", distanceSquared=" + player.distanceToSqr(
                                    pos.getX() + 0.5D,
                                    pos.getY() + 0.5D,
                                    pos.getZ() + 0.5D)
            );
        }
        if (!usable) {
            return InteractionResult.PASS;
        }

        boolean fluidHandled = !player.isShiftKeyDown()
                && FluidUtil.interactWithFluidHandler(
                        player, hand, level, pos, hit.getDirection());
        if (naturalistChest && !level.isClientSide) {
            FactoryDiagnostics.log(
                    "Naturalist chest fluid interaction: block=" + blockName
                            + ", handled=" + fluidHandled
            );
        }
        if (fluidHandled) {
            return InteractionResult.SUCCESS;
        }

        if (!level.isClientSide) {
            if (naturalistChest) {
                FactoryDiagnostics.log(
                        "Naturalist chest opening menu: block=" + blockName
                                + ", tile=" + tile.getClass().getName()
                                + ", player=" + player.getClass().getName()
                );
            }
            tile.openGui(player, player.getItemInHand(hand));
            if (naturalistChest) {
                FactoryDiagnostics.log(
                        "Naturalist chest openGui returned: block=" + blockName
                );
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void rotateAfterPlacement(
            Player player,
            Level level,
            BlockPos pos,
            Direction side) {

        BlockState state = level.getBlockState(pos);
        Direction facing = getPlacementRotation(player, level, pos, side);

        level.setBlock(pos, state.setValue(FACING, facing), 3);
    }

    protected Direction getPlacementRotation(
            Player player,
            Level level,
            BlockPos pos,
            Direction side) {

        return player.getDirection().getOpposite();
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean movedByPiston) {

        if (state.getBlock() != newState.getBlock()) {
            if (!level.isClientSide) {
                BlockEntity blockEntity = level.getBlockEntity(pos);

                if (blockEntity instanceof net.minecraft.world.Container container) {
                    net.minecraft.world.Containers.dropContents(level, pos, container);
                }

                if (blockEntity instanceof TileForestry tile) {
                    tile.onRemoval();
                }

                if (blockEntity instanceof ISocketable socketable) {
                    InventoryUtil.dropSockets(socketable, level, pos);
                }
            }

            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    public void init() {
        blockType.getMachineProperties().registerTileEntity();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        blockType.getMachineProperties().registerModel(item, manager);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerStateMapper() {
        // State mapping must be implemented through the 1.20.1 model registration
        // used by the mod's client setup. The legacy ModelLoader API no longer exists.
    }

    @Override
    public VoxelShape getOcclusionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        // A TESR machine can use a full-sized interaction/collision box while
        // still leaving visible space around its rendered model. Do not let
        // that box hide neighboring block faces when it is not a full cube.
        if (!getDefinition().isFullCube(state)) {
            return Shapes.empty();
        }

        return super.getOcclusionShape(state, level, pos);
    }

    @Override
    public boolean isOcclusionShapeFullBlock(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        return getDefinition().isFullCube(state);
    }

    @Override
    public boolean skipRendering(
            BlockState state,
            BlockState adjacentState,
            Direction direction) {
        return super.skipRendering(state, adjacentState, direction);
    }
    
    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerSprites(ITextureManager manager) {
        if (blockType.getMachineProperties() instanceof IMachinePropertiesTesr<?> properties) {
            manager.registerGuiSprite(
            		 new ResourceLocation(properties.getParticleTextureLocation()
                    )
            );
        }
    }
}
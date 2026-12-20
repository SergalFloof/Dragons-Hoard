
package dragonshoard.arboretum.apiculture.blocks;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.apiculture.tiles.TileCandle;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class BlockCandle extends BaseEntityBlock {

    public static final String colourTagName = "colour";
    public static final String litTagName = "lit";

    public static final EnumProperty<Direction> FACING =
            BlockStateProperties.FACING;

    public static final EnumProperty<State> STATE =
            EnumProperty.create("state", State.class);

    public static final Set<Item> lightingItems = new HashSet<>(Arrays.asList(
            Items.FLINT_AND_STEEL,
            Items.FLINT,
            Items.TORCH
    ));

    private static final VoxelShape FLOOR_SHAPE =
            Block.box(6.0D, 0.0D, 6.0D, 10.0D, 10.0D, 10.0D);

    private static final VoxelShape NORTH_SHAPE =
            Block.box(6.0D, 3.0D, 6.0D, 10.0D, 13.0D, 16.0D);

    private static final VoxelShape SOUTH_SHAPE =
            Block.box(6.0D, 3.0D, 0.0D, 10.0D, 13.0D, 10.0D);

    private static final VoxelShape EAST_SHAPE =
            Block.box(0.0D, 3.0D, 6.0D, 10.0D, 13.0D, 10.0D);

    private static final VoxelShape WEST_SHAPE =
            Block.box(6.0D, 3.0D, 6.0D, 16.0D, 13.0D, 10.0D);

    public enum State implements StringRepresentable {
        ON,
        OFF;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ENGLISH);
        }
    }

    public BlockCandle() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(0.0F)
                .sound(SoundType.WOOD)
                .noCollission()
                .lightLevel(state ->
                        state.getValue(STATE) == State.ON ? 14 : 0
                ));
        
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(STATE, State.OFF));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STATE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileCandle(
                BlockEntityRegistration.CANDLE.get(),
                pos,
                state
        );
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {

        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
            default -> FLOOR_SHAPE;
        };
    }

    @Override
    public BlockState getStateForPlacement(
            net.minecraft.world.item.context.BlockPlaceContext context) {

        Direction clickedFace = context.getClickedFace();

        if (clickedFace == Direction.DOWN) {
            return defaultBlockState()
                    .setValue(FACING, Direction.UP);
        }

        return defaultBlockState()
                .setValue(FACING, clickedFace);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());

        return Block.canSupportCenter(
                level,
                supportPos,
                facing
        );
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            net.minecraft.world.level.LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {

        if (!canSurvive(state, level instanceof Level l ? l : null, pos)) {
            if (level instanceof Level l && !l.isClientSide) {
                return Blocks.AIR.defaultBlockState();
            }
        }

        return super.updateShape(
                state,
                direction,
                neighborState,
                level,
                pos,
                neighborPos
        );
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        TileCandle candle = CoreBlockEntityUtil.getTile(
                level,
                pos,
                TileCandle.class
        );

        if (candle == null) {
            return InteractionResult.PASS;
        }

        ItemStack heldItem = player.getItemInHand(hand);
        boolean isLit = candle.isLit();

        boolean toggleLitState = true;
        boolean changed = false;

        if (!isLit && !heldItem.isEmpty()
                && !lightingItems.contains(heldItem.getItem())
                && !isCandle(heldItem)) {
            toggleLitState = false;
        }

        if (!heldItem.isEmpty()) {
            if (isCandle(heldItem)) {
                if (!isLit(heldItem)) {
                    candle.setColour(getColourValueFromItemStack(heldItem));
                }

                toggleLitState = true;
                changed = true;
            } else if (heldItem.getItem() instanceof DyeItem dyeItem) {
            	int dyeColour = dyeItem.getDyeColor().getFireworkColor();

                if (isLit) {
                    candle.setColour(dyeColour);
                } else {
                    candle.addColour(dyeColour);
                }

                toggleLitState = false;
                changed = true;
            }
        }

        if (!isLit && heldItem.isEmpty()) {
            toggleLitState = false;
        }

        if (toggleLitState) {
            candle.setLit(!isLit);
            changed = true;
        }

        if (changed) {
            updateCandle(level, pos, candle);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    private static boolean isCandle(ItemStack stack) {
        return stack.is(BlockRegistration.CANDLE.get().asItem());
    }

    private static void updateCandle(
            Level level,
            BlockPos pos,
            TileCandle candle) {

        BlockState state = level.getBlockState(pos);
        BlockState newState = state.setValue(
                STATE,
                candle.isLit() ? State.ON : State.OFF
        );

        if (state != newState) {
            level.setBlock(pos, newState, 3);
        }

        candle.setChanged();

        level.sendBlockUpdated(pos, state, newState, 3);
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack) {

        super.setPlacedBy(level, pos, state, placer, stack);

        TileCandle candle = CoreBlockEntityUtil.getTile(
                level,
                pos,
                TileCandle.class
        );

        if (candle != null) {
            candle.setColour(getColourValueFromItemStack(stack));
            candle.setLit(isLit(stack));

            BlockState newState = state.setValue(
                    STATE,
                    candle.isLit() ? State.ON : State.OFF
            );

            level.setBlock(pos, newState, 3);
            updateCandle(level, pos, candle);
        }
    }

    @Override
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random) {

        if (state.getValue(STATE) == State.ON) {
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + 0.7D;
            double z = pos.getZ() + 0.5D;

            level.addParticle(
                    ParticleTypes.SMOKE,
                    x,
                    y,
                    z,
                    0.0D,
                    0.0D,
                    0.0D
            );

            level.addParticle(
                    ParticleTypes.FLAME,
                    x,
                    y,
                    z,
                    0.0D,
                    0.0D,
                    0.0D
            );
        }
    }

    @Override
    public void playerWillDestroy(
            Level level,
            BlockPos pos,
            BlockState state,
            Player player) {

        if (!level.isClientSide) {
            ItemStack drop = getCandleDrop(level, pos);

            if (!drop.isEmpty()) {
                popResource(level, pos, drop);
            }
        }

        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void playerDestroy(
            Level level,
            Player player,
            BlockPos pos,
            BlockState state,
            @Nullable BlockEntity blockEntity,
            ItemStack tool) {
        // The candle drop is handled in playerWillDestroy so its block
        // entity data is still available.
    }

    private ItemStack getCandleDrop(BlockGetter level, BlockPos pos) {
        TileCandle candle = CoreBlockEntityUtil.getTile(
                level,
                pos,
                TileCandle.class
        );

        if (candle == null) {
            return new ItemStack(this);
        }

        ItemStack stack = new ItemStack(this);
        stack.getOrCreateTag().putBoolean(litTagName, candle.isLit());

        if (candle.getColour() != 0xFFFFFF) {
            stack.getOrCreateTag().putInt(
                    colourTagName,
                    candle.getColour()
            );
        }

        return stack;
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            net.minecraft.world.phys.HitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player) {

        return getCandleDrop(level, pos);
    }

    private static int getColourValueFromItemStack(ItemStack stack) {
        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains(colourTagName)) {
            return tag.getInt(colourTagName);
        }

        return 0xFFFFFF;
    }

    public static boolean isLit(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(litTagName);
    }

    public static void addItemToLightingList(Item item) {
        lightingItems.add(item);
    }

    public ItemStack getUnlitCandle(int amount) {
        return new ItemStack(this, amount);
    }

    public ItemStack getLitCandle(int amount) {
        ItemStack stack = new ItemStack(this, amount);
        stack.getOrCreateTag().putBoolean(litTagName, true);
        return stack;
    }

    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockGetter world,
            @Nullable BlockPos pos,
            int tintIndex) {

        if (world != null && pos != null) {
            TileCandle candle = CoreBlockEntityUtil.getTile(
                    world,
                    pos,
                    TileCandle.class
            );

            if (candle != null) {
                return candle.getColour();
            }
        }

        return 0xFFFFFF;
    }
}

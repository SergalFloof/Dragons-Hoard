
package dragonshoard.binnie.botany.blocks;

import com.mojang.authlib.GameProfile;

import dragonshoard.binnie.botany.Botany;
import dragonshoard.binnie.botany.api.genetics.IFlower;
import dragonshoard.binnie.botany.api.genetics.IFlowerGenome;
import dragonshoard.binnie.botany.api.genetics.IFlowerRoot;
import dragonshoard.binnie.botany.api.genetics.IFlowerType;
import dragonshoard.binnie.botany.blocks.properties.PropertyFlower;
import dragonshoard.binnie.botany.core.BotanyCore;
import dragonshoard.binnie.botany.genetics.EnumFlowerType;
import dragonshoard.binnie.botany.genetics.FlowerDefinition;
import dragonshoard.binnie.botany.modules.ModuleFlowers;
import dragonshoard.binnie.botany.network.PacketID;
import dragonshoard.binnie.botany.tile.FlowerRenderInfo;
import dragonshoard.binnie.botany.tile.TileEntityFlower;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.binnie.core.network.packet.MessageNBT;
import dragonshoard.forestry.core.blocks.IColoredBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.RandomSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class BlockFlower extends Block implements EntityBlock, IColoredBlock {

    public static final VoxelShape FLOWER_BLOCK_AABB =
            Block.box(4.8D, 0.0D, 4.8D, 11.2D, 9.6D, 11.2D);

    public static final PropertyFlower FLOWER =
            new PropertyFlower("flower", IFlowerType.class);

    public static final IntegerProperty SECTION =
            IntegerProperty.create("section", 0, EnumFlowerType.highestSection - 1);

    public static final BooleanProperty FLOWERED =
            BooleanProperty.create("flowered");

    public static final BooleanProperty SEED =
            BooleanProperty.create("seed");

    public BlockFlower() {
        super(BlockBehaviour.Properties.of()
                .noCollission()
                .instabreak()
                .sound(SoundType.GRASS)
                .randomTicks()
                .offsetType(BlockBehaviour.OffsetType.XZ));

        registerDefaultState(defaultBlockState()
                .setValue(FLOWER, FlowerDefinition.Dandelion.getSpecies().getType())
                .setValue(SECTION, 0)
                .setValue(FLOWERED, false)
                .setValue(SEED, false));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityFlower(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLOWER, FLOWERED, SECTION, SEED);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        ItemStack heldItem = player.getMainHandItem();

        if (heldItem.isEmpty()
                || heldItem.getItem() != BinnieCore.getFieldKit()
                || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (!(blockEntity instanceof TileEntityFlower flowerTile)) {
            return InteractionResult.CONSUME;
        }

        IFlower flower = flowerTile.getFlower();

        if (flower == null) {
            return InteractionResult.CONSUME;
        }

        IFlowerGenome genome = flower.getGenome();

        CompoundTag info = new CompoundTag();
        info.putString("Species", genome.getPrimary().getUID());
        info.putString("Species2", genome.getSecondary().getUID());
        info.putFloat("Age", flower.getAge() / genome.getLifespan());
        info.putShort("Colour", (short) genome.getPrimaryColor().getID());
        info.putShort("Colour2", (short) genome.getSecondaryColor().getID());
        info.putBoolean("Wilting", flower.isWilted());
        info.putBoolean("Flowered", flower.hasFlowered());

        Botany.proxy.sendToPlayer(
                new MessageNBT(PacketID.FIELDKIT.ordinal(), info),
                player
        );

        heldItem.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(hand));

        return InteractionResult.CONSUME;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof TileEntityFlower flower
                && flower.getType() != null
                && flower.getType().getSections() > 1) {
            return Shapes.block();
        }

        return FLOWER_BLOCK_AABB.move(
                state.getOffset(level, pos).x,
                state.getOffset(level, pos).y,
                state.getOffset(level, pos).z
        );
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        BlockState belowState = level.getBlockState(pos.below());

        if (blockEntity instanceof TileEntityFlower flower
                && flower.getSection() > 0) {
            return belowState.is(this);
        }

        return canPlaceBlockOn(belowState.getBlock());
    }

    protected boolean canPlaceBlockOn(Block block) {
        return block == Blocks.GRASS_BLOCK
                || block == Blocks.DIRT
                || block == Blocks.FARMLAND
                || BotanyCore.getGardening().isSoil(block);
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack) {

        super.setPlacedBy(level, pos, state, placer, stack);

        IFlowerRoot flowerRoot = BotanyCore.getFlowerRoot();
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (level.isClientSide) {
            if (blockEntity instanceof TileEntityFlower flowerTile) {
                IFlower flower = flowerRoot.getMember(stack);

                if (flower != null) {
                    flowerTile.setRender(new FlowerRenderInfo(flower, flowerTile));
                }
            }

            return;
        }

        BlockEntity below = level.getBlockEntity(pos.below());

        if (blockEntity instanceof TileEntityFlower flowerTile) {
            if (below instanceof TileEntityFlower belowFlower) {
                flowerTile.setSection(belowFlower.getSection());
            } else {
                GameProfile owner = placer instanceof Player player
                        ? player.getGameProfile()
                        : null;

                flowerTile.create(stack, owner);
            }

            updateStateFromTile(level, pos, flowerTile);
        }

        flowerRoot.tryGrowSection(level, pos);
    }

    @Override
    public String getDescriptionId() {
        return String.format("%s.block.flower", Botany.instance.getModId());
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public int colorMultiplier(
            BlockState state,
            @Nullable net.minecraft.world.level.BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex) {

        if (level != null && pos != null) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof TileEntityFlower flower) {
                if (tintIndex == 0) {
                    return flower.getStemColour();
                } else if (tintIndex == 1) {
                    return flower.getPrimaryColour();
                }

                return flower.getSecondaryColour();
            }
        }

        return 0xFFFFFF;
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block block,
            BlockPos fromPos,
            boolean moving) {

        super.neighborChanged(state, level, pos, block, fromPos, moving);

        checkAndDropBlock(level, pos);

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof TileEntityFlower flower) {
            IFlower currentFlower = flower.getFlower();

            if (flower.getSection() == 0
                    && currentFlower != null
                    && currentFlower.getAge() > 0
                    && currentFlower.getGenome().getPrimary().getType().getSections() > 1
                    && !level.getBlockState(pos.above()).is(this)) {

                level.destroyBlock(pos, true);
            }
        }
    }

    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof TileEntityFlower flower) {
            flower.randomUpdate(new Random(random.nextLong()));
            updateStateFromTile(level, pos, flower);
            checkAndDropBlock(level, pos);
            return;
        }

        level.removeBlock(pos, false);
    }

    protected void checkAndDropBlock(Level level, BlockPos pos) {
        if (!canSurvive(level.getBlockState(pos), level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder builder) {

        BlockEntity blockEntity = builder.getOptionalParameter(
                net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY
        );

        if (blockEntity instanceof TileEntityFlower flower
                && flower.getSection() == 0) {

            ItemStack flowerStack = flower.getItemStack();

            if (!flowerStack.isEmpty()) {
                return List.of(flowerStack.copy());
            }
        }

        return List.of();
    }

    private void updateStateFromTile(
            Level level,
            BlockPos pos,
            TileEntityFlower flower) {

        if (level.isClientSide || flower.getType() == null) {
            return;
        }

        BlockState state = level.getBlockState(pos);

        if (!state.is(this)) {
            return;
        }

        @SuppressWarnings("rawtypes")
        IFlowerType type = flower.getType();
        
        int section = Math.max(0, Math.min(
                flower.getRenderSection(),
                EnumFlowerType.highestSection - 1
        ));

        BlockState updatedState = state
                .setValue(FLOWER, type)
                .setValue(FLOWERED, flower.isFlowered())
                .setValue(SECTION, section)
                .setValue(SEED, flower.getAge() == 0);

        if (updatedState != state) {
            level.setBlock(pos, updatedState, Block.UPDATE_CLIENTS);
        }
    }
}

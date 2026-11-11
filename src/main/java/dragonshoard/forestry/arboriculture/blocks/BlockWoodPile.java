
package dragonshoard.forestry.arboriculture.blocks;

import com.google.common.base.Preconditions;

import java.util.Collection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.ICharcoalManager;
import dragonshoard.forestry.api.arboriculture.ICharcoalPileWall;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.registration.BlockRegistration;

public class BlockWoodPile extends Block implements IItemModelRegister {

    public static final BooleanProperty IS_ACTIVE =
            BooleanProperty.create("active");

    public static final IntegerProperty AGE =
            IntegerProperty.create("age", 0, 7);

    public static final int RANDOM_TICK = 160;

    public BlockWoodPile() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(1.5F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .lightLevel(state -> state.getValue(IS_ACTIVE) ? 10 : 0));

        registerDefaultState(defaultBlockState()
                .setValue(IS_ACTIVE, false)
                .setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(IS_ACTIVE, AGE);
    }

    @Override
    public void onPlace(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState oldState,
            boolean moving) {

        if (!oldState.is(this)) {
            if (!state.getValue(IS_ACTIVE)) {
                for (Direction direction : Direction.values()) {
                    BlockState neighborState =
                            level.getBlockState(pos.relative(direction));

                    if (neighborState.is(this)
                            && neighborState.getValue(IS_ACTIVE)) {
                        level.setBlock(
                                pos,
                                state.setValue(IS_ACTIVE, true),
                                3
                        );
                        break;
                    }
                }
            }

            level.scheduleTick(
                    pos,
                    this,
                    960 + level.random.nextInt(RANDOM_TICK)
            );
        }
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean moving) {

        if (!level.isClientSide
                && neighborBlock == Blocks.FIRE
                && !state.getValue(IS_ACTIVE)) {
            activatePile(state, level, pos, true);
        }
    }

    private void activatePile(
            BlockState state,
            Level level,
            BlockPos pos,
            boolean scheduleUpdate) {

        level.setBlock(
                pos,
                state.setValue(IS_ACTIVE, true),
                3
        );

        if (scheduleUpdate) {
            level.scheduleTick(
                    pos,
                    this,
                    (960 + level.random.nextInt(RANDOM_TICK)) / 4
            );
        }
    }

    @Override
    public void tick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        if (!state.getValue(IS_ACTIVE)) {
            return;
        }

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);

            if (!level.hasChunkAt(neighborPos)) {
                continue;
            }

            BlockState neighborState = level.getBlockState(neighborPos);
            Block neighborBlock = neighborState.getBlock();

            if (neighborBlock == this) {
                if (!neighborState.getValue(IS_ACTIVE)) {
                    activatePile(neighborState, level, neighborPos, true);
                }
            } else if (neighborState.isAir()
                    || !neighborState.isFaceSturdy(
                            level,
                            neighborPos,
                            direction.getOpposite())
                    || neighborBlock.isFlammable(
                            neighborState,
                            level,
                            neighborPos,
                            direction.getOpposite())) {

                level.setBlock(
                        pos,
                        Blocks.FIRE.defaultBlockState(),
                        3
                );
                return;
            }
        }

        if (random.nextFloat() < 0.5F) {
            int age = state.getValue(AGE);

            if (age < 7) {
                level.setBlock(
                        pos,
                        state.setValue(AGE, age + 1),
                        3
                );
            } else {
                int charcoalAmount = Math.round(
                        Config.charcoalAmountBase
                                + getCharcoalAmount(level, pos)
                );

                int ashIndex = Math.min(charcoalAmount / 16, 3);
                int ashAmount = charcoalAmount % 16;

                BlockState ashState = BlockRegistration.ASH
                        .get(ashIndex)
                        .get()
                        .defaultBlockState()
                        .setValue(BlockAsh.AMOUNT, ashAmount);

                level.setBlock(pos, ashState, 3);
               
                return;
            }
        }

        level.scheduleTick(
                pos,
                this,
                960 + level.random.nextInt(RANDOM_TICK)
        );
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return 12;
    }

    @Override
    public boolean isFlammable(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return true;
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return 25;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random) {

        if (!state.getValue(IS_ACTIVE) || !(level instanceof ClientLevel clientLevel)) {
            return;
        }

        if (random.nextDouble() < 0.1D) {
            clientLevel.playLocalSound(
                    pos,
                    SoundEvents.FIRE_AMBIENT,
                    SoundSource.BLOCKS,
                    1.0F + random.nextFloat(),
                    random.nextFloat() * 0.7F + 0.3F,
                    false
            );
        }

        double x = pos.getX() + 0.5D;
        double y = pos.getY() + random.nextFloat() * 6.0D / 16.0D;
        double z = pos.getZ() + 0.5D;
        double offset = random.nextFloat() * 0.6D - 0.3D;

        if (random.nextDouble() < 0.2D) {
            clientLevel.addParticle(
                    ParticleTypes.LARGE_SMOKE,
                    x + 0.02D,
                    y + 1.0D,
                    z + offset,
                    0.0D,
                    0.15D,
                    0.0D
            );
        } else {
            clientLevel.addParticle(
                    ParticleTypes.SMOKE,
                    x + 0.02D,
                    y + 1.0D,
                    z + offset,
                    0.0D,
                    0.15D,
                    0.0D
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }

    private float getCharcoalAmount(Level level, BlockPos pos) {
        float charcoalAmount = 0.0F;

        for (Direction direction : Direction.values()) {
            charcoalAmount += getCharcoalFaceAmount(level, pos, direction);
        }

        return Mth.clamp(
                charcoalAmount / 6.0F,
                Config.charcoalAmountBase,
                63.0F - Config.charcoalAmountBase
        );
    }

    private int getCharcoalFaceAmount(
            Level level,
            BlockPos pos,
            Direction direction) {

        ICharcoalManager charcoalManager =
                Preconditions.checkNotNull(TreeManager.charcoalManager);

        Collection<ICharcoalPileWall> walls = charcoalManager.getWalls();

        BlockPos.MutableBlockPos testPos = new BlockPos.MutableBlockPos(
                pos.getX(),
                pos.getY(),
                pos.getZ()
        );

        testPos.move(direction);

        int distance = 0;

        while (distance < Config.charcoalWallCheckRange
                && level.hasChunkAt(testPos)
                && !level.isEmptyBlock(testPos)) {

            BlockState state = level.getBlockState(testPos);

            for (ICharcoalPileWall wall : walls) {
                if (wall.matches(state)) {
                    return wall.getCharcoalAmount();
                }
            }

            testPos.move(direction);
            distance++;
        }

        return 0;
    }
}

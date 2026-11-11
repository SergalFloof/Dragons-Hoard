
package dragonshoard.forestry.farming.blocks;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraft.world.level.block.BonemealableBlock;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

public class BlockMushroom extends BushBlock implements IItemModelRegister, BonemealableBlock {

    public static final EnumProperty<MushroomType> VARIANT =
            EnumProperty.create("mushroom", MushroomType.class);

    public static final BooleanProperty MATURE =
            BooleanProperty.create("mature");

    public enum MushroomType implements StringRepresentable {
        BROWN {
            @Override
            public ItemStack getDrop() {
                return new ItemStack(Blocks.BROWN_MUSHROOM);
            }
        },
        RED {
            @Override
            public ItemStack getDrop() {
                return new ItemStack(Blocks.RED_MUSHROOM);
            }
        };

        public abstract ItemStack getDrop();

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ENGLISH);
        }
    }

    public BlockMushroom() {
        super(BlockBehaviour.Properties.of()
                .noCollission()
                .instabreak()
                .randomTicks()
                .sound(SoundType.GRASS));

        registerDefaultState(defaultBlockState()
                .setValue(VARIANT, MushroomType.BROWN)
                .setValue(MATURE, false));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VARIANT, MATURE);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {
        return List.of(state.getValue(VARIANT).getDrop());
    }

    @Override
    @SuppressWarnings("deprecation")
    public ItemStack getCloneItemStack(
            BlockGetter level,
            BlockPos pos,
            BlockState state) {
        return state.getValue(VARIANT).getDrop();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (pos.getY() < level.getMinBuildHeight()
                || pos.getY() >= level.getMaxBuildHeight()) {
            return false;
        }

        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);

        return belowState.is(Blocks.MYCELIUM)
                || belowState.is(Blocks.PODZOL)
                || (level.getMaxLocalRawBrightness(pos) < 13
                    && belowState.isFaceSturdy(level, belowPos, Direction.UP));
    }

    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        if (!random.nextBoolean()) {
            return;
        }

        if (!state.getValue(MATURE)) {
            level.setBlock(
                    pos,
                    state.setValue(MATURE, true),
                    Block.UPDATE_ALL
            );
        } else if (level.getMaxLocalRawBrightness(pos.above()) <= 7) {
            generateGiantMushroom(level, pos, state, random);
        }
    }

    public void generateGiantMushroom(
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            RandomSource random) {

        MushroomType type = state.getValue(VARIANT);

        HugeMushroomFeatureConfiguration configuration =
                new HugeMushroomFeatureConfiguration(
                        BlockStateProvider.simple(
                                type == MushroomType.BROWN
                                        ? Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState()
                                        : Blocks.RED_MUSHROOM_BLOCK.defaultBlockState()
                        ),
                        BlockStateProvider.simple(
                                Blocks.MUSHROOM_STEM.defaultBlockState()
                        ),
                        2
                );

        Feature<HugeMushroomFeatureConfiguration> feature =
                type == MushroomType.BROWN
                        ? Feature.HUGE_BROWN_MUSHROOM
                        : Feature.HUGE_RED_MUSHROOM;

        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

        boolean generated = feature.place(
                new FeaturePlaceContext<>(
                        Optional.empty(),
                        level,
                        level.getChunkSource().getGenerator(),
                        random,
                        pos,
                        configuration
                )
        );

        if (!generated) {
            level.setBlock(
                    pos,
                    state.setValue(MATURE, false),
                    Block.UPDATE_ALL
            );
        }
    }

    @Override
    public boolean isValidBonemealTarget(
            LevelReader level,
            BlockPos pos,
            BlockState state,
            boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(
            Level level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {
        return random.nextFloat() < 0.45F;
    }

    @Override
    public void performBonemeal(
            ServerLevel level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {
        generateGiantMushroom(level, pos, state, random);
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "minecraft", "brown_mushroom");
        manager.registerItemModel(item, 1, "minecraft", "red_mushroom");
    }
}

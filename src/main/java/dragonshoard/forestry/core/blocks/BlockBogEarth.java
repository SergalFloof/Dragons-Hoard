package dragonshoard.forestry.core.blocks;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerLevel;

import net.minecraftforge.common.IPlantable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.config.Constants;

/**
 * Bog earth, which becomes peat when sufficiently moistened.
 */
public class BlockBogEarth extends Block
        implements IItemModelRegister, IBlockWithMeta {

    private static final int MATURITY_DELIMITER = 3;

    public static final IntegerProperty MATURITY =
            IntegerProperty.create("maturity", 0, MATURITY_DELIMITER);

    public enum SoilType implements StringRepresentable {
        BOG_EARTH("bog_earth"),
        PEAT("peat");

        private final String name;

        SoilType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        public String getName() {
            return name;
        }

        public static SoilType fromMaturity(int maturity) {
            return maturity >= MATURITY_DELIMITER
                    ? PEAT
                    : BOG_EARTH;
        }
    }

    public BlockBogEarth() {
        super(BlockBehaviour.Properties.of()
                .strength(0.5F)
                .sound(SoundType.GRAVEL)
                .randomTicks());

        registerDefaultState(
                stateDefinition.any().setValue(MATURITY, 0)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MATURITY);
    }

    /**
     * Advances bog earth toward peat when water is nearby.
     */
    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        if (random.nextInt(13) != 0) {
            return;
        }

        int maturity = state.getValue(MATURITY);

        if (SoilType.fromMaturity(maturity) == SoilType.BOG_EARTH
                && isMoistened(level, pos)) {

            level.setBlock(
                    pos,
                    state.setValue(MATURITY, maturity + 1),
                    Constants.FLAG_BLOCK_SYNC
            );
        }
    }

    /**
     * Checks the surrounding 5x5x5 area for water.
     */
    private static boolean isMoistened(
            LevelReader level,
            BlockPos pos) {

        BlockPos min = pos.offset(-2, -2, -2);
        BlockPos max = pos.offset(2, 2, 2);

        for (BlockPos waterPos : BlockPos.betweenClosed(min, max)) {
            if (level.getFluidState(waterPos).is(FluidTags.WATER)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Mature peat drops two peat items and one dirt block.
     * Immature bog earth drops itself.
     */
    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {

        if (getTypeFromState(state) == SoilType.PEAT) {
            return List.of(
                    ModuleCore.getItems().peat.getItemStack(2),
                    new ItemStack(Items.DIRT)
            );
        }

        return List.of(new ItemStack(this));
    }

    /**
     * Bog earth does not support plants.
     */
    @Override
    public boolean canSustainPlant(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            Direction direction,
            IPlantable plantable) {
        return false;
    }

    /**
     * Bog earth and peat cannot be harvested with Silk Touch.
     */

    public static SoilType getTypeFromState(BlockState state) {
        return SoilType.fromMaturity(state.getValue(MATURITY));
    }

    /**
     * Retained for compatibility with the old metadata naming interface.
     */
    @Override
    public String getNameFromMeta(int meta) {
        return SoilType.fromMaturity(meta).getName();
    }

    /**
     * Metadata no longer exists for block states in 1.20.1.
     * The returned stack is the ordinary bog-earth block item.
     */
    @Deprecated
    public ItemStack get(SoilType soilType, int amount) {
        return new ItemStack(this, amount);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "soil/bog");
    }
}

package dragonshoard.forestry.farming.logic;

import java.util.Collection;
import java.util.List;
import java.util.Stack;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.ICrop;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.api.farming.IFarmLogic;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.api.farming.IFarmable;
import dragonshoard.forestry.api.farming.ISoil;
import dragonshoard.forestry.core.utils.Translator;

public abstract class FarmLogic implements IFarmLogic {

    private final EntitySelectorFarm entitySelectorFarm = new EntitySelectorFarm(this);

    protected final IFarmProperties properties;
    protected final boolean isManual;

    public FarmLogic(IFarmProperties properties, boolean isManual) {
        this.properties = properties;
        this.isManual = isManual;
    }

    protected Collection<IFarmable> getFarmables() {
        return properties.getFarmables();
    }

    protected Collection<ISoil> getSoils() {
        return properties.getSoils();
    }

    @Override
    public String getName() {
        String unformatted = isManual
                ? "for.farm.grammar.manual"
                : "for.farm.grammar.managed";

        return Translator.translateToLocalFormatted(
                unformatted,
                Translator.translateToLocal(getUnlocalizedName())
        );
    }

    @Override
    public FarmLogic setManual(boolean flag) {
        return this;
    }

    @Override
    public IFarmProperties getProperties() {
        return properties;
    }

    @Override
    public boolean isManual() {
        return isManual;
    }

    @Override
    public Collection<ICrop> harvest(
            Level level,
            IFarmHousing housing,
            BlockPos pos,
            FarmDirection direction,
            int extent) {

        Stack<ICrop> crops = new Stack<>();

        for (int i = 0; i < extent; i++) {
            BlockPos position = translateWithOffset(pos.above(), direction, i);
            ICrop crop = getCrop(level, position);

            if (crop != null) {
                crops.push(crop);
            }
        }

        return crops;
    }

    @Nullable
    protected ICrop getCrop(Level level, BlockPos position) {
        if (!level.hasChunkAt(position) || level.isEmptyBlock(position)) {
            return null;
        }

        var blockState = level.getBlockState(position);

        for (IFarmable farmable : getFarmables()) {
            ICrop crop = farmable.getCropAt(level, position, blockState);

            if (crop != null) {
                return crop;
            }
        }

        return null;
    }

    public abstract boolean isAcceptedWindfall(ItemStack stack);

    protected final boolean isWaterSourceBlock(Level level, BlockPos position) {
        if (!level.hasChunkAt(position)) {
            return false;
        }

        return level.getBlockState(position).is(Blocks.WATER);
    }

    protected final boolean isIceBlock(Level level, BlockPos position) {
        if (!level.hasChunkAt(position)) {
            return false;
        }

        return level.getBlockState(position).is(Blocks.ICE);
    }

    protected final BlockPos translateWithOffset(
            BlockPos pos,
            FarmDirection farmDirection,
            int step) {

        return pos.relative(farmDirection.getFacing(), step);
    }

    private static AABB getHarvestBox(
            Level level,
            IFarmHousing farmHousing,
            boolean toWorldHeight) {

        BlockPos coords = farmHousing.getCoords();
        Vec3i area = farmHousing.getArea();
        Vec3i offset = farmHousing.getOffset();

        BlockPos min = coords.offset(offset);
        BlockPos max = min.offset(area);

        int maxY = max.getY();

        if (toWorldHeight) {
            maxY = level.getMaxBuildHeight();
        }

        return new AABB(
                min.getX(),
                min.getY(),
                min.getZ(),
                max.getX(),
                maxY,
                max.getZ()
        );
    }

    protected NonNullList<ItemStack> collectEntityItems(
            Level level,
            IFarmHousing farmHousing,
            boolean toWorldHeight) {

        AABB harvestBox = getHarvestBox(level, farmHousing, toWorldHeight);

        List<ItemEntity> entityItems = level.getEntitiesOfClass(
                ItemEntity.class,
                harvestBox,
                entitySelectorFarm
        );

        NonNullList<ItemStack> stacks = NonNullList.create();

        for (ItemEntity entity : entityItems) {
            ItemStack contained = entity.getItem();

            stacks.add(contained.copy());
            entity.discard();
        }

        return stacks;
    }

    // For debugging.
    @Override
    public String toString() {
        return getName();
    }

    private static class EntitySelectorFarm implements Predicate<ItemEntity> {

        private final FarmLogic farmLogic;

        public EntitySelectorFarm(FarmLogic farmLogic) {
            this.farmLogic = farmLogic;
        }

        @Override
        public boolean test(@Nullable ItemEntity entity) {
            if (entity == null || entity.isRemoved()) {
                return false;
            }

            if (entity.getPersistentData().getBoolean("PreventRemoteMovement")) {
                return false;
            }

            ItemStack contained = entity.getItem();

            return farmLogic.isAcceptedGermling(contained)
                    || farmLogic.isAcceptedWindfall(contained);
        }
    }
}

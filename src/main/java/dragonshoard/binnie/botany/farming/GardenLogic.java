package dragonshoard.binnie.botany.farming;

import dragonshoard.binnie.botany.api.gardening.EnumAcidity;
import dragonshoard.binnie.botany.api.gardening.EnumFertiliserType;
import dragonshoard.binnie.botany.api.gardening.EnumMoisture;
import dragonshoard.binnie.botany.api.gardening.EnumSoilType;
import dragonshoard.binnie.botany.api.gardening.IBlockSoil;
import dragonshoard.binnie.botany.api.gardening.IGardeningManager;
import dragonshoard.binnie.botany.core.BotanyCore;
import dragonshoard.binnie.botany.modules.ModuleGardening;
import dragonshoard.binnie.botany.tile.TileEntityFlower;
import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.ICrop;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.api.farming.IFarmable;
import dragonshoard.forestry.core.owner.IOwnedTile;
import dragonshoard.forestry.core.utils.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class GardenLogic extends FarmLogic {

    private static final String BLOCK_STATE_TAG = "BlockStateTag";

    private final List<IFarmable> farmables;
    private final EnumMoisture moisture;

    @Nullable
    private final EnumAcidity acidity;

    private final boolean fertilised;
    private final String name;

    private NonNullList<ItemStack> produce;
    private ItemStack icon;

    public GardenLogic(
            EnumMoisture moisture,
            @Nullable EnumAcidity acidity,
            boolean isManual,
            boolean isFertilised,
            ItemStack icon,
            String name
    ) {
        setManual(isManual);

        this.moisture = moisture;
        this.acidity = acidity;
        this.fertilised = isFertilised;
        this.icon = icon.copy();
        this.name = name;

        produce = NonNullList.create();
        farmables = new ArrayList<>();
        farmables.add(new FarmableFlower());
        farmables.add(new FarmableVanillaFlower());
    }

    @Override
    public int getFertilizerConsumption() {
        return fertilised ? 8 : 2;
    }

    @Override
    public int getWaterConsumption(float hydrationModifier) {
        return (int) (moisture.ordinal() * 40 * hydrationModifier);
    }

    @Override
    public boolean isAcceptedResource(ItemStack itemStack) {
        IGardeningManager gardening = BotanyCore.getGardening();

        return gardening.isSoil(itemStack)
                || itemStack.is(Blocks.SAND.asItem())
                || itemStack.is(Blocks.DIRT.asItem())
                || gardening.isFertiliser(EnumFertiliserType.ACID, itemStack)
                || gardening.isFertiliser(EnumFertiliserType.ALKALINE, itemStack);
    }

    @Override
    public NonNullList<ItemStack> collect(Level level, IFarmHousing farmHousing) {
        NonNullList<ItemStack> products = produce;
        produce = NonNullList.create();
        return products;
    }

    @Override
    public boolean cultivate(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent
    ) {
        return maintainSoil(level, pos, direction, extent, farmHousing)
                || (!isManual() && maintainWater(level, pos, direction, extent, farmHousing))
                || maintainCrops(level, pos.above(), direction, extent, farmHousing);
    }

    private boolean isWaste(ItemStack stack) {
        return stack.is(Blocks.DIRT.asItem());
    }

    private boolean maintainSoil(
            Level level,
            BlockPos pos,
            FarmDirection direction,
            int extent,
            IFarmHousing housing
    ) {
        IGardeningManager gardening = BotanyCore.getGardening();

        for (int i = 0; i < extent; ++i) {
            BlockPos position = pos.relative(direction.getFacing(), i);
            BlockState state = level.getBlockState(position);
            Block block = state.getBlock();

            if (fertilised && block instanceof IBlockSoil soil) {
                if (soil.fertilise(level, position, EnumSoilType.FLOWERBED)) {
                    continue;
                }
            }

            if (level.getBlockState(position.above()).is(ModuleGardening.plant)) {
                level.removeBlock(position.above(), false);
            } else {
                if (acidity != null && block instanceof IBlockSoil soil) {
                    EnumAcidity pH = soil.getPH(level, position);

                    if (pH.ordinal() < acidity.ordinal()) {
                        ItemStack stack = getAvailableFertiliser(housing, EnumFertiliserType.ALKALINE);

                        if (!stack.isEmpty()
                                && soil.setPH(level, position, EnumAcidity.values()[pH.ordinal() + 1])) {
                            removeResource(housing, stack);
                            continue;
                        }
                    }

                    if (pH.ordinal() > acidity.ordinal()) {
                        ItemStack stack = getAvailableFertiliser(housing, EnumFertiliserType.ACID);

                        if (!stack.isEmpty()
                                && soil.setPH(level, position, EnumAcidity.values()[pH.ordinal() - 1])) {
                            removeResource(housing, stack);
                            continue;
                        }
                    }
                }

                if (!state.isAir() && !BlockUtil.isReplaceableBlock(state, level, position)) {
                    ItemStack blockStack = getAsItemStack(state);
                    ItemStack loam = getAvailableLoam(housing);

                    if (isWaste(blockStack) && !loam.isEmpty()) {
                        if (level instanceof ServerLevel serverLevel) {
                            produce.addAll(Block.getDrops(state, serverLevel, position, level.getBlockEntity(position)));
                        }

                        level.setBlock(position, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                        return trySetSoil(level, position, loam, housing);
                    }
                } else if (!isManual()) {
                    if (!isWaterBlock(level, position)) {
                        if (i % 2 == 0) {
                            return trySetSoil(level, position, housing);
                        }

                        FarmDirection counterClockwise = FarmDirection.EAST;

                        if (direction == FarmDirection.EAST) {
                            counterClockwise = FarmDirection.SOUTH;
                        } else if (direction == FarmDirection.SOUTH) {
                            counterClockwise = FarmDirection.EAST;
                        } else if (direction == FarmDirection.WEST) {
                            counterClockwise = FarmDirection.SOUTH;
                        }

                        BlockPos previous = position.relative(counterClockwise.getFacing());
                        ItemStack previousStack = getAsItemStack(level.getBlockState(previous));

                        if (!gardening.isSoil(previousStack)) {
                            trySetSoil(level, position, housing);
                        }
                    }
                }
            }
        }

        return false;
    }

    private boolean maintainWater(
            Level level,
            BlockPos pos,
            FarmDirection direction,
            int extent,
            IFarmHousing housing
    ) {
        for (int i = 0; i < extent; ++i) {
            BlockPos position = pos.relative(direction.getFacing(), i);
            BlockState state = level.getBlockState(position);

            if (!state.isAir() && !BlockUtil.isReplaceableBlock(state, level, position)) {
                continue;
            }

            if (isWaterBlock(level, position)) {
                continue;
            }

            boolean enclosed = !level.isEmptyBlock(position.east())
                    && !level.isEmptyBlock(position.west())
                    && !level.isEmptyBlock(position.south())
                    && !level.isEmptyBlock(position.north());

            enclosed = enclosed || moisture != EnumMoisture.DAMP;

            if (enclosed) {
                return trySetWater(level, position, housing);
            }
        }

        return false;
    }

    private ItemStack getAvailableLoam(IFarmHousing housing) {
        EnumMoisture[] moistures;

        if (moisture == EnumMoisture.DAMP) {
            moistures = new EnumMoisture[]{
                    EnumMoisture.DAMP,
                    EnumMoisture.NORMAL,
                    EnumMoisture.DRY
            };
        } else if (moisture == EnumMoisture.DRY) {
            moistures = new EnumMoisture[]{
                    EnumMoisture.DRY,
                    EnumMoisture.NORMAL,
                    EnumMoisture.DAMP
            };
        } else {
            moistures = new EnumMoisture[]{
                    EnumMoisture.DRY,
                    EnumMoisture.NORMAL,
                    EnumMoisture.DAMP
            };
        }

        EnumAcidity[] acidities = {
                EnumAcidity.NEUTRAL,
                EnumAcidity.ACID,
                EnumAcidity.ALKALINE
        };

        IGardeningManager gardening = BotanyCore.getGardening();

        for (EnumMoisture selectedMoisture : moistures) {
            for (EnumAcidity selectedAcidity : acidities) {
                for (EnumSoilType type : new EnumSoilType[]{
                        EnumSoilType.FLOWERBED,
                        EnumSoilType.LOAM,
                        EnumSoilType.SOIL
                }) {
                    BlockState soilState = gardening.getSoil(
                            type,
                            false,
                            selectedMoisture,
                            selectedAcidity
                    );

                    ItemStack resourceStack = getAsItemStack(soilState);

                    if (hasResource(housing, resourceStack)) {
                        return resourceStack;
                    }
                }
            }
        }

        ItemStack dirt = new ItemStack(Blocks.DIRT);

        return hasResource(housing, dirt) ? dirt : ItemStack.EMPTY;
    }

    private boolean trySetSoil(
            Level level,
            BlockPos position,
            IFarmHousing housing
    ) {
        return trySetSoil(level, position, getAvailableLoam(housing), housing);
    }

    private boolean trySetSoil(
            Level level,
            BlockPos position,
            ItemStack loam,
            IFarmHousing housing
    ) {
        if (loam.isEmpty() || !(loam.getItem() instanceof BlockItem blockItem)) {
            return false;
        }

        BlockState state = getBlockStateFromStack(loam, blockItem);

        if (loam.is(Blocks.DIRT.asItem())) {
            state = BotanyCore.getGardening().getSoil(
                    EnumSoilType.SOIL,
                    false,
                    EnumMoisture.NORMAL,
                    EnumAcidity.NEUTRAL
            );
        }

        if (!level.setBlock(position, state, Block.UPDATE_ALL)) {
            return false;
        }

        NonNullList<ItemStack> resources = NonNullList.create();
        resources.add(loam.copyWithCount(1));
        housing.getFarmInventory().removeResources(resources);

        return true;
    }

    private boolean trySetWater(
            Level level,
            BlockPos position,
            IFarmHousing housing
    ) {
        FluidStack water = Binnie.LIQUID.getFluidStack(
                dragonshoard.binnie.core.liquid.ManagerLiquid.WATER,
                1000
        );

        if (moisture == EnumMoisture.DAMP) {
            if (water == null || !housing.hasLiquid(water)) {
                return false;
            }

            level.setBlock(position, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
            housing.removeLiquid(water);
            return true;
        }

        if (moisture != EnumMoisture.DRY) {
            return trySetSoil(level, position, housing);
        }

        ItemStack sand = new ItemStack(Blocks.SAND);

        if (!hasResource(housing, sand)) {
            return false;
        }

        level.setBlock(position, Blocks.SAND.defaultBlockState(), Block.UPDATE_ALL);

        NonNullList<ItemStack> resources = NonNullList.create();
        resources.add(sand);
        housing.getFarmInventory().removeResources(resources);

        return true;
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon.copy();
    }

    @Override
    public boolean isAcceptedGermling(ItemStack itemStack) {
        for (IFarmable farmable : farmables) {
            if (farmable.isGermling(itemStack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Collection<ICrop> harvest(
            Level level,
            IFarmHousing farmHousing,
            BlockPos pos,
            FarmDirection direction,
            int extent
    ) {
        if (isManual()) {
            return Collections.emptyList();
        }

        List<ICrop> crops = new ArrayList<>();

        for (int i = 0; i < extent; ++i) {
            BlockPos position = pos.above().relative(direction.getFacing(), i);
            BlockState state = level.getBlockState(position);

            for (IFarmable farmable : farmables) {
                ICrop crop = farmable.getCropAt(level, position, state);

                if (crop != null) {
                    crops.add(crop);
                    break;
                }
            }
        }

        return crops;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ItemStack getIconItemStack() {
        return icon.copy();
    }

    protected boolean maintainCrops(
            Level level,
            BlockPos pos,
            FarmDirection direction,
            int extent,
            IFarmHousing housing
    ) {
        IGardeningManager gardening = BotanyCore.getGardening();

        for (int i = 0; i < extent; ++i) {
            BlockPos position = pos.relative(direction.getFacing(), i);
            BlockState state = level.getBlockState(position);

            if (state.isAir() || BlockUtil.isReplaceableBlock(state, level, position)) {
                ItemStack below = getAsItemStack(level.getBlockState(position.below()));

                if (gardening.isSoil(below)) {
                    return trySetCrop(level, position, direction, housing);
                }
            }
        }

        return false;
    }

    private boolean trySetCrop(
            Level level,
            BlockPos position,
            FarmDirection direction,
            IFarmHousing housing
    ) {
        for (IFarmable farmable : farmables) {
            if (!housing.plantGermling(farmable, level, position, direction)) {
                continue;
            }

            if (housing instanceof IOwnedTile ownedTile) {
                if (level.getBlockEntity(position) instanceof TileEntityFlower flower) {
                    flower.setOwner(ownedTile.getOwnerHandler().getOwner());
                }
            }

            return true;
        }

        return false;
    }

    public ItemStack getAvailableFertiliser(
            IFarmHousing housing,
            EnumFertiliserType type
    ) {
        for (ItemStack stack : BotanyCore.getGardening().getFertilisers(type)) {
            if (!stack.isEmpty() && hasResource(housing, stack)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    private boolean hasResource(IFarmHousing housing, ItemStack stack) {
        NonNullList<ItemStack> resources = NonNullList.create();
        resources.add(stack.copyWithCount(1));
        return housing.getFarmInventory().hasResources(resources);
    }

    private void removeResource(IFarmHousing housing, ItemStack stack) {
        NonNullList<ItemStack> resources = NonNullList.create();
        resources.add(stack.copyWithCount(1));
        housing.getFarmInventory().removeResources(resources);
    }

    private boolean isWaterBlock(Level level, BlockPos pos) {
        return level.getBlockState(pos).getFluidState().is(Fluids.WATER);
    }

    private ItemStack getAsItemStack(BlockState state) {
        ItemStack stack = new ItemStack(state.getBlock().asItem());

        if (stack.isEmpty()) {
            return stack;
        }

        CompoundTag properties = new CompoundTag();

        for (Property<?> property : state.getProperties()) {
            properties.putString(property.getName(), getPropertyValue(state, property));
        }

        if (!properties.isEmpty()) {
            stack.getOrCreateTag().put(BLOCK_STATE_TAG, properties);
        }

        return stack;
    }

    private String getPropertyValue(BlockState state, Property<?> property) {
        return getPropertyValueUnchecked(state, property);
    }

    private <T extends Comparable<T>> String getPropertyValueUnchecked(
            BlockState state,
            Property<T> property
    ) {
        return property.getName(state.getValue(property));
    }

    private BlockState getBlockStateFromStack(ItemStack stack, BlockItem blockItem) {
        BlockState state = blockItem.getBlock().defaultBlockState();

        if (!stack.hasTag()) {
            return state;
        }

        CompoundTag properties = stack.getTag().getCompound(BLOCK_STATE_TAG);

        for (Property<?> property : state.getProperties()) {
            if (properties.contains(property.getName())) {
                state = applyProperty(state, property, properties.getString(property.getName()));
            }
        }

        return state;
    }

    private <T extends Comparable<T>> BlockState applyProperty(
            BlockState state,
            Property<T> property,
            String value
    ) {
        return property.getValue(value)
                .map(parsedValue -> state.setValue(property, parsedValue))
                .orElse(state);
    }
}
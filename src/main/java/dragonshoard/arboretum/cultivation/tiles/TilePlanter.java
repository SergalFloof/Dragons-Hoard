
package dragonshoard.arboretum.cultivation.tiles;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmInventory;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.ITankManager;
import dragonshoard.arboretum.core.fluids.StandardTank;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import dragonshoard.arboretum.core.owner.OwnerHandler;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.cultivation.gui.ContainerPlanter;
import dragonshoard.arboretum.cultivation.gui.GuiPlanter;
import dragonshoard.arboretum.cultivation.inventory.InventoryPlanter;
import dragonshoard.arboretum.farming.FarmHelper;
import dragonshoard.arboretum.farming.FarmRegistry;
import dragonshoard.arboretum.farming.FarmTarget;
import dragonshoard.arboretum.farming.FarmHelper.FarmWorkStatus;
import dragonshoard.arboretum.farming.FarmHelper.Stage;
import dragonshoard.arboretum.farming.gui.IFarmLedgerDelegate;
import dragonshoard.arboretum.farming.multiblock.FarmFertilizerManager;
import dragonshoard.arboretum.farming.multiblock.FarmHydrationManager;
import dragonshoard.core.util.CorePlayerUtil;
import dragonshoard.core.util.VectUtil;

public abstract class TilePlanter extends TilePowered
implements IFarmHousing, IClimatised, ILiquidTankTile,
           IOwnedTile, IStreamableGui {

    private final Map<FarmDirection, List<FarmTarget>> targets =
            new EnumMap<>(FarmDirection.class);

    private final Table<FarmDirection, BlockPos, Integer> lastExtents =
            HashBasedTable.create();

    private final Stack<ItemStack> pendingProduce = new Stack<>();
    private final List<ICrop> pendingCrops = new LinkedList<>();

    private final String identifier;

    private final FarmHydrationManager hydrationManager;
    private final FarmFertilizerManager fertilizerManager;
    private final InventoryPlanter inventory;
    private final TankManager tankManager;
    private final StandardTank resourceTank;

    private final OwnerHandler ownerHandler = new OwnerHandler();
    private final IClimateListener listener;

    private int platformHeight;
    private Stage stage = Stage.CULTIVATE;
    private boolean isManual;

    private IFarmLogic logic;

    @Nullable
    private Vec3i offset;

    @Nullable
    private Vec3i area;

    protected TilePlanter(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            String identifier) {

        super(type, pos, state, 150, 1500);

        this.identifier = identifier;
        this.platformHeight = pos.getY() - 2;

        setManual(false);

        this.inventory = new InventoryPlanter(this);
        setInternalInventory(inventory);

        this.hydrationManager = new FarmHydrationManager(this);
        this.fertilizerManager = new FarmFertilizerManager();

        this.resourceTank = new FilteredTank(
                Constants.PROCESSOR_TANK_CAPACITY
        ).setFilters(Fluids.WATER);

        this.tankManager = new TankManager(this, resourceTank);
        this.listener = ClimateManager.climateFactory.createListener(this);

        setEnergyPerWorkCycle(10);
        setTicksPerWorkCycle(2);
    }

    public void setManual(boolean manual) {
        isManual = manual;
        logic = FarmRegistry.getInstance()
                .getProperties(identifier)
                .getLogic(manual);
    }

    @Override
    public boolean hasWork() {
        return true;
    }

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return;
        }

        hydrationManager.updateServer(currentLevel, getBlockPos());

        if (updateOnInterval(20)) {
            inventory.drainCan(tankManager);
        }
    }

    @Override
    protected boolean workCycle() {
        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return false;
        }

        if (targets.isEmpty() || updateOnInterval(10)) {
            setUpFarmlandTargets();
        }

        IErrorLogic errorLogic = getErrorLogic();

        boolean hasFertilizer = fertilizerManager.maintainFertilizer(inventory);
        if (errorLogic.setCondition(
                !hasFertilizer,
                EnumErrorCode.NO_FERTILIZER)) {
            return false;
        }

        if (!pendingProduce.isEmpty()) {
            boolean added = inventory.tryAddPendingProduce(pendingProduce);
            errorLogic.setCondition(
                    !added,
                    EnumErrorCode.NO_SPACE_INVENTORY);
            return added;
        }

        // Cull queued crops.
        if (!pendingCrops.isEmpty()) {
            ICrop first = pendingCrops.get(0);

            if (cullCrop(first)) {
                pendingCrops.remove(0);
                return true;
            }

            return false;
        }

        // Cultivation and collection.
        FarmWorkStatus farmWorkStatus = new FarmWorkStatus();

        List<FarmDirection> farmDirections =
                Arrays.asList(FarmDirection.values());

        for (int i = farmDirections.size() - 1; i > 0; i--) {
            int j = currentLevel.getRandom().nextInt(i + 1);
            Collections.swap(farmDirections, i, j);
        }

        for (FarmDirection farmSide : farmDirections) {
            IFarmLogic farmLogic = getFarmLogic(farmSide);

            // Always try to collect windfall.
            if (collectWindfall()) {
                farmWorkStatus.didWork = true;
            }

            List<FarmTarget> farmTargets = targets.get(farmSide);

            if (stage == Stage.HARVEST) {
                Collection<ICrop> harvested = FarmHelper.harvestTargets(
                        currentLevel,
                        this,
                        farmTargets,
                        farmLogic,
                        Collections.emptySet());

                farmWorkStatus.didWork = !harvested.isEmpty();

                if (!harvested.isEmpty()) {
                    pendingCrops.addAll(harvested);
                    pendingCrops.sort(
                            FarmHelper.TopDownICropComparator.INSTANCE);
                }

            } else if (stage == Stage.CULTIVATE) {
                farmWorkStatus = cultivateTargets(
                        farmWorkStatus,
                        farmTargets,
                        farmSide);
            }

            if (farmWorkStatus.didWork) {
                break;
            }
        }

        if (stage == Stage.CULTIVATE) {
            errorLogic.setCondition(
                    !farmWorkStatus.hasFarmland,
                    EnumErrorCode.NO_FARMLAND);

            errorLogic.setCondition(
                    !farmWorkStatus.hasFertilizer,
                    EnumErrorCode.NO_FERTILIZER);

            errorLogic.setCondition(
                    !farmWorkStatus.hasLiquid,
                    EnumErrorCode.NO_LIQUID_FARM);
        }

        // Alternate between cultivation and harvest.
        stage = stage.next();

        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);

        hydrationManager.writeToNBT(data);
        tankManager.writeToNBT(data);
        fertilizerManager.writeToNBT(data);
        ownerHandler.writeToNBT(data);

        data.putBoolean("isManual", isManual);
    }

    @Override
    public void load(CompoundTag data) {
        super.load(data);

        hydrationManager.readFromNBT(data);
        tankManager.readFromNBT(data);
        fertilizerManager.readFromNBT(data);
        ownerHandler.readFromNBT(data);

        setManual(data.getBoolean("isManual"));
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        super.writeGuiData(data);

        tankManager.writeData(data);
        hydrationManager.writeData(data);
        fertilizerManager.writeData(data);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readGuiData(PacketBufferForestry data) {
        super.readGuiData(data);

        tankManager.readData(data);
        hydrationManager.readData(data);
        fertilizerManager.readData(data);
    }

    private void setUpFarmlandTargets() {
        BlockPos targetStart = getBlockPos();
        BlockPos minPos = targetStart;
        BlockPos maxPos = targetStart;

        int size = 1;
        int extend = Config.planterExtend;

        if (Config.ringFarms) {
            int ringSize = Config.ringSize;

            minPos = targetStart.offset(-ringSize, 0, -ringSize);
            maxPos = targetStart.offset(ringSize, 0, ringSize);

            size = 1 + ringSize * 2;
            extend--;
        }

        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return;
        }

        FarmHelper.createTargets(
                currentLevel,
                this,
                targets,
                targetStart,
                extend,
                size,
                size,
                minPos,
                maxPos);

        FarmHelper.setExtents(currentLevel, this, targets);
    }

    private boolean cullCrop(ICrop crop) {
        final int fertilizerConsumption = Math.round(
                logic.getFertilizerConsumption()
                        * Config.fertilizerModifier
                        * 2);

        IErrorLogic errorLogic = getErrorLogic();

        // Check fertilizer.
        boolean hasFertilizer = fertilizerManager.hasFertilizer(
                inventory,
                fertilizerConsumption);

        if (errorLogic.setCondition(
                !hasFertilizer,
                EnumErrorCode.NO_FERTILIZER)) {
            return false;
        }

        // Check water.
        float hydrationModifier = hydrationManager.getHydrationModifier();
        int waterConsumption = logic.getWaterConsumption(hydrationModifier);

        FluidStack requiredLiquid =
                new FluidStack(Fluids.WATER, waterConsumption);

        boolean hasLiquid = requiredLiquid.isEmpty()
                || hasLiquid(requiredLiquid);

        if (errorLogic.setCondition(
                !hasLiquid,
                EnumErrorCode.NO_LIQUID_FARM)) {
            return false;
        }

        NonNullList<ItemStack> harvested = crop.harvest();

        if (harvested != null) {
            // Remove fertilizer and water.
            fertilizerManager.removeFertilizer(
                    inventory,
                    fertilizerConsumption);

            removeLiquid(requiredLiquid);

            inventory.stowHarvest(harvested, pendingProduce);
        }

        return true;
    }

    private boolean collectWindfall() {
        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return false;
        }

        NonNullList<ItemStack> collected = logic.collect(currentLevel, this);

        if (collected.isEmpty()) {
            return false;
        }

        for (ItemStack produce : collected) {
            inventory.addProduce(produce);
            pendingProduce.push(produce);
        }

        return true;
    }

    private FarmWorkStatus cultivateTargets(
            FarmWorkStatus farmWorkStatus,
            List<FarmTarget> farmTargets,
            FarmDirection farmSide) {

        boolean hasFarmland = false;

        for (FarmTarget target : farmTargets) {
            if (target.getExtent() > 0) {
                hasFarmland = true;
                farmWorkStatus.hasFarmland = true;
                break;
            }
        }

        if (hasFarmland) {
            float hydrationModifier = hydrationManager.getHydrationModifier();

            int fertilizerConsumption = Math.round(
                    logic.getFertilizerConsumption()
                            * Config.fertilizerModifier
                            * 2);

            int liquidConsumption =
                    logic.getWaterConsumption(hydrationModifier);

            FluidStack liquid =
                    new FluidStack(Fluids.WATER, liquidConsumption);

            Level currentLevel = getLevel();
            if (currentLevel == null) {
                return farmWorkStatus;
            }

            for (FarmTarget target : farmTargets) {
                // Check fertilizer and water.
                if (!fertilizerManager.hasFertilizer(
                        inventory,
                        fertilizerConsumption)) {

                    farmWorkStatus.hasFertilizer = false;
                    continue;
                }

                if (!liquid.isEmpty() && !hasLiquid(liquid)) {
                    farmWorkStatus.hasLiquid = false;
                    continue;
                }

                if (FarmHelper.cultivateTarget(
                        currentLevel,
                        this,
                        target,
                        logic,
                        Collections.emptySet())) {

                    // Remove fertilizer and water.
                    fertilizerManager.removeFertilizer(
                            inventory,
                            fertilizerConsumption);

                    removeLiquid(liquid);

                    farmWorkStatus.didWork = true;
                }
            }
        }

        return farmWorkStatus;
    }

    @Override
    public BlockPos getCoords() {
        return getBlockPos();
    }

    @Override
    public Vec3i getArea() {
        if (area == null) {
            int basisArea = 5;

            if (Config.ringFarms) {
                basisArea += 1 + Config.ringSize * 2;
            }

            area = new Vec3i(
                    basisArea + Config.planterExtend,
                    13,
                    basisArea + Config.planterExtend);
        }

        return area;
    }

    @Override
    public Vec3i getOffset() {
        if (offset == null) {
            Vec3i farmArea = getArea();

            offset = new Vec3i(
                    -farmArea.getX() / 2,
                    -2,
                    -farmArea.getZ() / 2);
        }

        return offset;
    }

    @Override
    public BlockPos getFarmCorner(FarmDirection direction) {
        return getBlockPos().below(2);
    }

    @Override
    public boolean doWork() {
        return false;
    }

    @Override
    public boolean hasLiquid(FluidStack liquid) {
        if (liquid == null || liquid.isEmpty()) {
            return true;
        }

        FluidStack drained = resourceTank.drain(
                liquid,
                IFluidHandler.FluidAction.SIMULATE);

        return drained != null
                && !drained.isEmpty()
                && drained.getAmount() >= liquid.getAmount()
                && drained.isFluidEqual(liquid);
    }

    @Override
    public void removeLiquid(FluidStack liquid) {
        if (liquid != null && !liquid.isEmpty()) {
            resourceTank.drain(
                    liquid.getAmount(),
                    IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Override
    public boolean plantGermling(
            IFarmable germling,
            Level level,
            BlockPos pos) {

        Player player = CorePlayerUtil.getFakePlayer(
                level,
                getOwnerHandler().getOwner());

        return player != null
                && inventory.plantGermling(germling, player, pos);
    }

    @Override
    public boolean plantGermling(
            IFarmable farmable,
            Level level,
            BlockPos pos,
            FarmDirection direction) {

        Player player = CorePlayerUtil.getFakePlayer(
                level,
                getOwnerHandler().getOwner());

        return player != null
                && inventory.plantGermling(
                        farmable,
                        player,
                        pos,
                        direction);
    }

    public IOwnerHandler getOwnerHandler() {
        return ownerHandler;
    }

    @Override
    public boolean isValidPlatform(Level level, BlockPos pos) {
        return pos.getY() == platformHeight;
    }

    @Override
    public boolean isSquare() {
        return true;
    }

    @Override
    public boolean canPlantSoil(boolean manual) {
        return !isManual;
    }

    @Override
    public IFarmInventory getFarmInventory() {
        return inventory;
    }

    @Override
    public void setFarmLogic(FarmDirection direction, IFarmLogic logic) {
    }

    @Override
    public void resetFarmLogic(FarmDirection direction) {
    }

    @Override
    public IFarmLogic getFarmLogic(FarmDirection direction) {
        return getFarmLogic();
    }

    public IFarmLogic getFarmLogic() {
        return logic;
    }

    @Override
    public int getStoredFertilizerScaled(int scale) {
        return fertilizerManager.getStoredFertilizerScaled(
                inventory,
                scale);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        targets.clear();
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag data = super.getUpdateTag();

        hydrationManager.writeToNBT(data);
        tankManager.writeToNBT(data);
        fertilizerManager.writeToNBT(data);

        return data;
    }

    protected final BlockPos translateWithOffset(
            BlockPos pos,
            FarmDirection farmDirection,
            int step) {

        return VectUtil.scale(
                farmDirection.getFacing().getNormal(),
                step).offset(pos);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        return new GuiPlanter(data, this, player.getInventory());
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerPlanter(data, player, this);
    }

    public IFarmLedgerDelegate getFarmLedgerDelegate() {
        return hydrationManager;
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.getFromValue(getExactTemperature());
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(getExactHumidity());
    }

    @Override
    public float getExactTemperature() {
        return listener.getExactTemperature();
    }

    @Override
    public float getExactHumidity() {
        return listener.getExactHumidity();
    }

    @Override
    public ITankManager getTankManager() {
        return tankManager;
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable net.minecraft.core.Direction direction) {

        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return LazyOptional.<IFluidHandler>of(() -> tankManager).cast();
        }

        return super.getCapability(capability, direction);
    }

    protected NonNullList<ItemStack> createList(ItemStack... stacks) {
        NonNullList<ItemStack> list = NonNullList.create();
        Collections.addAll(list, stacks);
        return list;
    }

    public abstract NonNullList<ItemStack> createGermlingStacks();

    public abstract NonNullList<ItemStack> createResourceStacks();

    public abstract NonNullList<ItemStack> createProductionStacks();

    @Override
    public void addPendingProduce(ItemStack stack) {
        pendingProduce.push(stack);
    }

    @Override
    public int getExtents(FarmDirection direction, BlockPos pos) {
        if (!lastExtents.contains(direction, pos)) {
            lastExtents.put(direction, pos, 0);
            return 0;
        }

        return lastExtents.get(direction, pos);
    }

    @Override
    public void setExtents(
            FarmDirection direction,
            BlockPos pos,
            int extend) {

        lastExtents.put(direction, pos, extend);
    }

    @Override
    public void cleanExtents(FarmDirection direction) {
        lastExtents.row(direction).clear();
    }
}

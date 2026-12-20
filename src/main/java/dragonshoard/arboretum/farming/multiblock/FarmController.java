
package dragonshoard.arboretum.farming.multiblock;

import com.google.common.base.MoreObjects;
import com.google.common.base.Preconditions;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.CircuitSocketType;
import dragonshoard.arboretum.api.circuits.ICircuitBoard;
import dragonshoard.arboretum.api.circuits.ICircuitSocketType;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmInventory;
import dragonshoard.arboretum.api.farming.IFarmListener;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.multiblock.IFarmComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.StandardTank;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.inventory.FakeInventoryAdapter;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.inventory.InventoryAdapter;
import dragonshoard.arboretum.core.multiblock.IMultiblockControllerInternal;
import dragonshoard.arboretum.core.multiblock.MultiblockValidationException;
import dragonshoard.arboretum.core.multiblock.RectangularMultiblockControllerBase;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.utils.PlayerUtil;
import dragonshoard.arboretum.farming.FarmHelper;
import dragonshoard.arboretum.farming.FarmRegistry;
import dragonshoard.arboretum.farming.FarmTarget;
import dragonshoard.arboretum.farming.FarmHelper.FarmWorkStatus;
import dragonshoard.arboretum.farming.FarmHelper.Stage;
import dragonshoard.arboretum.farming.gui.IFarmLedgerDelegate;
import dragonshoard.arboretum.farming.logic.ForestryFarmIdentifier;
import dragonshoard.arboretum.farming.tiles.TileFarmGearbox;
import dragonshoard.arboretum.farming.tiles.TileFarmPlain;
import dragonshoard.core.util.CorePlayerUtil;
import dragonshoard.core.util.Translator;

public class FarmController extends RectangularMultiblockControllerBase
        implements IFarmControllerInternal, ILiquidTankTile {

    private final Map<FarmDirection, List<FarmTarget>> targets =
            new EnumMap<>(FarmDirection.class);

    private final Table<FarmDirection, BlockPos, Integer> lastExtents =
            HashBasedTable.create();

    private int allowedExtent = 0;

    @Nullable
    private IFarmLogic harvestProvider;

    private final List<ICrop> pendingCrops = new LinkedList<>();
    private final Stack<ItemStack> pendingProduce = new Stack<>();

    private Stage stage = Stage.CULTIVATE;

    private final Map<IFarmComponent.Active, Integer> farmActiveComponents =
            new HashMap<>();

    private final Set<IFarmListener> farmListeners = new HashSet<>();

    private final Map<FarmDirection, IFarmLogic> farmLogics =
            new EnumMap<>(FarmDirection.class);

    private final InventoryAdapter sockets;
    private final InventoryFarm inventory;
    private final TankManager tankManager;
    private final StandardTank resourceTank;
    private final FarmHydrationManager hydrationManager;
    private final FarmFertilizerManager fertilizerManager;

    private int noPowerTime = 0;
    private int farmWorkTicks = 0;

    @Nullable
    private Vec3i offset;

    @Nullable
    private Vec3i area;

    public FarmController(Level world) {
        super(world, FarmMultiblockSizeLimits.instance);

        this.resourceTank = new FilteredTank(Constants.PROCESSOR_TANK_CAPACITY)
                .setFilters(Fluids.WATER);

        this.tankManager = new TankManager(this, resourceTank);
        this.inventory = new InventoryFarm(this);
        this.sockets = new InventoryAdapter(1, "sockets");
        this.hydrationManager = new FarmHydrationManager(this);
        this.fertilizerManager = new FarmFertilizerManager();

        refreshFarmLogics();
    }

    @Override
    public IFarmLedgerDelegate getFarmLedgerDelegate() {
        return hydrationManager;
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return isAssembled() ? inventory : FakeInventoryAdapter.instance();
    }

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    @Override
    public void onTankContentsChanged() {
        // Farm controller data is serialized by each multiblock part's
        // multiblock logic, so dirty every connected part after tank changes.
        for (IMultiblockComponent part : connectedParts) {
            if (part instanceof net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
                blockEntity.setChanged();
            }
        }
    }

    @Override
    public void onAttachedPartWithMultiblockData(
            IMultiblockComponent part,
            CompoundTag data) {
        readFromNBT(data);
    }

    @Override
    protected void onBlockAdded(IMultiblockComponent newPart) {
        if (newPart instanceof IFarmComponent.Listener listenerPart) {
            farmListeners.add(listenerPart.getFarmListener());
        }

        if (newPart instanceof IFarmComponent.Active activePart) {
            farmActiveComponents.put(activePart, world.random.nextInt(256));
        }
    }

    @Override
    protected void onBlockRemoved(IMultiblockComponent oldPart) {
        if (oldPart instanceof IFarmComponent.Listener listenerPart) {
            farmListeners.remove(listenerPart.getFarmListener());
        }

        if (oldPart instanceof IFarmComponent.Active activePart) {
            farmActiveComponents.remove(activePart);
        }
    }

    @Override
    protected void isMachineWhole() throws MultiblockValidationException {
        super.isMachineWhole();

        boolean hasGearbox = false;

        for (IMultiblockComponent part : connectedParts) {
            if (part instanceof TileFarmGearbox) {
                hasGearbox = true;
                break;
            }
        }

        if (!hasGearbox) {
            throw new MultiblockValidationException(
                    Translator.translateToLocal(
                            "for.multiblock.farm.error.needGearbox"
                    )
            );
        }
    }

    @Override
    protected void onMachineDisassembled() {
        super.onMachineDisassembled();
        targets.clear();
    }

    @Override
    public void isGoodForExteriorLevel(
            IMultiblockComponent part,
            int level) throws MultiblockValidationException {

        if (level == 2 && !(part instanceof TileFarmPlain)) {
            throw new MultiblockValidationException(
                    Translator.translateToLocal(
                            "for.multiblock.farm.error.needPlainBand"
                    )
            );
        }
    }

    @Override
    public void isGoodForInterior(
            IMultiblockComponent part) throws MultiblockValidationException {

        if (!(part instanceof TileFarmPlain)) {
            throw new MultiblockValidationException(
                    Translator.translateToLocal(
                            "for.multiblock.farm.error.needPlainInterior"
                    )
            );
        }
    }

    @Override
    public void onAssimilate(IMultiblockControllerInternal assimilated) {
    }

    @Override
    public void onAssimilated(IMultiblockControllerInternal assimilator) {
    }

    @Override
    protected boolean updateServer(int tickCount) {
        hydrationManager.updateServer(world, getTopCenterCoord());

        if (updateOnInterval(20)) {
            inventory.drainCan(tankManager);
        }

        boolean hasPower = false;

        for (Map.Entry<IFarmComponent.Active, Integer> entry
                : farmActiveComponents.entrySet()) {

            IFarmComponent.Active farmComponent = entry.getKey();

            if (farmComponent instanceof TileFarmGearbox gearbox) {
                hasPower |= gearbox.getEnergyManager().getEnergyStored() > 0;
            }

            int tickOffset = entry.getValue();
            farmComponent.updateServer(tickCount + tickOffset);
        }

        if (hasPower) {
            noPowerTime = 0;
            getErrorLogic().setCondition(false, EnumErrorCode.NO_POWER);
        } else {
            if (noPowerTime <= 4) {
                noPowerTime++;
            } else {
                getErrorLogic().setCondition(true, EnumErrorCode.NO_POWER);
            }
        }

        // TODO: Be smarter about deciding when the farm needs to save.
        return true;
    }

    @Override
    protected void updateClient(int tickCount) {
        for (Map.Entry<IFarmComponent.Active, Integer> entry
                : farmActiveComponents.entrySet()) {

            IFarmComponent.Active farmComponent = entry.getKey();
            int tickOffset = entry.getValue();

            farmComponent.updateClient(tickCount + tickOffset);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag data) {
        data = super.writeToNBT(data);

        data.put("Sockets", sockets.writeToNBT(new CompoundTag()));
        hydrationManager.writeToNBT(data);
        tankManager.writeToNBT(data);
        fertilizerManager.writeToNBT(data);
        inventory.writeToNBT(data);

        return data;
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        super.readFromNBT(data);

        sockets.readFromNBT(data.getCompound("Sockets"));
        hydrationManager.readFromNBT(data);
        tankManager.readFromNBT(data);
        fertilizerManager.readFromNBT(data);
        inventory.readFromNBT(data);

        refreshFarmLogics();
    }

    @Override
    public void formatDescriptionPacket(CompoundTag data) {
        data.put("Sockets", sockets.writeToNBT(new CompoundTag()));
        hydrationManager.writeToNBT(data);
        tankManager.writeToNBT(data);
        fertilizerManager.writeToNBT(data);
    }

    @Override
    public void decodeDescriptionPacket(CompoundTag data) {
        sockets.readFromNBT(data.getCompound("Sockets"));
        hydrationManager.readFromNBT(data);
        tankManager.readFromNBT(data);
        fertilizerManager.readFromNBT(data);

        refreshFarmLogics();
    }

    @Override
    public BlockPos getCoordinates() {
        return getReferenceCoord();
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        tankManager.writeData(data);
        hydrationManager.writeData(data);
        fertilizerManager.writeData(data);
        sockets.writeData(data);
    }

    @Override
    public void readGuiData(PacketBufferForestry data) throws IOException {
        tankManager.readData(data);
        hydrationManager.readData(data);
        fertilizerManager.readData(data);
        sockets.readData(data);

        refreshFarmLogics();
    }

    private void refreshFarmLogics() {
        for (FarmDirection direction : FarmDirection.values()) {
            resetFarmLogic(direction);
        }

        ItemStack chip = sockets.getStackInSlot(0);

        if (!chip.isEmpty()) {
            ICircuitBoard chipset =
                    ChipsetManager.circuitRegistry.getCircuitBoard(chip);

            if (chipset != null) {
                chipset.onLoad(this);
            }
        }
    }

    @Override
    public EnumTemperature getTemperature() {
        BlockPos coords = getReferenceCoord();

        if (coords == null) {
            return EnumTemperature.NONE;
        }

        return EnumTemperature.getFromBiome(world.getBiome(coords).value(), coords);
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(getExactHumidity());
    }

    @Override
    public float getExactTemperature() {
        BlockPos coords = getReferenceCoord();

        return coords == null
                ? 0.0F
                : world.getBiome(coords).value().getBaseTemperature();
    }

    @Override
    public float getExactHumidity() {
        BlockPos coords = getReferenceCoord();

        return coords == null
                ? 0.0F
                : world.getBiome(coords).value()
                        .getModifiedClimateSettings().downfall();
    }

    @Override
    public BlockPos getCoords() {
        return getCenterCoord();
    }

    @Override
    public Vec3i getOffset() {
        if (offset == null) {
            Vec3i farmArea = getArea();
            offset = new Vec3i(
                    -farmArea.getX() / 2,
                    -2,
                    -farmArea.getZ() / 2
            );
        }

        return offset;
    }

    @Override
    public Vec3i getArea() {
        if (area == null) {
            area = new Vec3i(
                    7 + allowedExtent * 2,
                    13,
                    7 + allowedExtent * 2
            );
        }

        return area;
    }

    @Override
    public BlockPos getFarmCorner(FarmDirection direction) {
        List<FarmTarget> targetList = targets.get(direction);

        if (targetList == null || targetList.isEmpty()) {
            return getCoords();
        }

        FarmTarget target = targetList.get(0);
        return target.getStart().relative(direction.getFacing().getOpposite());
    }

    @Override
    public String getUnlocalizedType() {
        return "for.multiblock.farm.type";
    }

    @Override
    public boolean doWork() {
        farmWorkTicks++;

        if (targets.isEmpty() || farmWorkTicks % 20 == 0) {
            setUpFarmlandTargets();
        }

        IErrorLogic errorLogic = getErrorLogic();

        if (!pendingProduce.isEmpty()) {
            boolean added = inventory.tryAddPendingProduce(pendingProduce);
            errorLogic.setCondition(!added, EnumErrorCode.NO_SPACE_INVENTORY);
            return added;
        }

        boolean hasFertilizer = fertilizerManager.maintainFertilizer(inventory);

        if (errorLogic.setCondition(!hasFertilizer, EnumErrorCode.NO_FERTILIZER)) {
            return false;
        }

        // Cull queued crops.
        if (!pendingCrops.isEmpty() && harvestProvider != null) {
            ICrop first = pendingCrops.get(0);

            if (cullCrop(first, harvestProvider)) {
                pendingCrops.remove(0);
                return true;
            }

            return false;
        }

        FarmWorkStatus farmWorkStatus = new FarmWorkStatus();

        List<FarmDirection> farmDirections =
                Arrays.asList(FarmDirection.values());

        shuffleFarmDirections(farmDirections);

        for (FarmDirection farmSide : farmDirections) {
            IFarmLogic logic = getFarmLogic(farmSide);
            List<FarmTarget> farmTargets = targets.get(farmSide);

            if (farmTargets == null) {
                continue;
            }

            if (stage == Stage.CULTIVATE) {
                for (FarmTarget target : farmTargets) {
                    if (target.getExtent() > 0) {
                        farmWorkStatus.hasFarmland = true;
                        break;
                    }
                }
            }

            if (FarmHelper.isCycleCanceledByListeners(
                    logic,
                    farmSide,
                    farmListeners)) {
                continue;
            }

            // Always try to collect windfall.
            if (collectWindfall(logic)) {
                farmWorkStatus.didWork = true;
            }

            if (stage == Stage.HARVEST) {
                Collection<ICrop> harvested = FarmHelper.harvestTargets(
                        world,
                        this,
                        farmTargets,
                        logic,
                        farmListeners
                );

                farmWorkStatus.didWork = !harvested.isEmpty();

                if (!harvested.isEmpty()) {
                    pendingCrops.addAll(harvested);
                    pendingCrops.sort(FarmHelper.TopDownICropComparator.INSTANCE);
                    harvestProvider = logic;
                }
            } else if (stage == Stage.CULTIVATE) {
                farmWorkStatus = cultivateTargets(
                        farmWorkStatus,
                        farmTargets,
                        logic,
                        farmSide
                );
            }

            if (farmWorkStatus.didWork) {
                break;
            }
        }

        if (stage == Stage.CULTIVATE) {
            errorLogic.setCondition(
                    !farmWorkStatus.hasFarmland,
                    EnumErrorCode.NO_FARMLAND
            );

            errorLogic.setCondition(
                    !farmWorkStatus.hasFertilizer,
                    EnumErrorCode.NO_FERTILIZER
            );

            errorLogic.setCondition(
                    !farmWorkStatus.hasLiquid,
                    EnumErrorCode.NO_LIQUID_FARM
            );
        }

        // Alternate between cultivation and harvest.
        stage = stage.next();

        return farmWorkStatus.didWork;
    }

    private void shuffleFarmDirections(List<FarmDirection> directions) {
        for (int i = directions.size() - 1; i > 0; i--) {
            int j = world.random.nextInt(i + 1);
            Collections.swap(directions, i, j);
        }
    }

    private void setUpFarmlandTargets() {
        BlockPos targetStart = getCoords();

        BlockPos max = getMaximumCoord();
        BlockPos min = getMinimumCoord();

        int sizeNorthSouth = Math.abs(max.getZ() - min.getZ()) + 1;
        int sizeEastWest = Math.abs(max.getX() - min.getX()) + 1;

        allowedExtent =
                Math.max(sizeNorthSouth, sizeEastWest) * Config.farmSize + 1;

        FarmHelper.createTargets(
                world,
                this,
                targets,
                targetStart,
                allowedExtent,
                sizeNorthSouth,
                sizeEastWest,
                min,
                max
        );

        FarmHelper.setExtents(world, this, targets);
    }

    private FarmWorkStatus cultivateTargets(
            FarmWorkStatus farmWorkStatus,
            List<FarmTarget> farmTargets,
            IFarmLogic logic,
            FarmDirection farmSide) {

        if (farmWorkStatus.hasFarmland) {
            final float hydrationModifier =
                    hydrationManager.getHydrationModifier();

            final int fertilizerConsumption = Math.round(
                    logic.getFertilizerConsumption() * Config.fertilizerModifier
            );

            final int liquidConsumption =
                    logic.getWaterConsumption(hydrationModifier);

            final FluidStack liquid =
                    new FluidStack(Fluids.WATER, liquidConsumption);

            for (FarmTarget target : farmTargets) {
                if (!fertilizerManager.hasFertilizer(
                        inventory,
                        fertilizerConsumption)) {
                    farmWorkStatus.hasFertilizer = false;
                    continue;
                }

                if (liquid.getAmount() > 0 && !hasLiquid(liquid)) {
                    farmWorkStatus.hasLiquid = false;
                    continue;
                }

                if (FarmHelper.cultivateTarget(
                        world,
                        this,
                        target,
                        logic,
                        farmListeners)) {

                    fertilizerManager.removeFertilizer(
                            inventory,
                            fertilizerConsumption
                    );

                    removeLiquid(liquid);
                    farmWorkStatus.didWork = true;
                }
            }
        }

        return farmWorkStatus;
    }

    private boolean collectWindfall(IFarmLogic logic) {
        NonNullList<ItemStack> collected = logic.collect(world, this);

        if (collected.isEmpty()) {
            return false;
        }

        for (IFarmListener listener : farmListeners) {
            listener.hasCollected(collected, logic);
        }

        for (ItemStack produce : collected) {
            inventory.addProduce(produce);
            pendingProduce.push(produce);
        }

        return true;
    }

    private boolean cullCrop(ICrop crop, IFarmLogic provider) {
        for (IFarmListener listener : farmListeners) {
            if (listener.beforeCropHarvest(crop)) {
                return true;
            }
        }

        final int fertilizerConsumption = Math.round(
                provider.getFertilizerConsumption() * Config.fertilizerModifier
        );

        IErrorLogic errorLogic = getErrorLogic();

        boolean hasFertilizer = fertilizerManager.hasFertilizer(
                inventory,
                fertilizerConsumption
        );

        if (errorLogic.setCondition(
                !hasFertilizer,
                EnumErrorCode.NO_FERTILIZER)) {
            return false;
        }

        float hydrationModifier = hydrationManager.getHydrationModifier();
        int waterConsumption = provider.getWaterConsumption(hydrationModifier);

        FluidStack requiredLiquid =
                new FluidStack(Fluids.WATER, waterConsumption);

        boolean hasLiquid =
                requiredLiquid.isEmpty() || hasLiquid(requiredLiquid);

        if (errorLogic.setCondition(
                !hasLiquid,
                EnumErrorCode.NO_LIQUID_FARM)) {
            return false;
        }

        NonNullList<ItemStack> harvested = crop.harvest();

        if (harvested != null) {
            fertilizerManager.removeFertilizer(
                    inventory,
                    fertilizerConsumption
            );

            removeLiquid(requiredLiquid);

            for (IFarmListener listener : farmListeners) {
                listener.afterCropHarvest(harvested, crop);
            }

            inventory.stowHarvest(harvested, pendingProduce);
        }

        return true;
    }

    @Override
    public int getStoredFertilizerScaled(int scale) {
        return fertilizerManager.getStoredFertilizerScaled(inventory, scale);
    }

    @Override
    public boolean hasLiquid(FluidStack liquid) {
        if (liquid == null || liquid.isEmpty()) {
            return true;
        }

        FluidStack drained = resourceTank.drain(
                liquid,
                IFluidHandler.FluidAction.SIMULATE
        );

        return drained != null
                && drained.getAmount() >= liquid.getAmount()
                && drained.isFluidEqual(liquid);
    }

    @Override
    public void removeLiquid(FluidStack liquid) {
        if (liquid != null && !liquid.isEmpty()) {
            resourceTank.drain(
                    liquid,
                    IFluidHandler.FluidAction.EXECUTE
            );
        }
    }

    @Override
    public boolean plantGermling(
            IFarmable germling,
            Level level,
            BlockPos pos) {

        Player player = CorePlayerUtil.getFakePlayer(
                level,
                getOwnerHandler().getOwner()
        );

        return player != null
                && inventory.plantGermling(germling, player, pos);
    }

    @Override
    public IFarmInventory getFarmInventory() {
        return inventory;
    }

    @Override
    public void setFarmLogic(FarmDirection direction, IFarmLogic logic) {
        Preconditions.checkNotNull(direction);
        Preconditions.checkNotNull(logic, "logic must not be null");

        farmLogics.put(direction, logic);
        cleanExtents(direction);
    }

    @Override
    public void resetFarmLogic(FarmDirection direction) {
        setFarmLogic(
                direction,
                FarmRegistry.getInstance()
                        .getProperties(ForestryFarmIdentifier.ARBOREAL)
                        .getLogic(false)
        );
    }

    @Override
    public IFarmLogic getFarmLogic(FarmDirection direction) {
        return farmLogics.get(direction);
    }

    @Override
    public int getSocketCount() {
        return sockets.getContainerSize();
    }

    @Override
    public ItemStack getSocket(int slot) {
        return sockets.getItem(slot);
    }

    @Override
    public void setSocket(int slot, ItemStack stack) {
        if (ChipsetManager.circuitRegistry.isChipset(stack) || stack.isEmpty()) {
            ItemStack oldStack = sockets.getItem(slot);

            // Dispose of old chipsets correctly.
            if (!oldStack.isEmpty()
                    && ChipsetManager.circuitRegistry.isChipset(oldStack)) {

                ICircuitBoard oldChipset =
                        ChipsetManager.circuitRegistry.getCircuitBoard(oldStack);

                if (oldChipset != null) {
                    oldChipset.onRemoval(this);
                }
            }

            sockets.setItem(slot, stack);
            refreshFarmLogics();

            if (!stack.isEmpty()) {
                ICircuitBoard chipset =
                        ChipsetManager.circuitRegistry.getCircuitBoard(stack);

                if (chipset != null) {
                    chipset.onInsertion(this);
                }
            }
        }
    }

    @Override
    public ICircuitSocketType getSocketType() {
        return CircuitSocketType.FARM;
    }

    @Override
    public boolean canPlantSoil(boolean manual) {
        return true;
    }

    @Override
    public boolean isValidPlatform(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        return FarmHelper.bricks.contains(blockState.getBlock());
    }

    @Override
    public boolean isSquare() {
        return Config.squareFarms;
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

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("stage", stage)
                .add("logic", farmLogics.toString())
                .toString();
    }
}

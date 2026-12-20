
package dragonshoard.arboretum.factory.tiles;

import javax.annotation.Nullable;
import java.util.EnumMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.StandardTank;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.fluids.FluidHelper.FillStatus;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.render.TankRenderInfo;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.factory.gui.ContainerBottler;
import dragonshoard.arboretum.factory.gui.GuiBottler;
import dragonshoard.arboretum.factory.inventory.InventoryBottler;
import dragonshoard.arboretum.factory.recipes.BottlerRecipe;
import dragonshoard.core.inventory.watchers.ISlotPickupWatcher;
import dragonshoard.core.util.CoreFluidUtil;

public class TileBottler extends TilePowered
        implements ILiquidTankTile, ISlotPickupWatcher {

    private static final int TICKS_PER_RECIPE_TIME = 5;
    private static final int ENERGY_PER_RECIPE_TIME = 1000;

    private final StandardTank resourceTank;
    private final TankManager tankManager;
    private final LazyOptional<IFluidHandler> fluidHandler;

    private final EnumMap<Direction, Boolean> canDump =
            new EnumMap<>(Direction.class);

    private boolean dumpingFluid;

    @Nullable
    private BottlerRecipe currentRecipe;

    @OnlyIn(Dist.CLIENT)
    public boolean isFillRecipe;

    public TileBottler(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, 1100, 4000);

        setInternalInventory(new InventoryBottler(this));

        resourceTank = new StandardTank(Constants.PROCESSOR_TANK_CAPACITY);
        tankManager = new TankManager(this, resourceTank);
        fluidHandler = LazyOptional.of(() -> tankManager);
    }

    // Saving and loading

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tankManager.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        tankManager.readFromNBT(tag);

        checkEmptyRecipe();
        checkFillRecipe();
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);
        tankManager.writeData(data);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        super.readData(data);
        tankManager.readData(data);
    }

    // Updating

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (updateOnInterval(20)) {
            transferInputToProcessing(
                    InventoryBottler.SLOT_INPUT_FULL_CONTAINER,
                    InventoryBottler.SLOT_EMPTYING_PROCESSING
            );

            transferInputToProcessing(
                    InventoryBottler.SLOT_INPUT_EMPTY_CONTAINER,
                    InventoryBottler.SLOT_FILLING_PROCESSING
            );
        }

        if (canDump()) {
            if (dumpingFluid || updateOnInterval(20)) {
                dumpingFluid = dumpFluid();
            }
        }
    }

    private void transferInputToProcessing(
            int inputSlot,
            int processingSlot
    ) {
        ItemStack input = getItem(inputSlot);

        if (input.isEmpty()) {
            return;
        }

        ItemStack processing = getItem(processingSlot);

        if (processing.isEmpty()) {
            int amount = Math.min(
                    input.getCount(),
                    Math.min(input.getMaxStackSize(), getMaxStackSize())
            );

            ItemStack transferred = input.copy();
            transferred.setCount(amount);

            input.shrink(amount);

            setItem(processingSlot, transferred);
            setItem(inputSlot, input.isEmpty() ? ItemStack.EMPTY : input);

            return;
        }

        if (!ItemStack.isSameItemSameTags(input, processing)) {
            return;
        }

        int availableSpace = Math.min(
                processing.getMaxStackSize(),
                getMaxStackSize()
        ) - processing.getCount();

        if (availableSpace <= 0) {
            return;
        }

        int amount = Math.min(input.getCount(), availableSpace);

        processing.grow(amount);
        input.shrink(amount);

        setItem(processingSlot, processing);
        setItem(inputSlot, input.isEmpty() ? ItemStack.EMPTY : input);
    }

    private boolean canDump() {
        FluidStack fluid = tankManager.getFluidInTank(0);

        if (!fluid.isEmpty()) {
            if (canDump.isEmpty() && level != null) {
                for (Direction direction : Direction.values()) {
                    canDump.put(
                            direction,
                            CoreFluidUtil.canAcceptFluid(
                                    level,
                                    getBlockPos().relative(direction),
                                    direction.getOpposite(),
                                    fluid
                            )
                    );
                }
            }

            for (boolean canAccept : canDump.values()) {
                if (canAccept) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean dumpFluid() {
        if (!resourceTank.isEmpty() && level != null) {
            for (Direction direction : Direction.values()) {
                if (!Boolean.TRUE.equals(canDump.get(direction))) {
                    continue;
                }

                IFluidHandler destination =
                        FluidUtil.getFluidHandler(
                                level,
                                getBlockPos().relative(direction),
                                direction.getOpposite()
                        ).orElse(null);

                if (destination != null) {
                    FluidStack transferred = FluidUtil.tryFluidTransfer(
                            destination,
                            tankManager,
                            FluidType.BUCKET_VOLUME / 20,
                            true
                    );

                    if (!transferred.isEmpty()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public void onNeighborTileChange(
            Level level,
            BlockPos pos,
            BlockPos neighbor
    ) {
        super.onNeighborTileChange(level, pos, neighbor);
        canDump.clear();
    }

    // Processing

    @Override
    protected boolean workCycle() {
        if (currentRecipe == null) {
            return true;
        }

        FillStatus status;

        if (currentRecipe.fillRecipe) {
            status = FluidHelper.fillContainers(
                    tankManager,
                    this,
                    InventoryBottler.SLOT_FILLING_PROCESSING,
                    InventoryBottler.SLOT_OUTPUT_FULL_CONTAINER,
                    currentRecipe.fluid.getFluid(),
                    true
            );
        } else {
            status = FluidHelper.drainContainers(
                    tankManager,
                    this,
                    InventoryBottler.SLOT_EMPTYING_PROCESSING,
                    InventoryBottler.SLOT_OUTPUT_EMPTY_CONTAINER,
                    true
            );
        }

        if (status == FillStatus.SUCCESS) {
            currentRecipe = null;
            return true;
        }

        return false;
    }

    private void checkFillRecipe() {
        var emptyCan = getItem(
                InventoryBottler.SLOT_FILLING_PROCESSING
        );

        if (emptyCan.isEmpty()) {
            return;
        }

        FluidStack resource = resourceTank.getFluid();

        if (resource == null || resource.isEmpty()) {
            return;
        }

        if (currentRecipe == null
                || !currentRecipe.matchEmpty(emptyCan, resource)) {

            currentRecipe = BottlerRecipe.createFillingRecipe(
                    resource.getFluid(),
                    emptyCan
            );

            if (currentRecipe != null) {
                float viscosityMultiplier =
                        resource.getFluid()
                                .getFluidType()
                                .getViscosity(resource) / 1000.0f;

                viscosityMultiplier =
                        (viscosityMultiplier - 1.0f) / 20.0f + 1.0f;

                int fillAmount = Math.min(
                        currentRecipe.fluid.getAmount(),
                        resource.getAmount()
                );

                float fillTime =
                        fillAmount / (float) FluidType.BUCKET_VOLUME;

                fillTime *= viscosityMultiplier;

                setTicksPerWorkCycle(
                        Math.round(fillTime * TICKS_PER_RECIPE_TIME)
                );

                setEnergyPerWorkCycle(
                        Math.round(fillTime * ENERGY_PER_RECIPE_TIME)
                );
            }
        }
    }

    private void checkEmptyRecipe() {
        var filledCan = getItem(
                InventoryBottler.SLOT_EMPTYING_PROCESSING
        );

        if (filledCan.isEmpty()) {
            return;
        }

        if (currentRecipe == null
                || (!currentRecipe.matchFilled(filledCan)
                && !currentRecipe.fillRecipe)) {

            currentRecipe = BottlerRecipe.createEmptyingRecipe(
                    filledCan
            );

            if (currentRecipe != null) {
                FluidStack resource = currentRecipe.fluid;

                float viscosityMultiplier =
                        resource.getFluid()
                                .getFluidType()
                                .getViscosity(resource) / 1000.0f;

                viscosityMultiplier =
                        (viscosityMultiplier - 1.0f) / 20.0f + 1.0f;

                int fillAmount = currentRecipe.fluid.getAmount();

                float fillTime =
                        fillAmount / (float) FluidType.BUCKET_VOLUME;

                fillTime *= viscosityMultiplier;

                setTicksPerWorkCycle(
                        Math.round(fillTime * TICKS_PER_RECIPE_TIME)
                );

                setEnergyPerWorkCycle(0);
            }
        }
    }

    @Override
    public void onTake(int slotIndex, Player player) {
        if (slotIndex == InventoryBottler.SLOT_EMPTYING_PROCESSING) {
            if (currentRecipe != null && !currentRecipe.fillRecipe) {
                currentRecipe = null;
                setTicksPerWorkCycle(0);
            }
        } else if (slotIndex == InventoryBottler.SLOT_FILLING_PROCESSING) {
            if (currentRecipe != null && currentRecipe.fillRecipe) {
                currentRecipe = null;
                setTicksPerWorkCycle(0);
            }
        }
    }

    // GUI synchronization

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        super.writeGuiData(data);
        data.writeBoolean(
                currentRecipe != null && currentRecipe.fillRecipe
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readGuiData(PacketBufferForestry data) {
        super.readGuiData(data);
        isFillRecipe = data.readBoolean();
    }

    // Work availability

    @Override
    public boolean hasResourcesMin(float percentage) {
        var emptyCan = getItem(
                InventoryBottler.SLOT_FILLING_PROCESSING
        );

        if (emptyCan.isEmpty()) {
            return false;
        }

        return (float) emptyCan.getCount()
                / emptyCan.getMaxStackSize() > percentage;
    }

    @Override
    public boolean hasWork() {
        IErrorLogic errorLogic = getErrorLogic();
        errorLogic.clearErrors();

        FillStatus emptyStatus;

        checkEmptyRecipe();

        if (currentRecipe != null) {
            emptyStatus = FluidHelper.drainContainers(
                    tankManager,
                    this,
                    InventoryBottler.SLOT_EMPTYING_PROCESSING,
                    InventoryBottler.SLOT_OUTPUT_EMPTY_CONTAINER,
                    false
            );
        } else {
            emptyStatus = null;
        }

        FillStatus fillStatus;

        if (emptyStatus == null || emptyStatus != FillStatus.SUCCESS) {
            checkFillRecipe();

            if (currentRecipe == null) {
                return false;
            }

            fillStatus = FluidHelper.fillContainers(
                    tankManager,
                    this,
                    InventoryBottler.SLOT_FILLING_PROCESSING,
                    InventoryBottler.SLOT_OUTPUT_FULL_CONTAINER,
                    currentRecipe.fluid.getFluid(),
                    false
            );
        } else {
            return true;
        }

        if (fillStatus == FillStatus.SUCCESS) {
            return true;
        }

        errorLogic.setCondition(
                fillStatus == FillStatus.NO_FLUID,
                EnumErrorCode.NO_RESOURCE_LIQUID
        );

        errorLogic.setCondition(
                fillStatus == FillStatus.NO_SPACE,
                EnumErrorCode.NO_SPACE_INVENTORY
        );

        errorLogic.setCondition(
                emptyStatus == FillStatus.NO_SPACE_FLUID,
                EnumErrorCode.NO_SPACE_TANK
        );

        if (emptyStatus == FillStatus.INVALID_INPUT
                || fillStatus == FillStatus.INVALID_INPUT
                || errorLogic.hasErrors()) {

            currentRecipe = null;
            return false;
        }

        return true;
    }

    // Tank information

    @Override
    public TankRenderInfo getResourceTankInfo() {
        return new TankRenderInfo(resourceTank);
    }

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    // Fluid capability

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidHandler.cast();
        }

        return super.getCapability(capability, direction);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidHandler.invalidate();
    }

    // GUI handlers

    @Override
    @OnlyIn(Dist.CLIENT)
    public GuiBottler getGui(Player player, int data) {
        return new GuiBottler(
                data,
                player.getInventory(),
                this
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerBottler(
                data,
                player.getInventory(),
                this
        );
    }
}

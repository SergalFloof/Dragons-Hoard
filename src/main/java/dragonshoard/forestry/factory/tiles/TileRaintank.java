
package dragonshoard.forestry.factory.tiles;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.errors.EnumErrorCode;
import dragonshoard.forestry.core.fluids.ContainerFiller;
import dragonshoard.forestry.core.fluids.DrainOnlyFluidHandlerWrapper;
import dragonshoard.forestry.core.fluids.FilteredTank;
import dragonshoard.forestry.core.fluids.FluidHelper;
import dragonshoard.forestry.core.fluids.TankManager;
import dragonshoard.forestry.factory.gui.GuiRaintank;
import dragonshoard.forestry.core.tiles.ILiquidTankTile;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.factory.gui.ContainerRaintank;
import dragonshoard.forestry.factory.inventory.InventoryRaintank;

public class TileRaintank extends TileBase implements ILiquidTankTile {
    private static final FluidStack STACK_WATER =
            new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME);

    private static final FluidStack WATER_PER_UPDATE =
            new FluidStack(Fluids.WATER, Constants.RAINTANK_AMOUNT_PER_UPDATE);

    private final FilteredTank resourceTank;
    private final TankManager tankManager;
    private final ContainerFiller containerFiller;

    private final LazyOptional<IFluidHandler> fluidHandler;

    @Nullable
    private Boolean canDumpBelow;

    private boolean dumpingFluid;

    // Client-side container filling progress.
    private int fillingProgress;

    public TileRaintank(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);

        setInternalInventory(new InventoryRaintank(this));

        resourceTank = new FilteredTank(
                Constants.RAINTANK_TANK_CAPACITY
        ).setFilters(Fluids.WATER);

        tankManager = new TankManager(this, resourceTank);

        containerFiller = new ContainerFiller(
                resourceTank,
                Constants.RAINTANK_FILLING_TIME,
                this,
                InventoryRaintank.SLOT_RESOURCE,
                InventoryRaintank.SLOT_PRODUCT
        );

        fluidHandler = LazyOptional.of(() -> tankManager);
    }

    // ---------------------------------------------------------------------
    // Saving and loading
    // ---------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tankManager.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tankManager.readFromNBT(tag);
    }

    // ---------------------------------------------------------------------
    // Network synchronization
    // ---------------------------------------------------------------------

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

    // ---------------------------------------------------------------------
    // Server ticking
    // ---------------------------------------------------------------------

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (level == null || level.isClientSide) {
            return;
        }

        if (updateOnInterval(20)) {
            updateRainCollection();
            containerFiller.updateServerSide();
        }

        if (canDumpBelow == null) {
            canDumpBelow = FluidHelper.canAcceptFluid(
                    level,
                    getBlockPos().below(),
                    Direction.UP,
                    STACK_WATER
            );
        }

        if (Boolean.TRUE.equals(canDumpBelow)) {
            if (dumpingFluid || updateOnInterval(20)) {
                dumpingFluid = dumpFluidBelow();
            }
        }
    }

    private void updateRainCollection() {
        if (level == null) {
            return;
        }

        var pos = getBlockPos();
        var posAbove = pos.above();

        Biome biome = level.getBiome(pos).value();

        var errorLogic = getErrorLogic();

        errorLogic.setCondition(
                !biome.hasPrecipitation(),
                EnumErrorCode.NO_RAIN_BIOME
        );

        errorLogic.setCondition(
                !level.canSeeSky(posAbove),
                EnumErrorCode.NO_SKY_RAIN_TANK
        );

        errorLogic.setCondition(
                !level.isRainingAt(posAbove),
                EnumErrorCode.NOT_RAINING
        );

        if (!errorLogic.hasErrors()) {
            resourceTank.fill(
                    WATER_PER_UPDATE,
                    IFluidHandler.FluidAction.EXECUTE
            );
        }
    }

    private boolean dumpFluidBelow() {
        if (level == null || resourceTank.isEmpty()) {
            return false;
        }

        var destinationOptional = FluidUtil.getFluidHandler(
                level,
                getBlockPos().below(),
                Direction.UP
        );

        IFluidHandler destination = destinationOptional.orElse(null);

        if (destination == null) {
            return false;
        }

        FluidStack transferred = FluidUtil.tryFluidTransfer(
                destination,
                tankManager,
                FluidType.BUCKET_VOLUME / 20,
                true
        );

        return transferred != null && !transferred.isEmpty();
    }

    // ---------------------------------------------------------------------
    // Container filling progress
    // ---------------------------------------------------------------------

    public boolean isFilling() {
        return fillingProgress > 0;
    }

    public int getFillProgressScaled(int scale) {
        return fillingProgress * scale
                / Constants.RAINTANK_FILLING_TIME;
    }

    /**
     * Gets the filling progress for the container's DataSlot.
     */
    public int getFillingProgressForSync() {
        return containerFiller.getFillingProgress();
    }

    /**
     * Receives the filling progress synchronized by the container.
     */
    public void setFillingProgressFromSync(int progress) {
        fillingProgress = Math.max(0, progress);
    }

    // ---------------------------------------------------------------------
    // Tank access
    // ---------------------------------------------------------------------

    public TankManager getTankManager() {
        return tankManager;
    }

    // ---------------------------------------------------------------------
    // Neighbor changes
    // ---------------------------------------------------------------------

    @Override
    public void onNeighborTileChange(
            Level level,
            BlockPos pos,
            BlockPos neighbor
    ) {
        super.onNeighborTileChange(level, pos, neighbor);

        if (neighbor.equals(pos.below())) {
            canDumpBelow = FluidHelper.canAcceptFluid(
                    level,
                    neighbor,
                    Direction.UP,
                    STACK_WATER
            );
        }
    }

    // ---------------------------------------------------------------------
    // Fluid capability
    // ---------------------------------------------------------------------

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            if (direction == Direction.DOWN) {
                return LazyOptional.of(
                        () -> (IFluidHandler)
                                new DrainOnlyFluidHandlerWrapper(tankManager)
                ).cast();
            }

            return fluidHandler.cast();
        }

        return super.getCapability(capability, direction);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidHandler.invalidate();
    }

    // ---------------------------------------------------------------------
    // GUI and container
    // ---------------------------------------------------------------------

    @Nullable
    @Override
    public GuiRaintank getGui(Player player, int data) {
        return new GuiRaintank(
                data,
                player.getInventory(),
                this
        );
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerRaintank(
                data,
                player.getInventory(),
                this
        );
    }
}

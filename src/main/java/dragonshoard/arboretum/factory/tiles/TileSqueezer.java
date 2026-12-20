
package dragonshoard.arboretum.factory.tiles;

import java.io.IOException;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.CircuitSocketType;
import dragonshoard.arboretum.api.circuits.ICircuitBoard;
import dragonshoard.arboretum.api.circuits.ICircuitSocketType;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.recipes.ISqueezerRecipe;
import dragonshoard.arboretum.core.circuits.ISocketable;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.StandardTank;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.inventory.InventoryAdapter;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.render.TankRenderInfo;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.arboretum.factory.gui.ContainerSqueezer;
import dragonshoard.arboretum.factory.gui.GuiSqueezer;
import dragonshoard.arboretum.factory.inventory.InventorySqueezer;
import dragonshoard.arboretum.factory.recipes.SqueezerRecipeManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class TileSqueezer extends TilePowered
        implements ISocketable, ILiquidTankTile {

    private static final int TICKS_PER_RECIPE_TIME = 1;
    private static final int ENERGY_PER_WORK_CYCLE = 2000;
    private static final int ENERGY_PER_RECIPE_TIME =
            ENERGY_PER_WORK_CYCLE / 10;

    private final InventoryAdapter sockets =
            new InventoryAdapter(1, "sockets");

    private final StandardTank productTank;
    private final TankManager tankManager;
    private final InventorySqueezer inventory;

    private final LazyOptional<IFluidHandler> fluidHandler;

    @Nullable
    private ISqueezerRecipe currentRecipe;

    public TileSqueezer(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(
                type,
                pos,
                state,
                1100,
                Constants.MACHINE_MAX_ENERGY
        );

        this.inventory = new InventorySqueezer(this);
        setInternalInventory(this.inventory);

        this.productTank = new StandardTank(
                Constants.PROCESSOR_TANK_CAPACITY,
                false,
                true
        );

        this.tankManager = new TankManager(this, productTank);
        this.fluidHandler = LazyOptional.of(() -> tankManager);
    }

    /* Saving and loading */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tankManager.writeToNBT(tag);
        sockets.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        tankManager.readFromNBT(tag);
        sockets.readFromNBT(tag);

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
    public void writeGuiData(PacketBufferForestry data) {
        super.writeGuiData(data);
        tankManager.writeData(data);
        sockets.writeData(data);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readGuiData(PacketBufferForestry data) {
        super.readGuiData(data);

        tankManager.readData(data);

        try {
            sockets.readData(data);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read squeezer socket data",
                    e
            );
        }
    }

    /* Working */

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (updateOnInterval(20)) {
            FluidStack fluid = productTank.getFluid();

            if (fluid != null && !fluid.isEmpty()) {
                inventory.fillContainers(fluid, tankManager);
            }
        }
    }

    @Override
    protected boolean workCycle() {
        if (currentRecipe == null) {
            return false;
        }

        if (!inventory.removeResources(currentRecipe.getResources())) {
            return false;
        }

        FluidStack resultFluid = currentRecipe.getFluidOutput();

        productTank.fill(
                resultFluid,
                IFluidHandler.FluidAction.EXECUTE
        );

        if (!currentRecipe.getRemnants().isEmpty()
                && level != null
                && level.random.nextFloat()
                        < currentRecipe.getRemnantsChance()) {

            ItemStack remnant = currentRecipe.getRemnants().copy();
            inventory.addRemnant(remnant, true);
        }

        return true;
    }

    private boolean checkRecipe() {
        ISqueezerRecipe matchingRecipe = null;

        if (inventory.hasResources()) {
            NonNullList<ItemStack> resources = inventory.getResources();

            if (currentRecipe != null
                    && ItemStackUtil.containsSets(
                            currentRecipe.getResources(),
                            resources,
                            true,
                            false
                    ) > 0) {
                matchingRecipe = currentRecipe;
            } else {
                matchingRecipe =
                        SqueezerRecipeManager.findMatchingRecipe(resources);
            }
        }

        if (currentRecipe != matchingRecipe) {
            currentRecipe = matchingRecipe;

            if (currentRecipe != null) {
                int recipeTime = currentRecipe.getProcessingTime();

                setTicksPerWorkCycle(
                        recipeTime * TICKS_PER_RECIPE_TIME
                );

                setEnergyPerWorkCycle(
                        recipeTime * ENERGY_PER_RECIPE_TIME
                );
            }
        }

        getErrorLogic().setCondition(
                currentRecipe == null,
                EnumErrorCode.NO_RECIPE
        );

        return currentRecipe != null;
    }

    @Override
    public boolean hasWork() {
        checkRecipe();

        boolean hasResources = inventory.hasResources();
        boolean hasRecipe = true;
        boolean canFill = true;
        boolean canAdd = true;

        if (hasResources) {
            hasRecipe = currentRecipe != null;

            if (hasRecipe) {
                FluidStack resultFluid = currentRecipe.getFluidOutput();

                int simulatedFill = productTank.fill(
                        resultFluid,
                        IFluidHandler.FluidAction.SIMULATE
                );

                canFill = simulatedFill == resultFluid.getAmount();

                if (!currentRecipe.getRemnants().isEmpty()) {
                    canAdd = inventory.addRemnant(
                            currentRecipe.getRemnants(),
                            false
                    );
                }
            }
        }

        IErrorLogic errorLogic = getErrorLogic();

        errorLogic.setCondition(
                !hasResources,
                EnumErrorCode.NO_RESOURCE
        );

        errorLogic.setCondition(
                !hasRecipe,
                EnumErrorCode.NO_RECIPE
        );

        errorLogic.setCondition(
                !canFill,
                EnumErrorCode.NO_SPACE_TANK
        );

        errorLogic.setCondition(
                !canAdd,
                EnumErrorCode.NO_SPACE_INVENTORY
        );

        return hasResources && hasRecipe && canFill && canAdd;
    }

    @Override
    public TankRenderInfo getProductTankInfo() {
        return new TankRenderInfo(productTank);
    }

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    /* ISocketable */

    @Override
    public int getSocketCount() {
        return sockets.getSizeInventory();
    }

    @Override
    public ItemStack getSocket(int slot) {
        return sockets.getStackInSlot(slot);
    }

    @Override
    public void setSocket(int slot, ItemStack stack) {
        if (!stack.isEmpty()
                && !ChipsetManager.circuitRegistry.isChipset(stack)) {
            return;
        }

        ItemStack previousStack = sockets.getStackInSlot(slot);

        if (!previousStack.isEmpty()
                && ChipsetManager.circuitRegistry.isChipset(previousStack)) {

            ICircuitBoard previousChipset =
                    ChipsetManager.circuitRegistry.getCircuitBoard(
                            previousStack
                    );

            if (previousChipset != null) {
                previousChipset.onRemoval(this);
            }
        }

        sockets.setInventorySlotContents(slot, stack);

        if (!stack.isEmpty()) {
            ICircuitBoard chipset =
                    ChipsetManager.circuitRegistry.getCircuitBoard(stack);

            if (chipset != null) {
                chipset.onInsertion(this);
            }
        }
    }

    @Override
    public ICircuitSocketType getSocketType() {
        return CircuitSocketType.MACHINE;
    }

    /* Capabilities */

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable net.minecraft.core.Direction side
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidHandler.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidHandler.invalidate();
    }

    /* GUI and container */

    @Override
    @OnlyIn(Dist.CLIENT)
    public GuiSqueezer getGui(Player player, int containerId) {
        if (!(player instanceof ServerPlayer)) {
            return null;
        }

        return new GuiSqueezer(
                containerId,
                ((ServerPlayer) player).getInventory(),
                this
        );
    }

    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId
    ) {
        return new ContainerSqueezer(
                containerId,
                player.getInventory(),
                this
        );
    }
}


package dragonshoard.arboretum.core.tiles;

import javax.annotation.Nullable;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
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
import net.minecraftforge.fluids.capability.IFluidHandler;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.fluids.FilteredTank;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.gui.ContainerAnalyzer;
import dragonshoard.arboretum.core.gui.GuiAnalyzer;
import dragonshoard.arboretum.core.inventory.InventoryAnalyzer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.packets.PacketItemStackDisplay;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.core.inventory.wrappers.InventoryMapper;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.world.IItemStackDisplay;

public class TileAnalyzer extends TilePowered
implements ILiquidTankTile, IItemStackDisplay, MenuProvider {

    private static final int TIME_TO_ANALYZE = 125;
    private static final int HONEY_REQUIRED = 100;

    private final FilteredTank resourceTank;
    private final TankManager tankManager;
    private final InventoryMapper invInput;
    private final InventoryMapper invOutput;

    @Nullable
    private IIndividual specimenToAnalyze;

    private ItemStack individualOnDisplayClient = ItemStack.EMPTY;

    public TileAnalyzer(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(
                type,
                pos,
                state,
                800,
                Constants.MACHINE_MAX_ENERGY
        );

        setInternalInventory(new InventoryAnalyzer(this));

        resourceTank = new FilteredTank(Constants.PROCESSOR_TANK_CAPACITY)
                .setFilters(Fluids.FOR_HONEY.getFluid());

        tankManager = new TankManager(this, resourceTank);

        invInput = new InventoryMapper(
                getInternalInventory(),
                InventoryAnalyzer.SLOT_INPUT_1,
                InventoryAnalyzer.SLOT_INPUT_COUNT
        );

        invOutput = new InventoryMapper(
                getInternalInventory(),
                InventoryAnalyzer.SLOT_OUTPUT_1,
                InventoryAnalyzer.SLOT_OUTPUT_COUNT
        );
    }

    /* Saving and loading */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tankManager.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tankManager.readFromNBT(tag);

        ItemStack stackToAnalyze =
        		getItem(InventoryAnalyzer.SLOT_ANALYZE);

        if (!stackToAnalyze.isEmpty()) {
            specimenToAnalyze =
                    AlleleManager.alleleRegistry.getIndividual(stackToAnalyze);

            if (specimenToAnalyze != null) {
                boolean alreadyAnalyzed = specimenToAnalyze.isAnalyzed();

                // Older saves did not store the work cycle duration.
                if (!tag.contains("TicksPerWorkCycle")) {
                    setTicksPerWorkCycle(alreadyAnalyzed ? 1 : TIME_TO_ANALYZE);
                }

                setEnergyPerWorkCycle(
                        alreadyAnalyzed ? 0 : Config.analyzerEnergyPerWork
                );
            }
        }
    }

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (updateOnInterval(20)) {
            FluidHelper.drainContainers(
                    tankManager,
                    this,
                    InventoryAnalyzer.SLOT_CAN
            );
        }
    }

    /* Working */

    @Override
    public boolean workCycle() {
        ItemStack stackToAnalyze =
        		getItem(InventoryAnalyzer.SLOT_ANALYZE);

        if (stackToAnalyze.isEmpty() || specimenToAnalyze == null) {
            return false;
        }

        if (!specimenToAnalyze.isAnalyzed()) {
            FluidStack drained = resourceTank.drain(
                    HONEY_REQUIRED,
                    IFluidHandler.FluidAction.SIMULATE
            );

            if (drained.getAmount() != HONEY_REQUIRED) {
                return false;
            }

            resourceTank.drain(
                    HONEY_REQUIRED,
                    IFluidHandler.FluidAction.EXECUTE
            );

            specimenToAnalyze.analyze();

            CompoundTag specimenTag = new CompoundTag();
            specimenToAnalyze.writeToNBT(specimenTag);
            stackToAnalyze.setTag(specimenTag);
        }

        boolean added = CoreInventoryUtil.tryAddStack(invOutput, stackToAnalyze, true);

        if (!added) {
            return false;
        }

        getInternalInventory().setItem(
                InventoryAnalyzer.SLOT_ANALYZE,
                ItemStack.EMPTY
        );

        PacketItemStackDisplay packet =
                new PacketItemStackDisplay(this, getIndividualOnDisplay());

        NetworkUtil.sendNetworkPacket(packet, getBlockPos(), level);

        return true;
    }

    @Nullable
    private Integer getInputSlotIndex() {
        for (int slotIndex = 0; slotIndex < invInput.getContainerSize(); slotIndex++) {
            ItemStack inputStack = invInput.getItem(slotIndex);

            if (AlleleManager.alleleRegistry.isIndividual(inputStack)) {
                return slotIndex;
            }
        }

        return null;
    }

    /* Network */

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);

        ItemStack displayStack = getIndividualOnDisplay();
        data.writeItem(displayStack);

        tankManager.writeData(data);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readData(PacketBufferForestry data) {
        super.readData(data);

        individualOnDisplayClient = data.readItem();
        tankManager.readData(data);
    }

    @Override
    public void handleItemStackForDisplay(ItemStack itemStack) {
        if (!ItemStack.matches(itemStack, individualOnDisplayClient)) {
            individualOnDisplayClient = itemStack;

            if (level != null && level.isClientSide) {
                level.sendBlockUpdated(
                        getBlockPos(),
                        getBlockState(),
                        getBlockState(),
                        2
                );
            }
        }
    }

    /* State information */

    @Override
    public boolean hasWork() {
        moveSpecimenToAnalyzeSlot();

        ItemStack specimen =
        		getItem(InventoryAnalyzer.SLOT_ANALYZE);

        boolean hasSpecimen = !specimen.isEmpty();
        boolean hasResource = true;
        boolean hasSpace = true;

        if (hasSpecimen) {
            hasSpace = CoreInventoryUtil.tryAddStack(
                    invOutput,
                    specimen,
                    true,
                    false
            );

            if (specimenToAnalyze != null && !specimenToAnalyze.isAnalyzed()) {
                FluidStack drained = resourceTank.drain(
                        HONEY_REQUIRED,
                        IFluidHandler.FluidAction.SIMULATE
                );

                hasResource = drained.getAmount() == HONEY_REQUIRED;
            }
        }

        getErrorLogic().setCondition(!hasSpecimen, EnumErrorCode.NO_SPECIMEN);
        getErrorLogic().setCondition(!hasResource, EnumErrorCode.NO_RESOURCE_LIQUID);
        getErrorLogic().setCondition(!hasSpace, EnumErrorCode.NO_SPACE_INVENTORY);

        return hasSpecimen && hasResource && hasSpace;
    }

    private void moveSpecimenToAnalyzeSlot() {
        if (!getItem(InventoryAnalyzer.SLOT_ANALYZE).isEmpty()) {
            return;
        }

        Integer slotIndex = getInputSlotIndex();

        if (slotIndex == null) {
            return;
        }

        ItemStack inputStack = invInput.getItem(slotIndex);

        if (inputStack.isEmpty()) {
            return;
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)
                && !TreeManager.treeRoot.isMember(inputStack)) {
            inputStack = GeneticsUtil.convertToGeneticEquivalent(inputStack);
        }

        specimenToAnalyze = AlleleManager.alleleRegistry.getIndividual(inputStack);

        if (specimenToAnalyze == null) {
            return;
        }

        getInternalInventory().setItem(
                InventoryAnalyzer.SLOT_ANALYZE,
                inputStack
        );

        invInput.setItem(slotIndex, ItemStack.EMPTY);

        if (specimenToAnalyze.isAnalyzed()) {
            setTicksPerWorkCycle(1);
            setEnergyPerWorkCycle(0);
        } else {
            setTicksPerWorkCycle(TIME_TO_ANALYZE);
            setEnergyPerWorkCycle(Config.analyzerEnergyPerWork);
        }

        PacketItemStackDisplay packet =
                new PacketItemStackDisplay(this, getIndividualOnDisplay());

        NetworkUtil.sendNetworkPacket(packet, getBlockPos(), level);
    }

    public ItemStack getIndividualOnDisplay() {
        if (level != null && level.isClientSide) {
            return individualOnDisplayClient;
        }

        return getItem(InventoryAnalyzer.SLOT_ANALYZE);
    }

    /* ILiquidTankTile */

    @Override
    public TankManager getTankManager() {
        return tankManager;
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction direction
    ) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return LazyOptional.of(() -> tankManager).cast();
        }

        return super.getCapability(capability, direction);
    }

    /* GUI */

    @Override
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(
            Player player,
            int data
    ) {
        if (!(player instanceof net.minecraft.client.player.LocalPlayer localPlayer)) {
            return null;
        }

        return new GuiAnalyzer(localPlayer.getInventory(), this);
    }

    @Override
    public AbstractContainerMenu createMenu(
            int containerId,
            Inventory inventory,
            Player player
    ) {
        return new ContainerAnalyzer(containerId, inventory, this);
    }
    
    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public BlockPos getCoordinates() {
        return getBlockPos();
    }

    @Override
    public Level getWorldObj() {
        return getLevel();
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return getContainer(player, 0, data);
    }

    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data
    ) {
        return new ContainerAnalyzer(
                containerId,
                player.getInventory(),
                this
        );
    }
}

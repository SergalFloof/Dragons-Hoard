
package dragonshoard.forestry.energy.tiles;

import java.io.IOException;
import java.util.Collection;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import dragonshoard.forestry.api.fuels.FuelManager;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.errors.EnumErrorCode;
import dragonshoard.forestry.core.inventory.AdjacentInventoryCache;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.inventory.wrappers.InventoryMapper;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.tiles.TemperatureState;
import dragonshoard.forestry.core.tiles.TileEngine;
import dragonshoard.forestry.core.utils.InventoryUtil;
import dragonshoard.forestry.energy.gui.ContainerEnginePeat;
import dragonshoard.forestry.energy.gui.GuiEnginePeat;
import dragonshoard.forestry.energy.inventory.InventoryEnginePeat;

public class TileEnginePeat extends TileEngine implements WorldlyContainer {

    private ItemStack fuel = ItemStack.EMPTY;

    private int burnTime;
    private int totalBurnTime;
    private int ashProduction;

    private final int ashForItem;

    private final AdjacentInventoryCache inventoryCache =
            new AdjacentInventoryCache(this, getTileCache());

    public TileEnginePeat(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(
                type,
                pos,
                state,
                "engine.copper",
                Constants.ENGINE_COPPER_HEAT_MAX,
                200000
        );

        ashForItem = Constants.ENGINE_COPPER_ASH_FOR_ITEM;
        setInternalInventory(new InventoryEnginePeat(this));
    }

    private int getFuelSlot() {
        IInventoryAdapter inventory = getInternalInventory();

        ItemStack stack =
                inventory.getItem(InventoryEnginePeat.SLOT_FUEL);

        if (stack.isEmpty()) {
            return -1;
        }

        return determineFuelValue(stack) > 0
                ? InventoryEnginePeat.SLOT_FUEL
                : -1;
    }

    private int getFreeWasteSlot() {
        IInventoryAdapter inventory = getInternalInventory();

        for (int i = InventoryEnginePeat.SLOT_WASTE_1;
                i <= InventoryEnginePeat.SLOT_WASTE_COUNT;
                i++) {

            ItemStack waste = inventory.getItem(i);

            if (waste.isEmpty()) {
                return i;
            }

            if (waste.getItem() != ModuleCore.getItems().ash) {
                continue;
            }

            if (waste.getCount() < waste.getMaxStackSize()) {
                return i;
            }
        }

        return -1;
    }

    @Override
    protected void updateServerSide() {
        super.updateServerSide();

        if (!updateOnInterval(40)) {
            return;
        }

        dumpStash();

        int fuelSlot = getFuelSlot();

        boolean hasFuel = fuelSlot >= 0
                && determineBurnDuration(
                        getInternalInventory().getItem(fuelSlot)
                ) > 0;

        getErrorLogic().setCondition(
                !hasFuel,
                EnumErrorCode.NO_FUEL
        );
    }

    @Override
    protected void burn() {
        currentOutput = 0;

        if (burnTime > 0) {
            burnTime--;
            addAsh(1);

            if (isRedstoneActivated()) {
                currentOutput = determineFuelValue(fuel);
                energyManager.generateEnergy(currentOutput);

                if (level != null) {
                    level.updateNeighbourForOutputSignal(
                            getBlockPos(),
                            getBlockState().getBlock()
                    );
                }
            }
        } else if (isRedstoneActivated()) {
            int fuelSlot = getFuelSlot();
            int wasteSlot = getFreeWasteSlot();

            if (fuelSlot >= 0 && wasteSlot >= 0) {
                IInventoryAdapter inventory = getInternalInventory();
                ItemStack fuelStack = inventory.getItem(fuelSlot);

                burnTime = totalBurnTime =
                        determineBurnDuration(fuelStack);

                if (burnTime > 0 && !fuelStack.isEmpty()) {
                    fuel = fuelStack.copy();
                    removeItem(fuelSlot, 1);
                }
            }
        }
    }

    @Override
    protected int dissipateHeat() {
        if (heat <= 0) {
            return 0;
        }

        int loss = 0;

        if (!isBurning()) {
            loss++;
        }

        TemperatureState tempState = getTemperatureState();

        if (tempState == TemperatureState.OVERHEATING
                || tempState == TemperatureState.OPERATING_TEMPERATURE) {
            loss++;
        }

        heat -= loss;
        return loss;
    }

    @Override
    protected int generateHeat() {
        int heatToAdd = 0;

        if (isBurning()) {
            heatToAdd++;

            if ((double) energyManager.getEnergyStored()
                    / (double) energyManager.getMaxEnergyStored() > 0.5D) {
                heatToAdd++;
            }
        }

        addHeat(heatToAdd);
        return heatToAdd;
    }

    private void addAsh(int amount) {
        ashProduction += amount;

        if (ashProduction < ashForItem) {
            return;
        }

        int wasteSlot = getFreeWasteSlot();

        if (wasteSlot >= 0) {
            IInventoryAdapter inventory = getInternalInventory();
            ItemStack wasteStack = inventory.getItem(wasteSlot);

            if (wasteStack.isEmpty()) {
                inventory.setItem(
                        wasteSlot,
                        ModuleCore.getItems().ash.getItemStack()
                );
            } else {
                wasteStack.grow(1);
                inventory.setChanged();
            }
        }

        ashProduction = 0;
        dumpStash();
    }

    /**
     * Returns the power produced per engine cycle by the supplied fuel.
     */
    private static int determineFuelValue(ItemStack fuel) {
        if (FuelManager.copperEngineFuel.containsKey(fuel)) {
            return FuelManager.copperEngineFuel.get(fuel).getPowerPerCycle();
        }

        return 0;
    }

    /**
     * Returns the burn duration of the supplied fuel.
     */
    private static int determineBurnDuration(ItemStack fuel) {
        if (FuelManager.copperEngineFuel.containsKey(fuel)) {
            return FuelManager.copperEngineFuel.get(fuel).getBurnDuration();
        }

        return 0;
    }

    /* Waste ejection */

    private InventoryMapper getWasteInventory() {
        return new InventoryMapper(
                this,
                InventoryEnginePeat.SLOT_WASTE_1,
                InventoryEnginePeat.SLOT_WASTE_COUNT
        );
    }

    private void dumpStash() {
        IItemHandler wasteItemHandler =
                new InvWrapper(getWasteInventory());

        Direction powerSide = getFacing();

        Collection<IItemHandler> inventories =
                inventoryCache.getAdjacentInventoriesOtherThan(powerSide);

        InventoryUtil.moveItemStack(
                wasteItemHandler,
                inventories
        );
    }

    /* Engine state */

    @Override
    public boolean isBurning() {
        return mayBurn() && burnTime > 0;
    }

    @Override
    public int getBurnTimeRemainingScaled(int scale) {
        if (totalBurnTime == 0) {
            return 0;
        }

        return burnTime * scale / totalBurnTime;
    }

    @Override
    public boolean hasFuelMin(float percentage) {
        int fuelSlot = getFuelSlot();

        if (fuelSlot < 0) {
            return false;
        }

        IInventoryAdapter inventory = getInternalInventory();
        ItemStack stack = inventory.getItem(fuelSlot);

        return (float) stack.getCount()
                / (float) stack.getMaxStackSize() > percentage;
    }

    /* Saving and loading */

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        fuel = tag.contains("EngineFuelItemStack")
                ? ItemStack.of(tag.getCompound("EngineFuelItemStack"))
                : ItemStack.EMPTY;

        burnTime = tag.getInt("EngineBurnTime");
        totalBurnTime = tag.getInt("EngineTotalTime");
        ashProduction = tag.getInt("AshProduction");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        if (!fuel.isEmpty()) {
            tag.put(
                    "EngineFuelItemStack",
                    fuel.save(new CompoundTag())
            );
        }

        tag.putInt("EngineBurnTime", burnTime);
        tag.putInt("EngineTotalTime", totalBurnTime);
        tag.putInt("AshProduction", ashProduction);
    }

    /* GUI synchronization */

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        super.writeGuiData(data);

        data.writeInt(burnTime);
        data.writeInt(totalBurnTime);
    }

    @Override
    public void readGuiData(PacketBufferForestry data) throws IOException {
        super.readGuiData(data);

        burnTime = data.readInt();
        totalBurnTime = data.readInt();
    }

    /* Sided inventory */

    @Override
    public int[] getSlotsForFace(Direction side) {
        return getInternalInventory().getSlotsForFace(side);
    }

    @Override
    public boolean canPlaceItemThroughFace(
            int slot,
            ItemStack stack,
            @Nullable Direction side) {

        return getInternalInventory().canPlaceItemThroughFace(
                slot,
                stack,
                side
        );
    }

    @Override
    public boolean canTakeItemThroughFace(
            int slot,
            ItemStack stack,
            Direction side) {

        return getInternalInventory().canTakeItemThroughFace(
                slot,
                stack,
                side
        );
    }

    /* GUI and container */

    @Nullable
    @Override
    public GuiEnginePeat getGui(Player player, int data) {
        return new GuiEnginePeat(
                data,
                player.getInventory(),
                this
        );
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerEnginePeat(
                0,
                player.getInventory(),
                this
        );
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data
    ) {
        return new ContainerEnginePeat(
                containerId,
                player.getInventory(),
                this
        );
    }
}

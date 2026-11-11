package dragonshoard.forestry.farming.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.fluids.FluidStack;

import dragonshoard.forestry.api.circuits.CircuitSocketType;
import dragonshoard.forestry.api.circuits.ICircuitSocketType;
import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.IFarmInventory;
import dragonshoard.forestry.api.farming.IFarmLogic;
import dragonshoard.forestry.api.farming.IFarmable;
import dragonshoard.forestry.core.fluids.FakeTankManager;
import dragonshoard.forestry.core.fluids.ITankManager;
import dragonshoard.forestry.core.inventory.FakeInventoryAdapter;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.multiblock.FakeMultiblockController;
import dragonshoard.forestry.farming.FarmRegistry;
import dragonshoard.forestry.farming.gui.IFarmLedgerDelegate;
import dragonshoard.forestry.farming.logic.ForestryFarmIdentifier;

public class FakeFarmController extends FakeMultiblockController
        implements IFarmControllerInternal {

    public static final FakeFarmController instance =
            new FakeFarmController();

    private FakeFarmController() {
    }

    @Override
    public BlockPos getCoords() {
        return BlockPos.ZERO;
    }

    @Override
    public Vec3i getArea() {
        return Vec3i.ZERO;
    }

    @Override
    public Vec3i getOffset() {
        return Vec3i.ZERO;
    }

    @Override
    public boolean doWork() {
        return false;
    }

    @Override
    public boolean hasLiquid(FluidStack liquid) {
        return false;
    }

    @Override
    public void removeLiquid(FluidStack liquid) {
    }

    @Override
    public boolean plantGermling(
            IFarmable farmable,
            Level level,
            BlockPos pos) {
        return false;
    }

    @Override
    public IFarmInventory getFarmInventory() {
        return FakeFarmInventory.instance;
    }

    @Override
    public void setFarmLogic(
            FarmDirection direction,
            IFarmLogic logic) {
    }

    @Override
    public IFarmLogic getFarmLogic(FarmDirection direction) {
        return FarmRegistry.getInstance()
                .getProperties(ForestryFarmIdentifier.ARBOREAL)
                .getLogic(false);
    }

    @Override
    public void resetFarmLogic(FarmDirection direction) {
    }

    @Override
    public int getStoredFertilizerScaled(int scale) {
        return 0;
    }

    @Override
    public void addPendingProduce(ItemStack stack) {
    }

    @Override
    public int getSocketCount() {
        return 0;
    }

    @Override
    public ItemStack getSocket(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setSocket(int slot, ItemStack stack) {
    }

    @Override
    public ICircuitSocketType getSocketType() {
        return CircuitSocketType.NONE;
    }

    @Override
    public IFarmLedgerDelegate getFarmLedgerDelegate() {
        return FakeFarmLedgerDelegate.instance;
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return FakeInventoryAdapter.instance();
    }

    @Override
    public ITankManager getTankManager() {
        return FakeTankManager.instance;
    }

    @Override
    public String getUnlocalizedType() {
        return "for.multiblock.farm.type";
    }

    @Override
    public boolean isValidPlatform(Level level, BlockPos pos) {
        return false;
    }

    @Override
    public int getExtents(FarmDirection direction, BlockPos pos) {
        return 0;
    }

    @Override
    public void setExtents(
            FarmDirection direction,
            BlockPos pos,
            int extend) {
    }

    @Override
    public void cleanExtents(FarmDirection direction) {
    }

    private static class FakeFarmInventory implements IFarmInventory {

        public static final FakeFarmInventory instance =
                new FakeFarmInventory();

        private FakeFarmInventory() {
        }

        @Override
        public boolean hasResources(NonNullList<ItemStack> resources) {
            return false;
        }

        @Override
        public void removeResources(NonNullList<ItemStack> resources) {
        }

        @Override
        public boolean acceptsAsGermling(ItemStack itemstack) {
            return false;
        }

        @Override
        public boolean acceptsAsResource(ItemStack itemstack) {
            return false;
        }

        @Override
        public boolean acceptsAsFertilizer(ItemStack itemstack) {
            return false;
        }

        @Override
        public Container getProductInventory() {
            return FakeInventoryAdapter.instance();
        }

        @Override
        public Container getGermlingsInventory() {
            return FakeInventoryAdapter.instance();
        }

        @Override
        public Container getResourcesInventory() {
            return FakeInventoryAdapter.instance();
        }

        @Override
        public Container getFertilizerInventory() {
            return FakeInventoryAdapter.instance();
        }
    }

    private static class FakeFarmLedgerDelegate
            implements IFarmLedgerDelegate {

        public static final FakeFarmLedgerDelegate instance =
                new FakeFarmLedgerDelegate();

        private FakeFarmLedgerDelegate() {
        }

        @Override
        public float getHydrationModifier() {
            return 0;
        }

        @Override
        public float getHydrationTempModifier() {
            return 0;
        }

        @Override
        public float getHydrationHumidModifier() {
            return 0;
        }

        @Override
        public float getHydrationRainfallModifier() {
            return 0;
        }

        @Override
        public double getDrought() {
            return 0;
        }
    }
}

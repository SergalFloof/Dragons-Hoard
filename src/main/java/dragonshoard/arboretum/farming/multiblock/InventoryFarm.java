
package dragonshoard.arboretum.farming.multiblock;

import java.util.Stack;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.core.fluids.FluidHelper;
import dragonshoard.arboretum.core.fluids.TankManager;
import dragonshoard.arboretum.core.inventory.InventoryAdapterRestricted;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.arboretum.core.utils.SlotUtil;
import dragonshoard.core.inventory.wrappers.InventoryMapper;
import dragonshoard.core.util.CoreInventoryUtil;

public class InventoryFarm extends InventoryAdapterRestricted implements IFarmInventoryInternal {
    public static final int SLOT_RESOURCES_1 = 0;
    public static final int SLOT_RESOURCES_COUNT = 6;
    public static final int SLOT_GERMLINGS_1 = 6;
    public static final int SLOT_GERMLINGS_COUNT = 6;
    public static final int SLOT_PRODUCTION_1 = 12;
    public static final int SLOT_PRODUCTION_COUNT = 8;

    public static final int SLOT_FERTILIZER = 20;
    public static final int SLOT_FERTILIZER_COUNT = 1;
    public static final int SLOT_CAN = 21;
    public static final int SLOT_CAN_COUNT = 1;

    public static final int SLOT_COUNT = SLOT_RESOURCES_COUNT
            + SLOT_GERMLINGS_COUNT
            + SLOT_PRODUCTION_COUNT
            + SLOT_FERTILIZER_COUNT
            + SLOT_CAN_COUNT;

    private static final int FERTILIZER_MODIFIER =
            ForestryAPI.activeMode.getIntegerSetting("farms.fertilizer.modifier");

    private final FarmController farmController;

    private final Container resourcesInventory;
    private final Container germlingsInventory;
    private final Container productInventory;
    private final Container fertilizerInventory;

    public InventoryFarm(FarmController farmController) {
        super(SLOT_COUNT, "Items");
        this.farmController = farmController;

        this.resourcesInventory =
                new InventoryMapper(this, SLOT_RESOURCES_1, SLOT_RESOURCES_COUNT);
        this.germlingsInventory =
                new InventoryMapper(this, SLOT_GERMLINGS_1, SLOT_GERMLINGS_COUNT);
        this.productInventory =
                new InventoryMapper(this, SLOT_PRODUCTION_1, SLOT_PRODUCTION_COUNT);
        this.fertilizerInventory =
                new InventoryMapper(this, SLOT_FERTILIZER, SLOT_FERTILIZER_COUNT);
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (SlotUtil.isSlotInRange(slotIndex, SLOT_FERTILIZER, SLOT_FERTILIZER_COUNT)) {
            return acceptsAsFertilizer(itemStack);
        } else if (SlotUtil.isSlotInRange(slotIndex, SLOT_GERMLINGS_1, SLOT_GERMLINGS_COUNT)) {
            return acceptsAsGermling(itemStack);
        } else if (SlotUtil.isSlotInRange(slotIndex, SLOT_RESOURCES_1, SLOT_RESOURCES_COUNT)) {
            return acceptsAsResource(itemStack);
        } else if (SlotUtil.isSlotInRange(slotIndex, SLOT_CAN, SLOT_CAN_COUNT)) {
            FluidStack fluid = FluidUtil.getFluidContained(itemStack).orElse(null);
            return fluid != null && farmController.getTankManager().canFillFluidType(fluid);
        }

        return false;
    }

    @Override
    public boolean canExtractItem(int slotIndex, ItemStack stack, Direction side) {
        return SlotUtil.isSlotInRange(slotIndex, SLOT_PRODUCTION_1, SLOT_PRODUCTION_COUNT);
    }

    @Override
    public boolean hasResources(NonNullList<ItemStack> resources) {
        return InventoryUtil.contains(resourcesInventory, resources);
    }

    @Override
    public void removeResources(NonNullList<ItemStack> resources) {
        InventoryUtil.removeSets(resourcesInventory, 1, resources, null, false, true, false, true);
    }

    @Override
    public boolean acceptsAsGermling(ItemStack itemstack) {
        if (itemstack.isEmpty()) {
            return false;
        }

        for (FarmDirection farmDirection : FarmDirection.values()) {
            IFarmLogic logic = farmController.getFarmLogic(farmDirection);
            if (logic.isAcceptedGermling(itemstack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean acceptsAsResource(ItemStack itemstack) {
        if (itemstack.isEmpty()) {
            return false;
        }

        for (FarmDirection farmDirection : FarmDirection.values()) {
            IFarmLogic logic = farmController.getFarmLogic(farmDirection);
            if (logic.isAcceptedResource(itemstack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean acceptsAsFertilizer(ItemStack itemstack) {
        if (itemstack.isEmpty()) {
            return false;
        }

        return ForestryAPI.farmRegistry.getFertilizeValue(itemstack) > 0;
    }

    @Override
    public Container getProductInventory() {
        return productInventory;
    }

    @Override
    public Container getGermlingsInventory() {
        return germlingsInventory;
    }

    @Override
    public Container getResourcesInventory() {
        return resourcesInventory;
    }

    @Override
    public Container getFertilizerInventory() {
        return fertilizerInventory;
    }

    public void drainCan(TankManager tankManager) {
        FluidHelper.drainContainers(tankManager, this, SLOT_CAN);
    }

    public boolean plantGermling(IFarmable germling, Player player, BlockPos pos) {
        for (int i = 0; i < germlingsInventory.getContainerSize(); i++) {
            ItemStack germlingStack = germlingsInventory.getItem(i);

            if (germlingStack.isEmpty() || !germling.isGermling(germlingStack)) {
                continue;
            }

            if (germling.plantSaplingAt(player, germlingStack, player.level(), pos)) {
                germlingsInventory.removeItem(i, 1);
                return true;
            }
        }

        return false;
    }

    public void addProduce(ItemStack produce) {
        int added = CoreInventoryUtil.addStack(productInventory, produce, true);
        produce.shrink(added);
    }

    public void stowHarvest(Iterable<ItemStack> harvested, Stack<ItemStack> pendingProduce) {
        for (ItemStack harvest : harvested) {
            int added = CoreInventoryUtil.addStack(productInventory, harvest, true);
            harvest.shrink(added);

            if (!harvest.isEmpty()) {
                pendingProduce.push(harvest);
            }
        }
    }

    public boolean tryAddPendingProduce(Stack<ItemStack> pendingProduce) {
        Container productInventory = getProductInventory();

        ItemStack next = pendingProduce.peek();
        boolean added = CoreInventoryUtil.tryAddStack(productInventory, next, true, true);

        if (added) {
            pendingProduce.pop();
        }

        return added;
    }

    @Override
    public int getFertilizerValue() {
        ItemStack fertilizerStack = getItem(SLOT_FERTILIZER);

        if (fertilizerStack.isEmpty()) {
            return 0;
        }

        int fertilizerValue = ForestryAPI.farmRegistry.getFertilizeValue(fertilizerStack);

        if (fertilizerValue > 0) {
            return fertilizerValue * FERTILIZER_MODIFIER;
        }

        return 0;
    }

    @Override
    public boolean useFertilizer() {
        ItemStack fertilizer = getItem(SLOT_FERTILIZER);

        if (acceptsAsFertilizer(fertilizer)) {
            removeItem(SLOT_FERTILIZER, 1);
            return true;
        }

        return false;
    }
}

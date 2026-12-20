
package dragonshoard.arboretum.factory.tiles;

import javax.annotation.Nullable;

import java.io.IOException;
import java.util.Collection;
import java.util.Random;
import java.util.Stack;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.CircuitSocketType;
import dragonshoard.arboretum.api.circuits.ICircuitBoard;
import dragonshoard.arboretum.api.circuits.ICircuitSocketType;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.recipes.ICentrifugeRecipe;
import dragonshoard.arboretum.core.circuits.ISocketable;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.inventory.InventoryAdapter;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.arboretum.factory.gui.ContainerCentrifuge;
import dragonshoard.arboretum.factory.gui.GuiCentrifuge;
import dragonshoard.arboretum.factory.inventory.InventoryCentrifuge;
import dragonshoard.arboretum.factory.recipes.CentrifugeRecipeManager;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.world.IItemStackDisplay;

public class TileCentrifuge extends TilePowered
        implements ISocketable, IItemStackDisplay {

    private static final int TICKS_PER_RECIPE_TIME = 1;
    private static final int ENERGY_PER_WORK_CYCLE = 3200;
    private static final int ENERGY_PER_RECIPE_TIME =
            ENERGY_PER_WORK_CYCLE / 20;

    private final InventoryAdapter sockets =
            new InventoryAdapter(1, "sockets");

    private final ResultContainer craftPreviewInventory =
            new ResultContainer();

    @Nullable
    private ICentrifugeRecipe currentRecipe;

    private final Stack<ItemStack> pendingProducts = new Stack<>();

    public TileCentrifuge(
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

        setInternalInventory(new InventoryCentrifuge(this));
    }

    /* Loading and saving */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        sockets.writeToNBT(tag);

        ListTag pendingTag = new ListTag();

        for (int i = 0; i < pendingProducts.size(); i++) {
            ItemStack stack = pendingProducts.get(i);

            if (!stack.isEmpty()) {
                CompoundTag stackTag = new CompoundTag();
                stackTag.putByte("Slot", (byte) i);
                stack.save(stackTag);
                pendingTag.add(stackTag);
            }
        }

        tag.put("PendingProducts", pendingTag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        pendingProducts.clear();

        ListTag pendingTag =
                tag.getList("PendingProducts", CompoundTag.TAG_COMPOUND);

        for (int i = 0; i < pendingTag.size(); i++) {
            CompoundTag stackTag = pendingTag.getCompound(i);
            pendingProducts.add(ItemStack.of(stackTag));
        }

        sockets.readFromNBT(tag);

        ItemStack chip = sockets.getItem(0);

        if (!chip.isEmpty()) {
            ICircuitBoard chipset =
                    ChipsetManager.circuitRegistry.getCircuitBoard(chip);

            if (chipset != null) {
                chipset.onLoad(this);
            }
        }
    }

    /* GUI synchronization */

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        super.writeGuiData(data);
        sockets.writeData(data);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readGuiData(PacketBufferForestry data) {
        super.readGuiData(data);

        try {
            sockets.readData(data);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read centrifuge socket data", e);
        }
    }

    /* Processing */

    @Override
    protected boolean workCycle() {
        if (tryAddPending()) {
            return true;
        }

        if (!pendingProducts.isEmpty()) {
            craftPreviewInventory.setItem(0, ItemStack.EMPTY);
            return false;
        }

        if (currentRecipe == null || level == null) {
            return false;
        }

        // Generate the products for the completed recipe.
        Collection<ItemStack> products =
                currentRecipe.getProducts(new Random(level.random.nextLong()));

        pendingProducts.addAll(products);

        // Display the processed input in the preview slot.
        ItemStack previewStack =
                getItem(InventoryCentrifuge.SLOT_RESOURCE).copy();

        previewStack.setCount(1);
        craftPreviewInventory.setItem(0, previewStack);

        removeItem(InventoryCentrifuge.SLOT_RESOURCE, 1);

        return true;
    }

    private void checkRecipe() {
        ItemStack resource =
                getItem(InventoryCentrifuge.SLOT_RESOURCE);

        ICentrifugeRecipe matchingRecipe =
                CentrifugeRecipeManager.findMatchingRecipe(resource);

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
    }

    private boolean tryAddPending() {
        if (pendingProducts.isEmpty()) {
            return false;
        }

        ItemStack next = pendingProducts.peek();

        boolean added = CoreInventoryUtil.tryAddStack(
                this,
                next,
                InventoryCentrifuge.SLOT_PRODUCT_1,
                InventoryCentrifuge.SLOT_PRODUCT_COUNT,
                true
        );

        if (added) {
            pendingProducts.pop();

            if (pendingProducts.isEmpty()) {
                craftPreviewInventory.setItem(0, ItemStack.EMPTY);
            }
        }

        getErrorLogic().setCondition(
                !added,
                EnumErrorCode.NO_SPACE_INVENTORY
        );

        return added;
    }

    @Override
    public boolean hasResourcesMin(float percentage) {
        ItemStack resource =
                getItem(InventoryCentrifuge.SLOT_RESOURCE);

        if (resource.isEmpty()) {
            return false;
        }

        return (float) resource.getCount()
                / (float) resource.getMaxStackSize() > percentage;
    }

    @Override
    public boolean hasWork() {
        if (!pendingProducts.isEmpty()) {
            return true;
        }

        checkRecipe();

        boolean hasResource =
                !getItem(InventoryCentrifuge.SLOT_RESOURCE).isEmpty();

        IErrorLogic errorLogic = getErrorLogic();

        errorLogic.setCondition(
                !hasResource,
                EnumErrorCode.NO_RESOURCE
        );

        return hasResource;
    }

    /* Circuit sockets */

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
        if (!stack.isEmpty()
                && !ChipsetManager.circuitRegistry.isChipset(stack)) {
            return;
        }

        // Dispose correctly of the old chipset.
        ItemStack previous = sockets.getItem(slot);

        if (!previous.isEmpty()
                && ChipsetManager.circuitRegistry.isChipset(previous)) {

            ICircuitBoard chipset =
                    ChipsetManager.circuitRegistry.getCircuitBoard(previous);

            if (chipset != null) {
                chipset.onRemoval(this);
            }
        }

        sockets.setItem(slot, stack);

        if (stack.isEmpty()) {
            return;
        }

        ICircuitBoard chipset =
                ChipsetManager.circuitRegistry.getCircuitBoard(stack);

        if (chipset != null) {
            chipset.onInsertion(this);
        }
    }

    @Override
    public ICircuitSocketType getSocketType() {
        return CircuitSocketType.MACHINE;
    }

    /* GUI handlers */

    @Override
    @OnlyIn(Dist.CLIENT)
    public GuiCentrifuge getGui(Player player, int data) {
        return new GuiCentrifuge(
                data,
                player.getInventory(),
                this
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerCentrifuge(
                data,
                player.getInventory(),
                this
        );
    }

    /* Craft preview */

    public ResultContainer getCraftPreviewInventory() {
        return craftPreviewInventory;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleItemStackForDisplay(ItemStack itemStack) {
        craftPreviewInventory.setItem(0, itemStack);
    }
}

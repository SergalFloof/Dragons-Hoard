
package dragonshoard.arboretum.sorting.tiles;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.GeneticCapabilities;
import dragonshoard.arboretum.api.genetics.IFilterData;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.tiles.TileBase;
import dragonshoard.arboretum.core.tiles.TileForestry;
import dragonshoard.arboretum.core.tiles.TileUtil;
import dragonshoard.arboretum.sorting.FilterData;
import dragonshoard.arboretum.sorting.FilterLogic;
import dragonshoard.arboretum.sorting.gui.ContainerGeneticFilter;
import dragonshoard.arboretum.sorting.gui.GuiGeneticFilter;
import dragonshoard.arboretum.sorting.inventory.InventoryFilter;
import dragonshoard.arboretum.sorting.inventory.ItemHandlerFilter;
import dragonshoard.core.inventory.AdjacentInventoryCache;

public class TileGeneticFilter extends TileBase implements IStreamableGui, IFilterContainer {

    private static final int TRANSFER_DELAY = 5;

    private final FilterLogic logic;
    private final AdjacentInventoryCache inventoryCache;

    public TileGeneticFilter(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(type, pos, state);

        this.inventoryCache = new AdjacentInventoryCache(
                this,
                getTileCache()
        );

        this.logic = new FilterLogic(
                this,
                (logic1, server, player) -> {
                    if (player instanceof ServerPlayer serverPlayer) {
                        sendToPlayers(server, serverPlayer);
                    }
                }
        );

        setInternalInventory(new InventoryFilter(this));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Logic", logic.writeToNBT(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        logic.readFromNBT(tag.getCompound("Logic"));
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        logic.writeGuiData(data);
    }

    @Override
    public void readGuiData(PacketBufferForestry data) {
        logic.readGuiData(data);
    }

    private void sendToPlayers(
            ServerLevel server,
            ServerPlayer entityPlayer) {

        for (ServerPlayer player : server.players()) {
            if (player != entityPlayer
                    && player.containerMenu instanceof ContainerGeneticFilter otherMenu
                    && entityPlayer.containerMenu instanceof ContainerGeneticFilter currentMenu
                    && currentMenu.hasSameTile(otherMenu)) {

                otherMenu.setGuiNeedsUpdate(true);
            }
        }
    }

    @Override
    protected void updateServerSide() {
        if (updateOnInterval(TRANSFER_DELAY)) {
            for (Direction facing : Direction.values()) {
                ItemStack stack = getItem(facing.get3DDataValue());

                if (stack.isEmpty()) {
                    continue;
                }

                ItemStack transferredStack = transferItem(stack, facing);
                int remaining = stack.getCount() - transferredStack.getCount();

                if (remaining > 0 && level != null) {
                    ItemStack droppedStack = stack.copy();
                    droppedStack.setCount(remaining);

                    Block.popResource(level, worldPosition, droppedStack);
                }

                setItem(facing.get3DDataValue(), ItemStack.EMPTY);
            }
        }
    }

    public boolean isConnected(Direction facing) {
        return inventoryCache.getAdjacentInventory(facing) != null;
    }

    private ItemStack transferItem(
            ItemStack itemStack,
            Direction facing) {

        IItemHandler itemHandler =
                inventoryCache.getAdjacentInventory(facing);

        if (itemHandler == null) {
            return ItemStack.EMPTY;
        }

        ItemStack simulatedRemainder = ItemHandlerHelper.insertItemStacked(
                itemHandler,
                itemStack.copy(),
                true
        );

        if (simulatedRemainder.getCount() == itemStack.getCount()) {
            return ItemStack.EMPTY;
        }

        ItemStack remainder = ItemHandlerHelper.insertItemStacked(
                itemHandler,
                itemStack.copy(),
                false
        );

        if (remainder.isEmpty()) {
            return itemStack;
        }

        ItemStack transferred = itemStack.copy();
        transferred.setCount(itemStack.getCount() - remainder.getCount());

        return transferred;
    }

    public Collection<Direction> getValidDirections(
            ItemStack itemStack,
            Direction from) {

        ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(itemStack);

        IIndividual individual = null;
        ISpeciesType type = null;

        if (root != null) {
            individual = root.getMember(itemStack);
            type = root.getType(itemStack);
        }

        IFilterData filterData = new FilterData(root, individual, type);
        List<Direction> validDirections = new LinkedList<>();

        for (Direction facing : Direction.values()) {
            if (facing == from) {
                continue;
            }

            if (isValidFacing(facing, itemStack, filterData)) {
                validDirections.add(facing);
            }
        }

        return validDirections;
    }

    private boolean isValidFacing(
            Direction facing,
            ItemStack itemStack,
            IFilterData filterData) {

        return inventoryCache.getAdjacentInventory(facing) != null
                && logic.isValid(facing, itemStack, filterData);
    }

    public IFilterLogic getLogic() {
        return logic;
    }

    @Override
    public Container getBuffer() {
        return this;
    }

    @Override
    public BlockEntity getTileEntity() {
        return this;
    }

    @Nullable
    @Override
    public GuiGeneticFilter getGui(Player player, int data) {
        return new GuiGeneticFilter(this, player.getInventory());
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerGeneticFilter(
                data,
                player.getInventory(),
                this
        );
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            net.minecraftforge.common.capabilities.Capability<T> capability,
            @Nullable Direction facing) {

        if (capability == ForgeCapabilities.ITEM_HANDLER && facing != null) {
            return LazyOptional.of(
                    () -> new ItemHandlerFilter(this, facing)
            ).cast();
        }

        if (capability == GeneticCapabilities.FILTER_LOGIC) {
            return LazyOptional.of(() -> logic).cast();
        }

        return super.getCapability(capability, facing);
    }
}

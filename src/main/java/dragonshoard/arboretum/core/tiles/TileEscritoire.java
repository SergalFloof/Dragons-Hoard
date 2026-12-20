package dragonshoard.arboretum.core.tiles;

import java.io.IOException;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.core.gui.ContainerEscritoire;
import dragonshoard.arboretum.core.gui.GuiEscritoire;
import dragonshoard.arboretum.core.inventory.InventoryEscritoire;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.packets.PacketItemStackDisplay;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.inventory.watchers.ISlotPickupWatcher;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.world.IItemStackDisplay;

public class TileEscritoire extends TileBase
        implements ISlotPickupWatcher, IStreamableGui, IItemStackDisplay {

    private final EscritoireGame game = new EscritoireGame();

    private ItemStack individualOnDisplayClient = ItemStack.EMPTY;

    public TileEscritoire(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
        setInternalInventory(new InventoryEscritoire(this));
    }

    /* Saving and loading */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        game.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        game.readFromNBT(tag);
    }

    /* Game */

    public EscritoireGame getGame() {
        return game;
    }

    public void choose(GameProfile gameProfile, int index) {
        game.choose(index);
        processTurnResult(gameProfile);
    }

    private void processTurnResult(GameProfile gameProfile) {
        if (game.getStatus() != EscritoireGame.Status.SUCCESS) {
            return;
        }

        IIndividual individual = AlleleManager.alleleRegistry.getIndividual(
                getItem(InventoryEscritoire.SLOT_ANALYZE)
        );

        if (individual == null) {
            return;
        }

        IAlleleSpecies species = individual.getGenome().getPrimary();

        for (ItemStack itemStack : species.getResearchBounty(
                level,
                gameProfile,
                individual,
                game.getBountyLevel()
        )) {
        	CoreInventoryUtil.addStack(
                    getInternalInventory(),
                    itemStack,
                    InventoryEscritoire.SLOT_RESULTS_1,
                    InventoryEscritoire.SLOTS_RESULTS_COUNT,
                    true
            );
        }
    }

    private boolean areProbeSlotsFilled() {
        int filledSlots = 0;
        int required = game.getSampleSize(
                InventoryEscritoire.SLOTS_INPUT_COUNT
        );

        for (int i = InventoryEscritoire.SLOT_INPUT_1;
                i < InventoryEscritoire.SLOT_INPUT_1 + required;
                i++) {

            if (!getItem(i).isEmpty()) {
                filledSlots++;
            }
        }

        return filledSlots >= required;
    }

    public void probe() {
        if (level == null || level.isClientSide) {
            return;
        }

        ItemStack analyze = getItem(InventoryEscritoire.SLOT_ANALYZE);

        if (!analyze.isEmpty() && areProbeSlotsFilled()) {
            game.probe(
                    analyze,
                    this,
                    InventoryEscritoire.SLOT_INPUT_1,
                    InventoryEscritoire.SLOTS_INPUT_COUNT
            );
        }
    }

    /* Network */

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        game.writeData(data);
    }

    @Override
    public void readGuiData(PacketBufferForestry data) throws IOException {
        game.readData(data);
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);
        data.writeItem(getIndividualOnDisplay());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readData(PacketBufferForestry data) {
        super.readData(data);
        individualOnDisplayClient = data.readItem();
    }

    /* Slot pickup watcher */

    @Override
    public void onTake(int slotIndex, Player player) {
        if (slotIndex == InventoryEscritoire.SLOT_ANALYZE) {
            game.reset();

            PacketItemStackDisplay packet = new PacketItemStackDisplay(
                    this,
                    getIndividualOnDisplay()
            );

            NetworkUtil.sendNetworkPacket(
                    packet,
                    getBlockPos(),
                    level
            );
        }
    }

    @Override
    public void setItem(int slotIndex, ItemStack itemStack) {
        super.setItem(slotIndex, itemStack);

        if (slotIndex == InventoryEscritoire.SLOT_ANALYZE
                && level != null
                && !level.isClientSide) {

            PacketItemStackDisplay packet = new PacketItemStackDisplay(
                    this,
                    getIndividualOnDisplay()
            );

            NetworkUtil.sendNetworkPacket(
                    packet,
                    getBlockPos(),
                    level
            );
        }
    }

    /* GUI */

    @Override
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        ContainerEscritoire container = new ContainerEscritoire(
                data,
                player,
                this
        );

        return new GuiEscritoire(
                container,
                player.getInventory(),
                Component.translatable(
                        getBlockState().getBlock().getDescriptionId()
                ),
                this
        );
    }

    @Override
    public ContainerEscritoire getContainer(Player player, int data) {
        return new ContainerEscritoire(
                data,
                player,
                this
        );
    }

    /* Item display */

    @Override
    public void handleItemStackForDisplay(ItemStack itemStack) {
        if (!ItemStack.matches(itemStack, individualOnDisplayClient)) {
            individualOnDisplayClient = itemStack.copy();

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

    public ItemStack getIndividualOnDisplay() {
        if (level != null && level.isClientSide) {
            return individualOnDisplayClient;
        }

        return getItem(InventoryEscritoire.SLOT_ANALYZE);
    }
    
    
}
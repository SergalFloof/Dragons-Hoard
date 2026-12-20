package dragonshoard.arboretum.apiculture.gui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.apiculture.entities.EntityMinecartBeeHousingBase;
import dragonshoard.arboretum.core.gui.ContainerAnalyzerProviderHelper;
import dragonshoard.arboretum.core.gui.ContainerEntity;
import dragonshoard.arboretum.core.gui.slots.SlotLockable;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.packets.PacketGuiUpdateEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class ContainerMinecartBeehouse
        extends ContainerEntity<EntityMinecartBeeHousingBase>
        implements IContainerBeeHousing {

    private final ContainerAnalyzerProviderHelper providerHelper;

    public ContainerMinecartBeehouse(
            Inventory playerInventory,
            EntityMinecartBeeHousingBase entity,
            boolean hasFrames
    ) {
        super(null, -1, entity, playerInventory, 8, 108);

        providerHelper = new ContainerAnalyzerProviderHelper(this, playerInventory);
        ContainerBeeHelper.addSlots(this, entity, hasFrames);
        entity.getBeekeepingLogic().clearCachedValues();
    }

    private int beeProgress = -1;

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        int currentBeeProgress = entity.getBeekeepingLogic().getBeeProgressPercent();
        if (this.beeProgress != currentBeeProgress) {
            this.beeProgress = currentBeeProgress;
            IForestryPacketClient packet = new PacketGuiUpdateEntity(entity, entity);
            sendPacketToListeners(packet);
        }
    }

    @Nullable
    public Slot getAnalyzerSlot() {
        return providerHelper.getAnalyzerSlot();
    }

    @Override
    protected void addSlot(
            Inventory playerInventory,
            int slot,
            int x,
            int y
    ) {
        addForestrySlot(new SlotLockable(playerInventory, slot, x, y));
    }

    @Override
    protected void addHotbarSlot(
            Inventory playerInventory,
            int slot,
            int x,
            int y
    ) {
        addForestrySlot(new SlotLockable(playerInventory, slot, x, y));
    }

    @Override
    public void handleSelectionRequest(
            ServerPlayer player,
            int primary,
            int secondary
    ) {
        providerHelper.analyzeSpecimen(secondary);
    }
}

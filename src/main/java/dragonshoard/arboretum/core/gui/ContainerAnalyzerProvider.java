
package dragonshoard.arboretum.core.gui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.slots.SlotLockable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ContainerAnalyzerProvider<T extends BlockEntity>
        extends ContainerTile<T>
        implements IContainerAnalyzerProvider {

    private final ContainerAnalyzerProviderHelper providerHelper;

    public ContainerAnalyzerProvider(
            T tileForestry,
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        this(null, -1, tileForestry, playerInventory, xInv, yInv);
    }

    public ContainerAnalyzerProvider(
            net.minecraft.world.inventory.MenuType<?> menuType,
            int containerId,
            T tileForestry,
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        super(menuType, containerId, tileForestry, playerInventory, xInv, yInv);

        providerHelper =
                new ContainerAnalyzerProviderHelper(this, playerInventory);
    }

    @Nullable
    @Override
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
        addSlot(new SlotLockable(playerInventory, slot, x, y));
    }

    @Override
    protected void addHotbarSlot(
            Inventory playerInventory,
            int slot,
            int x,
            int y
    ) {
        addSlot(new SlotLockable(playerInventory, slot, x, y));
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

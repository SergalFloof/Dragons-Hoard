package dragonshoard.arboretum.sorting.gui;

import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.registration.MenuRegistry;
import dragonshoard.arboretum.sorting.network.packets.PacketGuiFilterUpdate;
import dragonshoard.arboretum.sorting.tiles.IFilterContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ContainerGeneticFilter extends ContainerTile<BlockEntity> {

    private final IFilterContainer container;
    private boolean guiNeedsUpdate = true;

    // Server-side constructor
    public ContainerGeneticFilter(
            int containerId,
            Inventory playerInventory,
            IFilterContainer container
    ) {
        this(
                MenuRegistry.GENETIC_FILTER.get(),
                containerId,
                playerInventory,
                container
        );
    }

    // Client-side constructor
    public ContainerGeneticFilter(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        this(
                MenuRegistry.GENETIC_FILTER.get(),
                containerId,
                playerInventory,
                getFilterContainer(playerInventory, data)
        );
    }

    private ContainerGeneticFilter(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            IFilterContainer container
    ) {
        super(
                menuType,
                containerId,
                container.getTileEntity(),
                playerInventory,
                26,
                140
        );

        this.container = container;

        Container buffer = container.getBuffer();

        if (buffer != null) {
            for (int i = 0; i < 6; i++) {
                addSlot(new SlotFilterFacing(
                        buffer,
                        i,
                        8,
                        18 + i * 18
                ));
            }
        }
    }

    private static IFilterContainer getFilterContainer(
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        BlockPos pos = data.readBlockPos();

        BlockEntity blockEntity =
                playerInventory.player.level().getBlockEntity(pos);

        if (blockEntity instanceof IFilterContainer filterContainer) {
            return filterContainer;
        }

        throw new IllegalStateException(
                "No genetic filter found at " + pos
        );
    }

    public void setGuiNeedsUpdate(boolean guiNeedsUpdate) {
        this.guiNeedsUpdate = guiNeedsUpdate;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        if (guiNeedsUpdate) {
            sendPacketToListeners(new PacketGuiFilterUpdate(container));
            guiNeedsUpdate = false;
        }
    }

    public boolean hasSameTile(ContainerGeneticFilter other) {
        return other != null && tile == other.tile;
    }
}
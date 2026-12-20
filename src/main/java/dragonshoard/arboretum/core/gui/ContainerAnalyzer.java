
package dragonshoard.arboretum.core.gui;

import dragonshoard.arboretum.core.gui.slots.SlotFiltered;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.gui.slots.SlotOutput;
import dragonshoard.arboretum.core.gui.slots.SlotWorking;
import dragonshoard.arboretum.core.inventory.InventoryAnalyzer;
import dragonshoard.arboretum.core.tiles.TileAnalyzer;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ContainerAnalyzer extends ContainerLiquidTanks<TileAnalyzer> {

    public ContainerAnalyzer(
            int containerId,
            Inventory player,
            TileAnalyzer tile
    ) {
        this(
                MenuRegistry.ANALYZER.get(),
                containerId,
                player,
                tile
        );
    }

    public ContainerAnalyzer(
            int containerId,
            Inventory player,
            FriendlyByteBuf data
    ) {
        this(
                MenuRegistry.ANALYZER.get(),
                containerId,
                player,
                getAnalyzer(player, data)
        );
    }

    private ContainerAnalyzer(
            MenuType<?> menuType,
            int containerId,
            Inventory player,
            TileAnalyzer tile
    ) {
        super(menuType, containerId, tile, player, 8, 94);

        // Input buffer
        for (int i = 0; i < 3; i++) {
            for (int k = 0; k < 2; k++) {
                addSlot(new SlotFiltered(
                        tile,
                        InventoryAnalyzer.SLOT_INPUT_1 + i * 2 + k,
                        8 + k * 18,
                        28 + i * 18
                ));
            }
        }

        // Analyze slot
        addSlot(new SlotWorking(
                tile,
                InventoryAnalyzer.SLOT_ANALYZE,
                73,
                59
        ));

        // Can slot
        addSlot(new SlotLiquidIn(
                tile,
                InventoryAnalyzer.SLOT_CAN,
                143,
                24
        ));

        // Output buffer
        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 2; k++) {
                addSlot(new SlotOutput(
                        tile,
                        InventoryAnalyzer.SLOT_OUTPUT_1 + i * 2 + k,
                        134 + k * 18,
                        48 + i * 18
                ));
            }
        }
    }

    public TileAnalyzer getTile() {
        return tile;
    }

    private static TileAnalyzer getAnalyzer(
            Inventory player,
            FriendlyByteBuf data
    ) {
        BlockPos pos = data.readBlockPos();

        if (player.player.level().getBlockEntity(pos)
                instanceof TileAnalyzer tile) {
            return tile;
        }

        throw new IllegalStateException(
                "No analyzer block entity found at " + pos
        );
    }
}

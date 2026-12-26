
package dragonshoard.core.gui;

import dragonshoard.core.tile.TileBC_Neptune;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

public abstract class ContainerBCTile<T extends TileBC_Neptune>
        extends ContainerBC_Neptune {

    public final T tile;

    protected ContainerBCTile(Player player, T tile) {
        super(player);
        this.tile = tile;

        if (tile.getLevel() != null && !tile.getLevel().isClientSide) {
            tile.onPlayerOpen(player);
        }
    }

    protected ContainerBCTile(
            Player player,
            int containerId,
            T tile
    ) {
        this(null, player, containerId, tile);
    }

    protected ContainerBCTile(
            MenuType<?> menuType,
            Player player,
            int containerId,
            T tile
    ) {
        super(menuType, player, containerId);
        this.tile = tile;

        if (tile.getLevel() != null && !tile.getLevel().isClientSide) {
            tile.onPlayerOpen(player);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (tile.getLevel() != null && !tile.getLevel().isClientSide) {
            tile.onPlayerClose(player);
        }
    }

    @Override
    public final boolean stillValid(Player player) {
        return tile.canInteractWith(player);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        tile.sendNetworkGuiTick(player);
    }
}

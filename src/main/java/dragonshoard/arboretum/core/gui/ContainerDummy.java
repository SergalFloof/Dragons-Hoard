
package dragonshoard.arboretum.core.gui;

import net.minecraft.world.entity.player.Player;

public final class ContainerDummy extends ContainerForestry {
    public static final ContainerDummy INSTANCE = new ContainerDummy();

    private ContainerDummy() {
        super(null, -1);
    }

    @Override
    protected boolean canAccess(Player player) {
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}

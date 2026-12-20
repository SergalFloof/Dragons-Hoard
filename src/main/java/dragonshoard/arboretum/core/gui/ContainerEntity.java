package dragonshoard.arboretum.core.gui;

import com.google.common.collect.ImmutableSet;

import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.core.network.packets.PacketErrorUpdateEntity;

import javax.annotation.Nullable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class ContainerEntity<T extends Entity> extends ContainerForestry {
    protected final T entity;

    @Nullable
    private ImmutableSet<IErrorState> previousErrorStates;

    protected ContainerEntity(@Nullable MenuType<?> menuType, int containerId, T entity) {
        super(menuType, containerId);
        this.entity = entity;
    }

    protected ContainerEntity(
            @Nullable MenuType<?> menuType,
            int containerId,
            T entity,
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        this(menuType, containerId, entity);
        addPlayerInventory(playerInventory, xInv, yInv);
    }

    @Override
    protected final boolean canAccess(Player player) {
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return entity.isAlive() && entity.distanceToSqr(player) < 64.0;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        if (entity instanceof IErrorLogicSource errorLogicSource) {
            ImmutableSet<IErrorState> errorStates =
                    errorLogicSource.getErrorLogic().getErrorStates();

            if (previousErrorStates == null
                    || !errorStates.equals(previousErrorStates)) {
                PacketErrorUpdateEntity packet =
                        new PacketErrorUpdateEntity(entity, errorLogicSource);
                sendPacketToListeners(packet);
            }

            previousErrorStates = errorStates;
        }
    }
}

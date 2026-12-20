package dragonshoard.arboretum.core.gui;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.circuits.ISocketable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class ContainerSocketed<T extends BlockEntity & ISocketable>
        extends ContainerTile<T> implements IContainerSocketed {

    private final ContainerSocketedHelper<T> helper;

    protected ContainerSocketed(
            @Nullable MenuType<?> menuType,
            int containerId,
            T tile,
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        super(menuType, containerId, tile, playerInventory, xInv, yInv);
        this.helper = new ContainerSocketedHelper<>(tile);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleChipsetClick(int slot) {
        helper.handleChipsetClick(slot);
    }

    @Override
    public void handleChipsetClickServer(
            int slot,
            ServerPlayer player,
            ItemStack itemStack
    ) {
        helper.handleChipsetClickServer(slot, player, itemStack);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleSolderingIronClick(int slot) {
        helper.handleSolderingIronClick(slot);
    }

    @Override
    public void handleSolderingIronClickServer(
            int slot,
            ServerPlayer player,
            ItemStack itemStack
    ) {
        helper.handleSolderingIronClickServer(slot, player, itemStack);
    }
}

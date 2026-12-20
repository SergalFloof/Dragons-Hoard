package dragonshoard.arboretum.apiculture.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.gui.ContainerAlveary;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class TileAlvearyPlain extends TileAlveary {

    public TileAlvearyPlain(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state) {
        super(tileEntityType, pos, state, BlockAlvearyType.PLAIN);
    }

    @Override
    public boolean allowsAutomation() {
        return true;
    }

    @Override
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        return null;
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerAlveary(0, player.getInventory(), this);
    }

    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data) {
        return new ContainerAlveary(containerId, player.getInventory(), this);
    }
}
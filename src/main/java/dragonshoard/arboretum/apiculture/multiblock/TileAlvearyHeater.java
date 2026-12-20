package dragonshoard.arboretum.apiculture.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class TileAlvearyHeater extends TileAlvearyClimatiser {

    private static final HeaterDefinition DEFINITION = new HeaterDefinition();

    public TileAlvearyHeater(BlockEntityType<?> tileEntityType, BlockPos pos, BlockState state) {
        super(tileEntityType, pos, state, BlockAlvearyType.HEATER, DEFINITION);
    }

    private static class HeaterDefinition implements IClimitiserDefinition {

        @Override
        public float getChangePerTransfer() {
            return 0.01f;
        }

        @Override
        public float getBoundaryUp() {
            return 2.5f;
        }

        @Override
        public float getBoundaryDown() {
            return 0.0f;
        }
    }

    @Override
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        return null;
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return null;
    }
}
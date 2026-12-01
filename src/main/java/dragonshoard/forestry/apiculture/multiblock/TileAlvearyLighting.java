
package dragonshoard.forestry.apiculture.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.DefaultBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.multiblock.IAlvearyComponent;
import dragonshoard.forestry.apiculture.blocks.BlockAlvearyType;

public class TileAlvearyLighting extends TileAlveary
        implements IAlvearyComponent.BeeModifier {

    private static final IBeeModifier BEE_MODIFIER =
            new AlvearyLightingBeeModifier();

    public TileAlvearyLighting(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state) {

        super(tileEntityType, pos, state, BlockAlvearyType.LIGHTING);
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return BEE_MODIFIER;
    }

    private static class AlvearyLightingBeeModifier extends DefaultBeeModifier {

        @Override
        public boolean isSelfLighted() {
            return true;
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

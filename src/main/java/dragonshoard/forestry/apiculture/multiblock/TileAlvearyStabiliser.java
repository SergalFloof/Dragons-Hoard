package dragonshoard.forestry.apiculture.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.DefaultBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.multiblock.IAlvearyComponent;
import dragonshoard.forestry.apiculture.blocks.BlockAlvearyType;

public class TileAlvearyStabiliser extends TileAlveary
        implements IAlvearyComponent.BeeModifier {

    private static final IBeeModifier BEE_MODIFIER =
            new AlvearyStabiliserBeeModifier();

    public TileAlvearyStabiliser(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state) {
        super(tileEntityType, pos, state, BlockAlvearyType.STABILISER);
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return BEE_MODIFIER;
    }

    private static class AlvearyStabiliserBeeModifier extends DefaultBeeModifier {

        @Override
        public float getMutationModifier(
                IBeeGenome genome,
                IBeeGenome mate,
                float currentModifier) {
            return 0.0F;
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
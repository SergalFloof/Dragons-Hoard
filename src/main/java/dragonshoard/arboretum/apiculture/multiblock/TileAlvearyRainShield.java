
package dragonshoard.arboretum.apiculture.multiblock;

import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileAlvearyRainShield extends TileAlveary
        implements IAlvearyComponent.BeeModifier,
                   IAlvearyComponent.BeeListener,
                   IBeeModifier,
                   IBeeListener {

    public TileAlvearyRainShield(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state) {

        super(tileEntityType, pos, state, BlockAlvearyType.RAIN_SHIELD);
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return this;
    }

    @Override
    public IBeeListener getBeeListener() {
        return this;
    }

    @Override
    public float getTerritoryModifier(IBeeGenome genome, float currentModifier) {
        return currentModifier;
    }

    @Override
    public float getMutationModifier(
            IBeeGenome genome, IBeeGenome mate, float currentModifier) {
        return currentModifier;
    }

    @Override
    public float getLifespanModifier(
            IBeeGenome genome, IBeeGenome mate, float currentModifier) {
        return currentModifier;
    }

    @Override
    public float getProductionModifier(IBeeGenome genome, float currentModifier) {
        return currentModifier;
    }

    @Override
    public float getFloweringModifier(IBeeGenome genome, float currentModifier) {
        return currentModifier;
    }

    @Override
    public float getGeneticDecay(IBeeGenome genome, float currentModifier) {
        return currentModifier;
    }

    @Override
    public boolean isSealed() {
        return true;
    }

    @Override
    public boolean isSelfLighted() {
        return false;
    }

    @Override
    public boolean isSunlightSimulated() {
        return false;
    }

    @Override
    public boolean isHellish() {
        return false;
    }

    @Override
    public void wearOutEquipment(int amount) {
    }

    @Override
    public void onQueenDeath() {
    }

    @Override
    public boolean onPollenRetrieved(IIndividual pollen) {
        return false;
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

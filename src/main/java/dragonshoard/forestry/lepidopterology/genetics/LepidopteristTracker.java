
package dragonshoard.forestry.lepidopterology.genetics;

import net.minecraft.world.entity.player.Player;

import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.api.lepidopterology.ILepidopteristTracker;
import dragonshoard.forestry.core.genetics.BreedingTracker;

public class LepidopteristTracker extends BreedingTracker
        implements ILepidopteristTracker {

    /**
     * Required for creation from saved data.
     */
    public LepidopteristTracker(String name) {
        super(name, "NORMAL");
    }

    @Override
    protected IBreedingTracker getBreedingTracker(Player player) {
        return ButterflyManager.butterflyRoot.getBreedingTracker(
                player.level(),
                player.getGameProfile()
        );
    }

    @Override
    protected String speciesRootUID() {
        return ButterflyRoot.UID;
    }

    @Override
    public void registerPickup(IIndividual individual) {
    }

    @Override
    public void registerCatch(IButterfly butterfly) {
        registerSpecies(butterfly.getGenome().getPrimary());
        registerSpecies(butterfly.getGenome().getSecondary());
    }
}

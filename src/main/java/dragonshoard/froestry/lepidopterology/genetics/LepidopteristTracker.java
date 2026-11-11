
package forestry.lepidopterology.genetics;

import net.minecraft.world.entity.player.Player;

import forestry.api.genetics.IBreedingTracker;
import forestry.api.genetics.IIndividual;
import forestry.api.lepidopterology.ButterflyManager;
import forestry.api.lepidopterology.IButterfly;
import forestry.api.lepidopterology.ILepidopteristTracker;
import forestry.core.genetics.BreedingTracker;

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

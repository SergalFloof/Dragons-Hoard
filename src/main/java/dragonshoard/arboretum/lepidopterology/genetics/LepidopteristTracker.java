
package dragonshoard.arboretum.lepidopterology.genetics;

import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.ILepidopteristTracker;
import dragonshoard.arboretum.core.genetics.BreedingTracker;
import net.minecraft.world.entity.player.Player;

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

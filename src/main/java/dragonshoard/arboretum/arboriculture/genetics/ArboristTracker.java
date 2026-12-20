
package dragonshoard.arboretum.arboriculture.genetics;

import dragonshoard.arboretum.api.arboriculture.IArboristTracker;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.arboriculture.ModuleArboriculture;
import dragonshoard.arboretum.core.genetics.BreedingTracker;
import net.minecraft.world.entity.player.Player;

public class ArboristTracker extends BreedingTracker implements IArboristTracker {

    /**
     * Required for creation from saved data.
     */
    public ArboristTracker(String name) {
        super(name, ModuleArboriculture.treekeepingMode);
    }

    @Override
    protected IBreedingTracker getBreedingTracker(Player player) {
        return TreeManager.treeRoot.getBreedingTracker(
                player.level(),
                player.getGameProfile()
        );
    }

    @Override
    protected String speciesRootUID() {
        return TreeRoot.UID;
    }

    @Override
    public void registerPickup(IIndividual individual) {
    }
}

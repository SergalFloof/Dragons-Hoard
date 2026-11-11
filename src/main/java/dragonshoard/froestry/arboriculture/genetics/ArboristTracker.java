
package forestry.arboriculture.genetics;

import net.minecraft.world.entity.player.Player;

import forestry.api.arboriculture.IArboristTracker;
import forestry.api.arboriculture.TreeManager;
import forestry.api.genetics.IBreedingTracker;
import forestry.api.genetics.IIndividual;
import forestry.arboriculture.ModuleArboriculture;
import forestry.core.genetics.BreedingTracker;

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

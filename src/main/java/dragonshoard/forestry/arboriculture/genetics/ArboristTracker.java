
package dragonshoard.forestry.arboriculture.genetics;

import net.minecraft.world.entity.player.Player;

import dragonshoard.forestry.api.arboriculture.IArboristTracker;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.arboriculture.ModuleArboriculture;
import dragonshoard.forestry.core.genetics.BreedingTracker;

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

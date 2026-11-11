
package dragonshoard.forestry.apiculture.genetics;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.IApiaristTracker;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.apiculture.ModuleApiculture;
import dragonshoard.forestry.core.genetics.BreedingTracker;

public class ApiaristTracker extends BreedingTracker implements IApiaristTracker {

    /**
     * Required for creation from saved data.
     */
    public ApiaristTracker(String name) {
        super(name, ModuleApiculture.beekeepingMode);
    }

    private int queensTotal;
    private int dronesTotal;
    private int princessesTotal;

    private static final String QUEENS_TOTAL_KEY = "QueensTotal";
    private static final String PRINCESSES_TOTAL_KEY = "PrincessesTotal";
    private static final String DRONES_TOTAL_KEY = "DronesTotal";

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        queensTotal = tag.getInt(QUEENS_TOTAL_KEY);
        princessesTotal = tag.getInt(PRINCESSES_TOTAL_KEY);
        dronesTotal = tag.getInt(DRONES_TOTAL_KEY);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        super.save(tag);

        tag.putInt(QUEENS_TOTAL_KEY, queensTotal);
        tag.putInt(PRINCESSES_TOTAL_KEY, princessesTotal);
        tag.putInt(DRONES_TOTAL_KEY, dronesTotal);

        return tag;
    }

    @Override
    public void registerPickup(IIndividual individual) {
        ISpeciesRoot speciesRoot = individual.getGenome().getPrimary().getRoot();

        if (!speciesRoot.getUID().equals(speciesRootUID())) {
            return;
        }

        if (!individual.isPureBred(EnumBeeChromosome.SPECIES)) {
            return;
        }

        if (!speciesRoot.getCombinations(
                individual.getGenome().getPrimary()
        ).isEmpty()) {
            return;
        }

        registerSpecies(individual.getGenome().getPrimary());
    }

    @Override
    public void registerQueen(IIndividual bee) {
        queensTotal++;
        setDirty();
    }

    @Override
    public int getQueenCount() {
        return queensTotal;
    }

    @Override
    public void registerPrincess(IIndividual bee) {
        princessesTotal++;
        setDirty();
        registerBirth(bee);
    }

    @Override
    public int getPrincessCount() {
        return princessesTotal;
    }

    @Override
    public void registerDrone(IIndividual bee) {
        dronesTotal++;
        setDirty();
        registerBirth(bee);
    }

    @Override
    public int getDroneCount() {
        return dronesTotal;
    }

    @Override
    protected IBreedingTracker getBreedingTracker(Player player) {
        return BeeManager.beeRoot.getBreedingTracker(
                player.level(),
                player.getGameProfile()
        );
    }

    @Override
    protected String speciesRootUID() {
        return BeeRoot.UID;
    }
}

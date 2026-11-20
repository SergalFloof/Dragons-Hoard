package dragonshoard.forestry.botany.genetics;

import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.genetics.IBotanistTracker;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.genetics.BreedingTracker;

import net.minecraft.world.entity.player.Player;

public class BotanistTracker extends BreedingTracker implements IBotanistTracker {

    public BotanistTracker(String name) {
        super(name, "NORMAL");
    }

    @Override
    public void registerPickup(IIndividual individual) {
    }

    @Override
    protected IBreedingTracker getBreedingTracker(Player player) {
        return BotanyAPI.flowerRoot.getBreedingTracker(
                player.level(),
                player.getGameProfile()
        );
    }

    @Override
    protected String speciesRootUID() {
        return "rootFlowers";
    }
}
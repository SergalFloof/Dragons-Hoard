package dragonshoard.binnie.botany.genetics;

import dragonshoard.binnie.botany.api.BotanyAPI;
import dragonshoard.binnie.botany.api.genetics.IBotanistTracker;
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
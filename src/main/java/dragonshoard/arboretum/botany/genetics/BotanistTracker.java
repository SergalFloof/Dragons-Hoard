package dragonshoard.arboretum.botany.genetics;

import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.genetics.IBotanistTracker;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.core.genetics.BreedingTracker;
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
package dragonshoard.binnie.botany.genetics;

import dragonshoard.binnie.botany.api.BotanyAPI;
import dragonshoard.binnie.botany.api.genetics.IBotanistTracker;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.genetics.BreedingTracker;
import net.minecraft.entity.player.EntityPlayer;

public class BotanistTracker extends BreedingTracker implements IBotanistTracker {
	public BotanistTracker(String s) {
		super(s, "NORMAL");
	}

	@Override
	public void registerPickup(IIndividual individual) {
	}

	@Override
	protected IBreedingTracker getBreedingTracker(EntityPlayer player) {
		return BotanyAPI.flowerRoot.getBreedingTracker(player.world, player.getGameProfile());
	}

	@Override
	protected String speciesRootUID() {
		return "rootFlowers";
	}
}

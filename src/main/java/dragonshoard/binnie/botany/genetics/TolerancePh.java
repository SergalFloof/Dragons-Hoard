package dragonshoard.binnie.botany.genetics;

import dragonshoard.binnie.botany.api.BotanyAPI;
import dragonshoard.binnie.botany.api.gardening.EnumFertiliserType;
import dragonshoard.binnie.botany.api.gardening.IGardeningManager;
import dragonshoard.binnie.genetics.api.acclimatiser.IToleranceType;
import net.minecraft.world.item.ItemStack;

public class TolerancePh implements IToleranceType {
	@Override
	public float getEffect(ItemStack stack) {
		IGardeningManager gardening = BotanyAPI.gardening;
		if (gardening.isFertiliser(EnumFertiliserType.ACID, stack)) {
			return -0.5f * gardening.getFertiliserStrength(stack);
		}
		if (gardening.isFertiliser(EnumFertiliserType.ALKALINE, stack)) {
			return 0.5f * gardening.getFertiliserStrength(stack);
		}
		return 0;
	}
}

package dragonshoard.arboretum.botany.genetics;


import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.gardening.EnumFertiliserType;
import dragonshoard.arboretum.api.botany.gardening.IGardeningManager;
import dragonshoard.arboretum.api.genetics.acclimatiser.IToleranceType;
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

package dragonshoard.arboretum.farming.logic;



import dragonshoard.arboretum.api.farming.IFarmProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FarmLogicReeds extends FarmLogicSoil {
	public FarmLogicReeds(IFarmProperties properties, boolean isManual) {
		super(properties, isManual);
	}

	@Override
	public ItemStack getIconItemStack() {
		return new ItemStack(Items.SUGAR_CANE);
	}

	@Override
	public String getUnlocalizedName() {
		return "for.farm.reed";
	}

	@Override
	public int getFertilizerConsumption() {
		return 10;
	}

	@Override
	public int getWaterConsumption(float hydrationModifier) {
		return (int) (20 * hydrationModifier);
	}

	@Override
	public boolean isAcceptedResource(ItemStack itemStack) {
		if (isManual) {
			return false;
		}

		return super.isAcceptedResource(itemStack);

	}

	@Override
	public boolean isAcceptedGermling(ItemStack itemstack) {
		if (isManual) {
			return false;
		}

		return itemstack.getItem() == Items.SUGAR_CANE;
	}

	@Override
	public boolean isAcceptedWindfall(ItemStack stack) {
		return false;
	}

}

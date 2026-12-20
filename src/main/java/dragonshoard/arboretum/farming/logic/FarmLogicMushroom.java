package dragonshoard.arboretum.farming.logic;



import dragonshoard.arboretum.api.farming.IFarmProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class FarmLogicMushroom extends FarmLogicArboreal {

	public FarmLogicMushroom(IFarmProperties properties, boolean isManual) {
		super(properties, isManual);
	}

	@Override
	public String getUnlocalizedName() {
		return "for.farm.shroom";
	}

	@Override
	public ItemStack getIconItemStack() {
		return new ItemStack(Blocks.RED_MUSHROOM);
	}

	@Override
	public int getFertilizerConsumption() {
		return 20;
	}

	@Override
	public int getWaterConsumption(float hydrationModifier) {
		return (int) (80 * hydrationModifier);
	}

}

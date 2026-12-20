package dragonshoard.arboretum.farming.logic;



import dragonshoard.arboretum.api.farming.IFarmProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public abstract class FarmLogicSoil extends FarmLogic {

	public FarmLogicSoil(IFarmProperties properties, boolean isManual) {
		super(properties, isManual);
	}

	protected boolean isAcceptedSoil(BlockState blockState) {
		return properties.isAcceptedSoil(blockState);
	}

	@Override
	public boolean isAcceptedResource(ItemStack itemStack) {
		return properties.isAcceptedResource(itemStack);
	}

}

package dragonshoard.arboretum.farming.logic;

import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.ISimpleFarmLogic;
import net.minecraft.world.item.ItemStack;

public class FarmLogicSimple extends FarmLogicCrops {

	private final ISimpleFarmLogic simpleLogic;

	public FarmLogicSimple(IFarmProperties instance, boolean isManual, ISimpleFarmLogic simpleLogic) {
		super(instance, isManual);
		this.simpleLogic = simpleLogic;
	}

	@Override
	public String getName() {
		return simpleLogic.getName();
	}

	@Override
	public ItemStack getIconItemStack() {
		return simpleLogic.getIconItemStack();
	}

}

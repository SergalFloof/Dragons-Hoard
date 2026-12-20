package dragonshoard.arboretum.farming.logic;

import java.util.Collection;
import java.util.Collections;

import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.api.farming.ISoil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class FakeFarmProperties implements IFarmProperties {
	private final IFarmLogic logic;

	public FakeFarmProperties(IFarmLogic logic) {
		this.logic = logic;
	}

	@Override
	public void registerFarmables(String identifier) {
	}

	@Override
	public void registerSoil(ItemStack resource, BlockState soilState, boolean hasMetaData) {
	}

	@Override
	public void addGermlings(ItemStack... germlings) {

	}

	@Override
	public void addGermlings(Collection<ItemStack> germlings) {

	}

	@Override
	public void addProducts(Collection<ItemStack> products) {

	}

	@Override
	public void addProducts(ItemStack... products) {

	}

	@Override
	public boolean isAcceptedSoil(BlockState blockState) {
		return false;
	}

	@Override
	public boolean isAcceptedResource(ItemStack itemStack) {
		return false;
	}

	@Override
	public Collection<ISoil> getSoils() {
		return Collections.emptySet();
	}

	@Override
	public Collection<IFarmable> getFarmables() {
		return Collections.emptySet();
	}

	@Override
	public Collection<IFarmableInfo> getFarmableInfo() {
		return Collections.emptySet();
	}

	@Override
	public IFarmLogic getLogic(boolean manuel) {
		return logic;
	}
}

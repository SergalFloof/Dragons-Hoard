package dragonshoard.arboretum.farming.logic;



import dragonshoard.arboretum.api.farming.ISoil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

class Soil implements ISoil {
	private final ItemStack resource;
	private final BlockState soilState;
	private final boolean hasMetaData;

	public Soil(ItemStack resource, BlockState soilState, boolean hasMetaData) {
		this.resource = resource;
		this.soilState = soilState;
		this.hasMetaData = hasMetaData;
	}

	public ItemStack getResource() {
		return resource;
	}

	public BlockState getSoilState() {
		return soilState;
	}

	public boolean hasMetaData() {
		return this.hasMetaData;
	}
}
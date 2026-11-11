package dragonshoard.forestry.apiculture.worldgen;



import dragonshoard.forestry.api.apiculture.hives.IHiveGen;
import dragonshoard.forestry.api.apiculture.hives.IHiveGenHelper;
import net.minecraft.world.level.block.Block;

public class HiveGenHelper implements IHiveGenHelper {

	private static final IHiveGen treeGen = new HiveGenTree();

	@Override
	public IHiveGen ground(Block... validGroundBlocks) {
		return new HiveGenGround(validGroundBlocks);
	}

	@Override
	public IHiveGen tree() {
		return treeGen;
	}
}

package forestry.arboriculture.worldgen;

import forestry.api.world.ITreeGenData;

public abstract class WorldGenTreeVanilla extends WorldGenTree {
	protected WorldGenTreeVanilla(ITreeGenData tree) {
		super(tree, 5, 2);
	}
}

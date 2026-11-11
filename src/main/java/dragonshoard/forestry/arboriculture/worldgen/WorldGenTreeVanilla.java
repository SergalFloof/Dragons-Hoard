package dragonshoard.forestry.arboriculture.worldgen;

import dragonshoard.forestry.api.world.ITreeGenData;

public abstract class WorldGenTreeVanilla extends WorldGenTree {
	protected WorldGenTreeVanilla(ITreeGenData tree) {
		super(tree, 5, 2);
	}
}

package dragonshoard.arboretum.arboriculture.worldgen;

import dragonshoard.arboretum.api.world.ITreeGenData;

public abstract class WorldGenTreeVanilla extends WorldGenTree {
	protected WorldGenTreeVanilla(ITreeGenData tree) {
		super(tree, 5, 2);
	}
}

package dragonshoard.arboretum.arboriculture.blocks;

import com.google.common.base.Predicate;

import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;

import javax.annotation.Nullable;

public class TreeTypePredicate implements Predicate<TreeDefinition> {
	private final int minMeta;
	private final int maxMeta;

	public TreeTypePredicate(int blockNumber, int variantsPerBlock) {
		this.minMeta = blockNumber * variantsPerBlock;
		this.maxMeta = minMeta + variantsPerBlock - 1;
	}

	@Override
	public boolean apply(@Nullable TreeDefinition treeDefinition) {
		return treeDefinition != null && treeDefinition.getMetadata() >= minMeta && treeDefinition.getMetadata() <= maxMeta;
	}
}

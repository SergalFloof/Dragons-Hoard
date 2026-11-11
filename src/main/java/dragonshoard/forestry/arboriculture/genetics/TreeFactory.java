package dragonshoard.forestry.arboriculture.genetics;

import java.awt.Color;

import dragonshoard.forestry.api.arboriculture.EnumLeafType;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpeciesBuilder;
import dragonshoard.forestry.api.arboriculture.IGermlingModelProvider;
import dragonshoard.forestry.api.arboriculture.ILeafProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITreeFactory;
import dragonshoard.forestry.api.arboriculture.ITreeGenerator;
import dragonshoard.forestry.api.arboriculture.IWoodProvider;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleTreeSpecies;
import dragonshoard.forestry.arboriculture.models.SpriteProviderLeaves;

public class TreeFactory implements ITreeFactory {
	@Override
	@Deprecated
	public IAlleleTreeSpeciesBuilder createSpecies(String uid, String unlocalizedName, String authority, String unlocalizedDescription, boolean dominant, IClassification branch, String binomial, String modID, ILeafSpriteProvider leafSpriteProvider, IGermlingModelProvider germlingModelProvider, IWoodProvider woodProvider, ITreeGenerator generator) {
		return new AlleleTreeSpecies(uid, unlocalizedName, authority, unlocalizedDescription, dominant, branch, binomial, modID, leafSpriteProvider, germlingModelProvider, woodProvider, generator, null);
	}

	@Override
	public IAlleleTreeSpeciesBuilder createSpecies(String uid, String unlocalizedName, String authority, String unlocalizedDescription, boolean dominant, IClassification branch, String binomial, String modID, ILeafSpriteProvider leafSpriteProvider, IGermlingModelProvider germlingModelProvider, IWoodProvider woodProvider, ITreeGenerator generator, ILeafProvider leafProvider) {
		return new AlleleTreeSpecies(uid, unlocalizedName, authority, unlocalizedDescription, dominant, branch, binomial, modID, leafSpriteProvider, germlingModelProvider, woodProvider, generator, leafProvider);
	}

	@Override
	public ILeafSpriteProvider getLeafIconProvider(EnumLeafType enumLeafType, Color color, Color colorPollinated) {
		return new SpriteProviderLeaves(enumLeafType, color, colorPollinated);
	}
}

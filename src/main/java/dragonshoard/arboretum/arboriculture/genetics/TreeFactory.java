package dragonshoard.arboretum.arboriculture.genetics;

import java.awt.Color;

import dragonshoard.arboretum.api.arboriculture.EnumLeafType;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpeciesBuilder;
import dragonshoard.arboretum.api.arboriculture.IGermlingModelProvider;
import dragonshoard.arboretum.api.arboriculture.ILeafProvider;
import dragonshoard.arboretum.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.arboretum.api.arboriculture.ITreeFactory;
import dragonshoard.arboretum.api.arboriculture.ITreeGenerator;
import dragonshoard.arboretum.api.arboriculture.IWoodProvider;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.arboriculture.genetics.alleles.AlleleTreeSpecies;
import dragonshoard.arboretum.arboriculture.models.SpriteProviderLeaves;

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

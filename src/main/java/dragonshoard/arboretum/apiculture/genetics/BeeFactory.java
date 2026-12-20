package dragonshoard.arboretum.apiculture.genetics;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpeciesBuilder;
import dragonshoard.arboretum.api.apiculture.IBeeFactory;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.apiculture.genetics.alleles.AlleleBeeSpecies;

public class BeeFactory implements IBeeFactory {

	@Override
	public IAlleleBeeSpeciesBuilder createSpecies(
		String modId,
		String uid,
		boolean dominant,
		String authority,
		String unlocalizedName,
		String unlocalizedDescription,
		IClassification branch,
		String binomial,
		int primaryColor,
		int secondaryColor) {
		Preconditions.checkNotNull(uid);
		Preconditions.checkNotNull(authority);
		Preconditions.checkNotNull(unlocalizedName);
		Preconditions.checkNotNull(unlocalizedDescription);
		Preconditions.checkNotNull(branch);

		return new AlleleBeeSpecies(modId, uid, unlocalizedName, authority, unlocalizedDescription, dominant, branch, binomial, primaryColor, secondaryColor);
	}

	@Override
	public IClassification createBranch(String uid, String scientific) {
		return new BranchBees(uid, scientific);
	}

	@Override
	@Deprecated
	public IAlleleBeeSpeciesBuilder createSpecies(String uid, boolean dominant, String authority, String unlocalizedName, String unlocalizedDescription, IClassification branch, String binomial, int primaryColor, int secondaryColor) {
		return createSpecies("forestry", uid, dominant, authority, unlocalizedName, unlocalizedDescription, branch, binomial, primaryColor, secondaryColor);
	}
}

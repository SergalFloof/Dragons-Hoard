package dragonshoard.forestry.lepidopterology.genetics;

import java.util.Locale;

import dragonshoard.forestry.core.genetics.Branch;

public class BranchButterflies extends Branch {
	public BranchButterflies(String scientific) {
		super("moth." + scientific.toLowerCase(Locale.ENGLISH), scientific);
	}
}

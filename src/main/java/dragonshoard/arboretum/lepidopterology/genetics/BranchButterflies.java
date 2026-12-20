package dragonshoard.arboretum.lepidopterology.genetics;

import java.util.Locale;

import dragonshoard.arboretum.core.genetics.Branch;

public class BranchButterflies extends Branch {
	public BranchButterflies(String scientific) {
		super("moth." + scientific.toLowerCase(Locale.ENGLISH), scientific);
	}
}

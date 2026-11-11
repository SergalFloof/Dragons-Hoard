package dragonshoard.forestry.core.genetics.alleles;

import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.core.utils.Translator;

public abstract class Allele implements IAllele {
	private final String modId;
	private final String uid;
	private final boolean isDominant;
	private final String unlocalizedName;

	protected Allele(String modId, String uid, String unlocalizedName, boolean isDominant) {
		this.modId = modId;
		this.uid = uid;
		this.isDominant = isDominant;
		this.unlocalizedName = unlocalizedName;
	}

	@Override
	public String getUID() {
		return uid;
	}

	@Override
	public String getModID() {
		return modId;
	}

	@Override
	public boolean isDominant() {
		return isDominant;
	}

	@Override
	@Deprecated
	public String getName() {
		return Translator.translateToLocal(getUnlocalizedName());
	}

	@Override
	public String getAlleleName() {
		return Translator.translateToLocal(getUnlocalizedName());
	}

	@Override
	public String getUnlocalizedName() {
		return unlocalizedName;
	}

	@Override
	public String toString() {
		return uid;
	}
}

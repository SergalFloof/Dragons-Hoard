package dragonshoard.arboretum.arboriculture.genetics.alleles;

public class AlleleLeafEffectNone extends AlleleLeafEffect {
	public AlleleLeafEffectNone() {
		super("none", true);
	}

	@Override
	public String getUnlocalizedName() {
		return "for.arboriculture.effect.none";
	}
}

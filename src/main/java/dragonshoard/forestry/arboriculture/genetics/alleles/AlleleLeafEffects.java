package dragonshoard.forestry.arboriculture.genetics.alleles;

import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.core.genetics.alleles.Allele;

public class AlleleLeafEffects {
	public static final Allele leavesNone = new AlleleLeafEffectNone();

	public static void registerAlleles() {
		AlleleManager.alleleRegistry.registerAllele(leavesNone, EnumTreeChromosome.EFFECT);
	}
}

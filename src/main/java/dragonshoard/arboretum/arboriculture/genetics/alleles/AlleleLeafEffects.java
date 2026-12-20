package dragonshoard.arboretum.arboriculture.genetics.alleles;

import dragonshoard.arboretum.api.arboriculture.EnumTreeChromosome;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.core.genetics.alleles.Allele;

public class AlleleLeafEffects {
	public static final Allele leavesNone = new AlleleLeafEffectNone();

	public static void registerAlleles() {
		AlleleManager.alleleRegistry.registerAllele(leavesNone, EnumTreeChromosome.EFFECT);
	}
}

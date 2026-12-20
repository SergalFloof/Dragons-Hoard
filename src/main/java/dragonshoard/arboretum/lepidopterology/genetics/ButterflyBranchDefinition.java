package dragonshoard.arboretum.lepidopterology.genetics;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleRegistry;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.core.genetics.IBranchDefinition;
import dragonshoard.arboretum.core.genetics.alleles.AlleleHelper;
import dragonshoard.arboretum.core.genetics.alleles.EnumAllele;
import dragonshoard.arboretum.lepidopterology.genetics.alleles.ButterflyAlleles;

import java.util.Arrays;

public enum ButterflyBranchDefinition implements IBranchDefinition {
	Anthocharis,
	Attacus,
	Bassarona,
	Batesia,
	Bombyx,
	Celastrina,
	Cethosia,
	Chiasmia,
	Colias,
	Danaus,
	Gonepteryx,
	Greta,
	Heliconius,
	Morpho,
	Myscelia,
	Opisthograptis,
	Papilio,
	Parantica,
	Pararge,
	Pieris,
	Polygonia,
	Pontia,
	Protographium,
	Siproeta,
	Speyeria,
    Aphantopus,
    Aglais,
    Apatura,
    Atrophaneura,
    Boloria,
    Coenonympha,
    Erebia,
    Euphydryas,
    Inachis,
    Issoria,
    Lasiommata,
    Limenitis,
    Maniola,
    Melanargia,
    Pyronia,
    Teinopalpus,
    Troides,
    Vanessa;

	@Nullable
	private static IAllele[] defaultTemplate;

	private final IClassification branch;

	ButterflyBranchDefinition() {
		branch = new BranchButterflies(name());
	}

	@Override
	public IAllele[] getTemplate() {
		if (defaultTemplate == null) {
			defaultTemplate = new IAllele[EnumButterflyChromosome.values().length];
			AlleleHelper alleleHelper = AlleleHelper.getInstance();
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.SIZE, EnumAllele.Size.SMALL);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.SPEED, EnumAllele.Speed.SLOWEST);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.LIFESPAN, EnumAllele.Lifespan.SHORTER);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.METABOLISM, 3);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.FERTILITY, 3);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.TEMPERATURE_TOLERANCE, EnumAllele.Tolerance.NONE);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.HUMIDITY_TOLERANCE, EnumAllele.Tolerance.NONE);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.NOCTURNAL, false);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.TOLERANT_FLYER, false);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.FIRE_RESIST, false);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.FLOWER_PROVIDER, EnumAllele.Flowers.VANILLA);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.EFFECT, ButterflyAlleles.butterflyNone);
			alleleHelper.set(defaultTemplate, EnumButterflyChromosome.COCOON, ButterflyAlleles.cocoonDefault);
		}
		return Arrays.copyOf(defaultTemplate, defaultTemplate.length);
	}

	@Override
	public IClassification getBranch() {
		return branch;
	}

	public static void createAlleles() {
		IAlleleRegistry alleleRegistry = AlleleManager.alleleRegistry;

		alleleRegistry.getClassification("class.insecta").addMemberGroup(
			alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.ORDER, "lepidoptera", "Lepidoptera",
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "geometridae", "Geometridae",
					Opisthograptis.getBranch(),
					Chiasmia.getBranch()
				),
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "saturniidae", "Saturniidae",
					Attacus.getBranch()
				),
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "pieridae", "Pieridae",
					Pieris.getBranch(),
					Gonepteryx.getBranch(),
					Anthocharis.getBranch(),
					Colias.getBranch(),
					Pontia.getBranch(),
					Celastrina.getBranch()
				),
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "nymphalidae", "Nymphalidae",
					Pararge.getBranch(),
					Polygonia.getBranch(),
					Morpho.getBranch(),
					Greta.getBranch(),
					Batesia.getBranch(),
					Myscelia.getBranch(),
					Danaus.getBranch(),
					Bassarona.getBranch(),
					Parantica.getBranch(),
					Heliconius.getBranch(),
					Siproeta.getBranch(),
					Cethosia.getBranch(),
					Speyeria.getBranch(),
                    Aphantopus.getBranch(),
                    Aglais.getBranch(),
                    Apatura.getBranch(),
                    Boloria.getBranch(),
                    Coenonympha.getBranch(),
                    Erebia.getBranch(),
                    Euphydryas.getBranch(),
                    Inachis.getBranch(),
                    Issoria.getBranch(),
                    Lasiommata.getBranch(),
                    Limenitis.getBranch(),
                    Maniola.getBranch(),
                    Melanargia.getBranch(),
                    Pyronia.getBranch(),
                    Vanessa.getBranch()
				),
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "lycaenidae", "Lycaenidae"),
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "papilionidae", "Papilionidae",
					Papilio.getBranch(),
					Protographium.getBranch(),
                    Atrophaneura.getBranch(),
                    Teinopalpus.getBranch(),
                    Troides.getBranch()
				),
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "notchidae", "Notchidae"),
				alleleRegistry.createAndRegisterClassification(IClassification.EnumClassLevel.FAMILY, "bombycidae", "Bombycidae",
					Bombyx.getBranch()
				)
			)
		);
	}
}

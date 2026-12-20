package dragonshoard.arboretum.arboriculture.genetics;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Locale;

import org.apache.commons.lang3.text.WordUtils;

import dragonshoard.arboretum.api.arboriculture.EnumTreeChromosome;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleRegistry;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.genetics.IClassification.EnumClassLevel;
import dragonshoard.arboretum.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.arboretum.arboriculture.genetics.alleles.AlleleLeafEffects;
import dragonshoard.arboretum.core.genetics.IBranchDefinition;
import dragonshoard.arboretum.core.genetics.alleles.AlleleHelper;
import dragonshoard.arboretum.core.genetics.alleles.EnumAllele;

public enum TreeBranchDefinition implements IBranchDefinition {
	ACACIA,
	ACER,
	ADANSONIA,
	ASTRONIUM,
	BETULA,
	CASTANEA,
	CEIBA,
	CHLOROCARDIUM,
	CITRUS,
	DALBERGIA,
	EBONY("Diospyros"),
	JUGLANS,
	LARIX,
	MAHOGANY("Shorea"),
	MILLETTIA,
	OCHROMA,
	PHOENIX,
	PICEA,
	PINUS,
	POPULUS,
	PRUNUS,
	PTEROCARPUS,
	QUERCUS,
	SALIX,
	SEQUOIA,
	SEQUOIADENDRON,
	TABEBUIA,
	TALIPARITI,
	TECTONA,
	TILIA,

	// unclassified
	CARICA,
	TROPICAL(""),
	;

	private final IClassification branch;

	TreeBranchDefinition() {
		String name = this.name().toLowerCase(Locale.ENGLISH);
		String scientific = WordUtils.capitalize(name);
		branch = new BranchTrees(name, scientific);
	}

	TreeBranchDefinition(String scientific) {
		String name = this.name().toLowerCase(Locale.ENGLISH);
		branch = new BranchTrees(name, scientific);
	}

	@Nullable
	private static IAllele[] defaultTemplate;

	@Override
	public IAllele[] getTemplate() {
		if (defaultTemplate == null) {
			defaultTemplate = new IAllele[EnumTreeChromosome.values().length];

			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.FRUITS, AlleleFruits.fruitNone);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.HEIGHT, EnumAllele.Height.SMALL);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.FERTILITY, EnumAllele.Saplings.LOWER);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.YIELD, EnumAllele.Yield.LOWEST);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.SAPPINESS, EnumAllele.Sappiness.LOWEST);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.EFFECT, AlleleLeafEffects.leavesNone);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.MATURATION, EnumAllele.Maturation.AVERAGE);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.GIRTH, 1);
			AlleleHelper.getInstance().set(defaultTemplate, EnumTreeChromosome.FIREPROOF, EnumAllele.Fireproof.FALSE);
		}
		return Arrays.copyOf(defaultTemplate, defaultTemplate.length);
	}

	@Override
	public IClassification getBranch() {
		return branch;
	}

	public static void registerAlleles() {

		IAlleleRegistry alleleRegistry = AlleleManager.alleleRegistry;

		IClassification plantae = alleleRegistry.getClassification("kingdom.plantae");

		plantae.addMemberGroup(
			alleleRegistry.createAndRegisterClassification(EnumClassLevel.DIVISION, "angiosperms", "Angiosperms",
				alleleRegistry.createAndRegisterClassification(EnumClassLevel.CLASS, "asterids", "Asterids",
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "ericales", "Ericales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "ebenaceae", "Ebenaceae",
							EBONY.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "fabaceae", "Fabaceae",
							ACACIA.getBranch(),
							DALBERGIA.getBranch(),
							MILLETTIA.getBranch(),
							PTEROCARPUS.getBranch()
						)
					),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "lamiales", "Lamiales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "bignoniaceae", "Bignoniaceae",
							TABEBUIA.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "lamiaceae", "Lamiaceae",
							TECTONA.getBranch()
						)
					)
				),
				alleleRegistry.createAndRegisterClassification(EnumClassLevel.CLASS, "commelinids", "Commelinids",
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "arecales", "Arecales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "arecaceae", "Arecaceae",
							PHOENIX.getBranch()
						)
					)
				),
				alleleRegistry.createAndRegisterClassification(EnumClassLevel.CLASS, "rosids", "Rosids",
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "brassicales", "Brassicales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "caricaceae", "Caricaceae")
					),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "fabales", "Fabales"),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "fagales", "Fagales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "betulaceae", "Betulaceae",
							BETULA.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "fagaceae", "Fagaceae",
							CASTANEA.getBranch(),
							QUERCUS.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "juglandaceae", "Juglandaceae",
							JUGLANS.getBranch()
						)
					),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "rosales", "Rosales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "rosaceae", "Rosaceae",
							PRUNUS.getBranch()
						)
					),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "malvales", "Malvales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "dipterocarpaceae", "Dipterocarpaceae",
							MAHOGANY.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "malvaceae", "Malvaceae",
							ADANSONIA.getBranch(),
							CEIBA.getBranch(),
							OCHROMA.getBranch(),
							TALIPARITI.getBranch(),
							TILIA.getBranch()
						)
					),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "laurales", "Laurales"),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "malpighiales", "Malpighiales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "salicaceae", "Salicaceae",
							CHLOROCARDIUM.getBranch(),
							POPULUS.getBranch(),
							SALIX.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "lauraceae", "Lauraceae")
					),
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "sapindales", "Sapindales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "rutaceae", "Rutaceae",
							CITRUS.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "sapindaceae", "Sapindaceae",
							ACER.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "anacardiaceae", "Anacardiaceae",
							ASTRONIUM.getBranch()
						)
					)
				)
			)
		);

		plantae.addMemberGroup(
			alleleRegistry.createAndRegisterClassification(EnumClassLevel.DIVISION, "pinophyta", "Pinophyta",
				alleleRegistry.createAndRegisterClassification(EnumClassLevel.CLASS, "pinopsida", "Pinopsida",
					alleleRegistry.createAndRegisterClassification(EnumClassLevel.ORDER, "pinales", "Pinales",
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "pinaceae", "Pinaceae",
							PICEA.getBranch(),
							PINUS.getBranch(),
							LARIX.getBranch()
						),
						alleleRegistry.createAndRegisterClassification(EnumClassLevel.FAMILY, "cupressaceae", "Cupressaceae",
							SEQUOIA.getBranch(),
							SEQUOIADENDRON.getBranch()
						)
					)
				),
				alleleRegistry.createAndRegisterClassification(EnumClassLevel.CLASS, "magnoliopsida", "Magnoliopsida")
			)
		);

		plantae.addMemberGroup(
			alleleRegistry.createAndRegisterClassification(EnumClassLevel.DIVISION, "magnoliophyta", "Magnoliophyta")
		);
	}
}

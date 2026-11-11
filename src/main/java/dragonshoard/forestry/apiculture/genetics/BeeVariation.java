package dragonshoard.forestry.apiculture.genetics;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.core.genetics.alleles.AlleleHelper;

public abstract class BeeVariation implements IBeeDefinition {

	private final IAllele[] template;
	private final IBeeGenome genome;

	protected BeeVariation(IBeeDefinition bee) {
		template = bee.getTemplate();
		initializeTemplate(template);
		genome = BeeManager.beeRoot.templateAsGenome(template);
	}

	protected abstract void initializeTemplate(IAllele[] template);

	@Override
	public IAllele[] getTemplate() {
		return template;
	}

	@Override
	public IBeeGenome getGenome() {
		return genome;
	}

	@Override
	public IBee getIndividual() {
		return new Bee(genome);
	}

	@Override
	public final ItemStack getMemberStack(EnumBeeType beeType) {
		IBee bee = getIndividual();
		return BeeManager.beeRoot.getMemberStack(bee, beeType);
	}

	public static class RainResist extends BeeVariation {
		public RainResist(IBeeDefinition bee) {
			super(bee);
		}

		@Override
		protected void initializeTemplate(IAllele[] template) {
			AlleleHelper.getInstance().set(template, EnumBeeChromosome.TOLERATES_RAIN, true);
		}
	}
}

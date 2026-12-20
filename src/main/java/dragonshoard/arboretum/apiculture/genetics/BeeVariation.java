package dragonshoard.arboretum.apiculture.genetics;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeChromosome;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.core.genetics.alleles.AlleleHelper;
import net.minecraft.world.item.ItemStack;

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

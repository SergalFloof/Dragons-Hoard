
package dragonshoard.forestry.lepidopterology;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.IFilterData;
import dragonshoard.forestry.api.genetics.IFilterRule;
import dragonshoard.forestry.api.genetics.IFilterRuleType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.sorting.DefaultFilterRuleType;

public enum LepidopterologyFilterRule implements IFilterRule {

    PURE_BREED(DefaultFilterRuleType.PURE_BREED) {
        @Override
        protected boolean isValid(IButterfly butterfly) {
            return butterfly.isPureBred(EnumButterflyChromosome.SPECIES);
        }
    },

    NOCTURNAL(DefaultFilterRuleType.NOCTURNAL) {
        @Override
        protected boolean isValid(IButterfly butterfly) {
            return butterfly.getGenome().getNocturnal();
        }
    },

    PURE_NOCTURNAL(DefaultFilterRuleType.PURE_NOCTURNAL) {
        @Override
        protected boolean isValid(IButterfly butterfly) {
            return butterfly.getGenome().getNocturnal()
                    && butterfly.isPureBred(EnumButterflyChromosome.NOCTURNAL);
        }
    },

    FLYER(DefaultFilterRuleType.FLYER) {
        @Override
        protected boolean isValid(IButterfly butterfly) {
            return butterfly.getGenome().getTolerantFlyer();
        }
    },

    PURE_FLYER(DefaultFilterRuleType.PURE_FLYER) {
        @Override
        protected boolean isValid(IButterfly butterfly) {
            return butterfly.getGenome().getTolerantFlyer()
                    && butterfly.isPureBred(EnumButterflyChromosome.TOLERANT_FLYER);
        }
    };

    LepidopterologyFilterRule(IFilterRuleType rule) {
        rule.addLogic(this);
    }

    public static void init() {
    }

    @Override
    public boolean isValid(ItemStack itemStack, IFilterData data) {
        if (!data.isPresent()) {
            return false;
        }

        IIndividual individual = data.getIndividual();

        if (!(individual instanceof IButterfly butterfly)) {
            return false;
        }

        return isValid(butterfly);
    }

    protected boolean isValid(IButterfly butterfly) {
        return false;
    }

    @Override
    public String getRootUID() {
        return ButterflyManager.butterflyRoot.getUID();
    }
}

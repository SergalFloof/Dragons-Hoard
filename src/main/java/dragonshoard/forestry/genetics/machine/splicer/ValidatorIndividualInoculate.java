
package dragonshoard.forestry.genetics.machine.splicer;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.world.item.ItemStack;

public class ValidatorIndividualInoculate extends SlotValidator {

    public ValidatorIndividualInoculate() {
        super(null);
    }

    @Override
    public boolean isValid(final ItemStack stack) {
        if (stack.isEmpty() || AlleleManager.alleleRegistry == null) {
            return false;
        }

        final ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(stack);

        return root != null && root.isMember(stack);
    }

    @Override
    public String getTooltip() {
        return Translator.translateToLocal(
                "genetics.machine.adv_machine.splicer.tooltips.slots.individual"
        );
    }
}


package dragonshoard.arboretum.genetics.machine.splicer;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.core.util.Translator;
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

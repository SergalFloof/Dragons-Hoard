
package dragonshoard.forestry.genetics.machine.inoculator;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.modules.ForestryManagerBase;


import net.minecraft.world.item.ItemStack;

public class ValidatorIndividualInoculate extends SlotValidator {

    public ValidatorIndividualInoculate() {
        super(null);
    }

    @Override
    public boolean isValid(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        final ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(stack);

        if (root == null) {
            return false;
        }

        final IBreedingSystem system =
                ForestryManagerBase.getManager(ManagerGenetics.class)
                        .getSystem(root);

        return system != null && system.isDNAManipulable(stack);
    }

    @Override
    public String getTooltip() {
        return "Inoculable Individual";
    }
}

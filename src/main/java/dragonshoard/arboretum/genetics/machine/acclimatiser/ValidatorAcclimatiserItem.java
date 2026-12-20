
package dragonshoard.arboretum.genetics.machine.acclimatiser;

import dragonshoard.arboretum.api.genetics.acclimatiser.IToleranceType;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

public class ValidatorAcclimatiserItem extends SlotValidator {

    public ValidatorAcclimatiserItem() {
        super(null);
    }

    @Override
    public boolean isValid(final ItemStack stack) {
        for (final IToleranceType type : Acclimatiser.getToleranceTypes()) {
            if (type.hasEffect(stack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getTooltip() {
        return Translator.translateToLocal(
                "genetics.machine.lab_machine.acclimatiser.tooltips.slots.acclimatising"
        );
    }
}

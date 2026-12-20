
package dragonshoard.arboretum.genetics.machine.analyser;

import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorUnanalysed extends SlotValidator {

    public SlotValidatorUnanalysed() {
        super(null);
    }

    @Override
    public boolean isValid(final ItemStack itemStack) {
        return ManagerGenetics.isAnalysable(itemStack)
                && !ManagerGenetics.isAnalysed(itemStack);
    }

    @Override
    public String getTooltip() {
        return Translator.translateToLocal(
                "genetics.machine.lab_machine.analyser.tooltips.slots.unanalysed"
        );
    }
}

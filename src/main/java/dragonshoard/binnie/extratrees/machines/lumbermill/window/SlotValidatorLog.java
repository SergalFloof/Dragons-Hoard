
package dragonshoard.binnie.extratrees.machines.lumbermill.window;

import dragonshoard.binnie.extratrees.machines.lumbermill.recipes.LumbermillRecipeManager;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SlotValidatorLog extends SlotValidator {

    private final Level world;

    public SlotValidatorLog(final Level world) {
        super(ManagerMachine.getSpriteBlock());
        this.world = world;
    }

    @Override
    public boolean isValid(final ItemStack itemStack) {
        final ItemStack plank =
                LumbermillRecipeManager.getPlankProduct(itemStack, world);

        return !plank.isEmpty();
    }

    @Override
    public String getTooltip() {
        return Translator.translateToLocal(
                "extratrees.machine.lumbermill.tooltips.logs"
        );
    }
}

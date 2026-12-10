
package dragonshoard.forestry.factory.machines.lumbermill.window;

import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.factory.recipes.LumbermillRecipeManager;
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
                "dragonshoard.forestry.machine.lumbermill.tooltips.logs"
        );
    }
}

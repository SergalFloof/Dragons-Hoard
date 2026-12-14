package dragonshoard.forestry.factory.machines.lumbermill.window;

import java.util.function.Supplier;

import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.factory.recipes.LumbermillRecipeManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SlotValidatorLog extends SlotValidator {

    private final Supplier<Level> worldSupplier;

    public SlotValidatorLog(final Supplier<Level> worldSupplier) {
        super(ManagerMachine.getSpriteBlock());
        this.worldSupplier = worldSupplier;
    }

    @Override
    public boolean isValid(final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        // Logs are valid lumbermill inputs independently of whether the
        // recipe manager can currently resolve their plank output.
        if (itemStack.is(ItemTags.LOGS)) {
            return true;
        }

        final Level world = worldSupplier.get();
        return !LumbermillRecipeManager
                .getPlankProduct(itemStack, world)
                .isEmpty();
    }

    @Override
    public String getTooltip() {
        return Translator.translateToLocal(
                "dragonshoard.forestry.machine.lumbermill.tooltips.logs"
        );
    }
}

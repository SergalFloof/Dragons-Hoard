package dragonshoard.forestry.factory.machines.lumbermill.window;

import java.util.function.Supplier;

import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.factory.recipes.LumbermillRecipeManager;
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
        final Level world = worldSupplier.get();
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

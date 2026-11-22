package dragonshoard.binnie.extratrees.machines.lumbermill.window;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.extratrees.machines.lumbermill.recipes.LumbermillRecipeManager;
import dragonshoard.forestry.core.machines.ManagerMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class SlotValidatorLog extends SlotValidator {
	private final World world;

	public SlotValidatorLog(World world) {
		super(ManagerMachine.getSpriteBlock());
		this.world = world;
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		ItemStack plank = LumbermillRecipeManager.getPlankProduct(itemStack, world);
		return !plank.isEmpty();
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("extratrees.machine.lumbermill.tooltips.logs");
	}
}

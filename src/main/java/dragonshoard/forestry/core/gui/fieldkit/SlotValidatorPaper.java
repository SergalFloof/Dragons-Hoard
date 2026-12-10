package dragonshoard.forestry.core.gui.fieldkit;


import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.machines.inventory.ValidatorSprite;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;

public class SlotValidatorPaper extends SlotValidator {

	public SlotValidatorPaper(@Nullable ValidatorSprite icon) {
		super(icon);
	}

	@Override
	public boolean isValid(ItemStack value) {
		return value.getItem() == Items.PAPER;
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("dragonshoard.forestry.gui.fieldkit.paper");
	}

}

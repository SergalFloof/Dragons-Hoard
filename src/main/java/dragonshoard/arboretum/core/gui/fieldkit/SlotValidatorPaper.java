package dragonshoard.arboretum.core.gui.fieldkit;


import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.inventory.ValidatorSprite;
import dragonshoard.core.util.Translator;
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
		return Translator.translateToLocal("dragonshoard.arboretum.gui.fieldkit.paper");
	}

}

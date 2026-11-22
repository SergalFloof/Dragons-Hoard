package dragonshoard.binnie.extrabees.machines.stimulator.window;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.binnie.core.api.gui.Alignment;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.extrabees.machines.stimulator.AlvearyStimulator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;

public class WindowAlvearyStimulator extends Window {
	public WindowAlvearyStimulator(final EntityPlayer player, final IInventory inventory, final Side side) {
		super(176, 144, player, inventory, side);
	}

	@Nullable
	public static Window create(final EntityPlayer player, @Nullable final IInventory inventory, final Side side) {
		if (inventory == null) {
			return null;
		}
		return new WindowAlvearyStimulator(player, inventory, side);
	}

	@Override
	public void initialiseClient() {
		this.setTitle(Translator.translateToLocal("extrabees.alveary.stimulator.title"));
		new ControlEnergyBar(this, 75, 29, 60, 16, Alignment.LEFT);
		new ControlSlot.Builder(this, 41, 28).assign(AlvearyStimulator.SLOT_CIRCUIT);
		new ControlPlayerInventory(this);
	}

	@Override
	protected String getModId() {
		return Constants.EXTRA_BEES_MOD_ID;
	}

	@Override
	public String getBackgroundTextureName() {
		return "AlvearyStimulator";
	}
}

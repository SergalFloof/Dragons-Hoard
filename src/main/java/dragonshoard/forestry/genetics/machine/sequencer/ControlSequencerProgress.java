package dragonshoard.forestry.genetics.machine.sequencer;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineUtil;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.MinecraftGUI;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlProgressBase;
import dragonshoard.forestry.core.gui.window.Panel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;

import java.util.Random;

public class ControlSequencerProgress extends ControlProgressBase {
	private static final String[] CODES = {"A", "T", "G", "C"};
	private static final TextFormatting[] COLORS = {TextFormatting.GREEN, TextFormatting.LIGHT_PURPLE, TextFormatting.AQUA, TextFormatting.RED};
	private final ControlText textControl;

	public ControlSequencerProgress(final IWidget parent, final int x, final int y) {
		super(parent, x, y, 100, 52);
		final Panel panel = new Panel(this, 0, 0, 100, 52, MinecraftGUI.PanelType.GRAY);
		this.textControl = new ControlText(panel, new Area(4, 4, 92, 44), "", TextJustification.MIDDLE_CENTER);
	}

	@Override
	public void onUpdateClient() {
		super.onUpdateClient();
		IMachine machine = Machine.getMachine(Window.get(this).getInventory());
		MachineUtil machineUtil = machine.getMachineUtil();
		ItemStack stackTarget = machineUtil.getStack(Sequencer.SLOT_TARGET);
		if (stackTarget.isEmpty()) {
			this.textControl.setValue("");
		} else {
			Random rand = new Random(stackTarget.getDisplayName().length());
			StringBuilder text = new StringBuilder();
			for (int i = 0; i < 65; ++i) {
				int k = rand.nextInt(4);
				String code = CODES[k];
				if (rand.nextFloat() < this.progress) {
					text.append(TextFormatting.RESET).append(COLORS[k]).append(TextFormatting.BOLD).append(code);
				} else {
					text.append(TextFormatting.RESET).append(TextFormatting.GRAY).append(TextFormatting.OBFUSCATED).append(TextFormatting.BOLD).append(code);
				}
			}
			this.textControl.setValue(text.toString());
		}
	}
}

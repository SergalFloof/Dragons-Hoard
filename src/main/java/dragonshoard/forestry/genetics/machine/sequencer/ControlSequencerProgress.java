
package dragonshoard.forestry.genetics.machine.sequencer;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.MinecraftGUI;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlProgressBase;
import dragonshoard.forestry.core.gui.window.Panel;
import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;

import java.util.Random;

public class ControlSequencerProgress extends ControlProgressBase {

    private static final String[] CODES = {
            "A", "T", "G", "C"
    };

    private static final ChatFormatting[] COLORS = {
            ChatFormatting.GREEN,
            ChatFormatting.LIGHT_PURPLE,
            ChatFormatting.AQUA,
            ChatFormatting.RED
    };

    private final ControlText textControl;

    public ControlSequencerProgress(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(parent, x, y, 100, 52);

        final Panel panel = new Panel(
                this,
                0,
                0,
                100,
                52,
                MinecraftGUI.PanelType.GRAY
        );

        this.textControl = new ControlText(
                panel,
                new Area(4, 4, 92, 44),
                "",
                TextJustification.MIDDLE_CENTER
        );
    }

    @Override
    public void onUpdateClient() {
        super.onUpdateClient();

        final IMachine machine = Machine.getMachine(
                Window.get(this).getInventory()
        );

        final MachineUtil machineUtil = machine.getMachineUtil();

        final ItemStack stackTarget = machineUtil.getStack(
                Sequencer.SLOT_TARGET
        );

        if (stackTarget.isEmpty()) {
            this.textControl.setValue("");
            return;
        }

        final Random random = new Random(
                stackTarget.getHoverName().getString().length()
        );

        final StringBuilder text = new StringBuilder();

        for (int i = 0; i < 65; ++i) {
            final int index = random.nextInt(CODES.length);
            final String code = CODES[index];

            if (random.nextFloat() < this.progress) {
                text.append(ChatFormatting.RESET)
                        .append(COLORS[index])
                        .append(ChatFormatting.BOLD)
                        .append(code);
            } else {
                text.append(ChatFormatting.RESET)
                        .append(ChatFormatting.GRAY)
                        .append(ChatFormatting.OBFUSCATED)
                        .append(ChatFormatting.BOLD)
                        .append(code);
            }
        }

        this.textControl.setValue(text.toString());
    }
}

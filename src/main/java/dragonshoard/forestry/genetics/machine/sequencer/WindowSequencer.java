
package dragonshoard.forestry.genetics.machine.sequencer;

import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.CraftGUIUtil;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.GUIIcon;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotCharge;
import dragonshoard.forestry.core.gui.window.WindowMachine;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.Genetics;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WindowSequencer extends WindowMachine {

    private ControlText slotText;

    public WindowSequencer(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(226, 224, player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void receiveGuiNBTOnClient(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        if (name.equals("username") && this.slotText != null) {
            this.slotText.setValue(
                    ChatFormatting.DARK_GRAY
                            + String.format(
                                    Translator.translateToLocal(
                                            "genetics.machine.sequencer.texts.sequenced.by"
                                    ),
                                    nbt.getString("username")
                            )
            );
        }

        super.receiveGuiNBTOnClient(player, name, nbt);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        int x = 16;
        int y = 32;

        CraftGUIUtil.horizontalGrid(
                x,
                y,
                TextJustification.MIDDLE_CENTER,
                2,
                new ControlSlotArray.Builder(this, 0, 0, 2, 2)
                        .create(Sequencer.SLOT_RESERVE),
                new ControlIconDisplay(
                        this,
                        0,
                        0,
                        GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
                ),
                new ControlSequencerProgress(this, 0, 0),
                new ControlIconDisplay(
                        this,
                        0,
                        0,
                        GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
                ),
                new ControlSlot.Builder(this, 0, 0).assign(6)
        );

        new ControlSlot.Builder(this, x + 96, y + 16).assign(5);

        x = 34;
        y = 92;

        this.slotText = new ControlText(
                this,
                new Area(0, y, this.getWidth(), 12),
                ChatFormatting.DARK_GRAY
                        + Translator.translateToLocal(
                                "genetics.machine.sequencer.texts.userless"
                        ),
                TextJustification.MIDDLE_CENTER
        );

        y += 20;

        new ControlSlot.Builder(this, x, y).assign(0);

        x += 20;

        new ControlSlotCharge(this, x, y, 0).setColor(16750848);

        x += 32;

        new ControlEnergyBar(
                this,
                x,
                y,
                60,
                16,
                Alignment.LEFT
        );

        x += 92;

        new ControlErrorState(this, x, y + 1);

        new ControlPlayerInventory(this);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "forestry.machine.sequencer"
        );
    }

    @Override
    protected String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "sequencer";
    }
}

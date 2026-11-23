
package dragonshoard.forestry.genetics.machine.splicer;

import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.gui.geometry.CraftGUIUtil;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.GUIIcon;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.forestry.core.gui.window.WindowMachine;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.machine.inoculator.Inoculator;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class WindowSplicer extends WindowMachine {

    public WindowSplicer(
            final Player player,
            @Nullable final Container inventory,
            final Dist side
    ) {
        super(280, 240, player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        final int x = 16;

        new ControlSplicerProgress(
                this,
                84,
                32,
                this.getWidth() - 172,
                102
        );

        CraftGUIUtil.horizontalGrid(
                x,
                62,
                new ControlSlotArray.Builder(this, 0, 0, 2, 1)
                        .create(Splicer.SLOT_SERUM_RESERVE),
                new ControlIconDisplay(
                        this,
                        0,
                        0,
                        GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
                ),
                new ControlSlot.Builder(this, 0, 0).assign(0)
        );

        new ControlSlotArray.Builder(this, x + 12, 84, 2, 1)
                .create(Splicer.SLOT_SERUM_EXPENDED);

        new ControlIconDisplay(
                this,
                x + 12 + 36 + 4,
                86,
                GUIIcon.ARROW_UP_LEFT.getIcon().getResourceLocation()
        );

        new ControlEnergyBar(
                this,
                196,
                64,
                60,
                16,
                Alignment.LEFT
        );

        new ControlErrorState(this, 218, 86);

        CraftGUIUtil.verticalGrid(
                (this.getWidth() - 72) / 2,
                32,
                TextJustification.MIDDLE_CENTER,
                4,
                new ControlSlotArray.Builder(this, 0, 0, 4, 1)
                        .create(Inoculator.SLOT_RESERVE),
                new ControlIconDisplay(
                        this,
                        0,
                        0,
                        GUIIcon.ARROW_DOWN.getIcon().getResourceLocation()
                ),
                new ControlSlot.Builder(this, 0, 0).assign(9),
                new ControlIconDisplay(
                        this,
                        0,
                        0,
                        GUIIcon.ARROW_DOWN.getIcon().getResourceLocation()
                ),
                new ControlSlotArray.Builder(this, 0, 0, 4, 1)
                        .create(Inoculator.SLOT_FINISHED)
        );

        new ControlPlayerInventory(this);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "genetics.machine.adv_machine.splicer"
        );
    }

    @Override
    protected String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "inoculator";
    }
}

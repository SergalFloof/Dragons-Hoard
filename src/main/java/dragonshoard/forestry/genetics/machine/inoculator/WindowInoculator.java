
package dragonshoard.forestry.genetics.machine.inoculator;

import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.gui.geometry.CraftGUIUtil;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.GUIIcon;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.forestry.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.forestry.core.gui.minecraft.control.ControlMachineProgress;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.gui.resource.textures.Texture;
import dragonshoard.forestry.core.gui.window.WindowMachine;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsTexture;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class WindowInoculator extends WindowMachine {

    private static final Texture PROGRESS_BASE =
            new StandardTexture(
                    0, 72, 142, 72,
                    GeneticsTexture.GUI_PROCESS_2
            );

    private static final Texture PROGRESS =
            new StandardTexture(
                    0, 0, 142, 72,
                    GeneticsTexture.GUI_PROCESS_2
            );

    public WindowInoculator(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        super(266, 240, player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        int x = 16;
        final int y = 32;

        new ControlLiquidTank(
                this,
                x,
                y + 18 + 16,
                Inoculator.TANK_VEKTOR
        );

        CraftGUIUtil.horizontalGrid(
                x,
                y,
                new ControlSlotArray.Builder(this, 0, 0, 2, 1)
                        .create(Inoculator.SLOT_SERUM_RESERVE),
                new ControlIconDisplay(
                        this,
                        0,
                        0,
                        GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
                ),
                new ControlSlot.Builder(this, 0, 0)
                        .assign(Inoculator.SLOT_SERUM_VIAL),
                new ControlIconDisplay(
                        this,
                        0,
                        0,
                        GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
                ),
                new ControlSlotArray.Builder(this, 0, 0, 2, 1)
                        .create(Inoculator.SLOT_SERUM_EXPENDED)
        );

        x += 18;

        new ControlMachineProgress(
                this,
                x,
                y + 24,
                PROGRESS_BASE,
                PROGRESS,
                Alignment.LEFT
        );

        new ControlEnergyBar(
                this,
                91,
                118,
                60,
                16,
                Alignment.LEFT
        );

        new ControlErrorState(this, 161, 118);

        x += 142;

        CraftGUIUtil.verticalGrid(
                x,
                y,
                TextJustification.MIDDLE_LEFT,
                8,
                new ControlSlotArray.Builder(this, x, y, 4, 1)
                        .create(Inoculator.SLOT_RESERVE),
                new ControlSlot.Builder(this, x, y + 18 + 8)
                        .assign(Inoculator.SLOT_TARGET),
                new ControlSlotArray.Builder(
                        this,
                        x,
                        y + 18 + 8 + 18 + 8,
                        4,
                        1
                ).create(Inoculator.SLOT_FINISHED)
        );

        new ControlIconDisplay(
                this,
                x + 18,
                y + 18 + 2,
                GUIIcon.ARROW_UP_LEFT.getIcon().getResourceLocation()
        );

        new ControlIconDisplay(
                this,
                x + 18,
                y + 18 + 18,
                GUIIcon.ARROW_LEFT_DOWN.getIcon().getResourceLocation()
        );

        new ControlPlayerInventory(this);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "forestry.machine.inoculator"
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

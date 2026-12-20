
package dragonshoard.arboretum.genetics.machine.incubator;

import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.core.gui.minecraft.GUIIcon;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlMachineProgress;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlot;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import dragonshoard.arboretum.core.gui.window.WindowMachine;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.genetics.core.GeneticsTexture;
import dragonshoard.core.util.Translator;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class WindowIncubator extends WindowMachine {

    private static final Texture PROGRESS_BASE =
            new StandardTexture(
                    0, 91, 38, 32,
                    GeneticsTexture.GUI_PROCESS
            );

    private static final Texture PROGRESS =
            new StandardTexture(
                    38, 91, 38, 32,
                    GeneticsTexture.GUI_PROCESS
            );

    public WindowIncubator(
            final Player player,
            @Nullable final Container inventory,
            final Dist side
    ) {
        super(228, 196, player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        int x = 16;
        final int y = 32;

        new ControlLiquidTank(this, x, y, Incubator.TANK_INPUT);

        x += 26;
        new ControlSlotArray.Builder(this, x, y + 3, 1, 3)
                .create(Incubator.SLOT_QUEUE);

        x += 20;
        new ControlIconDisplay(
                this,
                x,
                y + 3 + 10,
                GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
        );

        x += 18;
        new ControlMachineProgress(
                this,
                x,
                y + 6,
                PROGRESS_BASE,
                PROGRESS,
                Alignment.LEFT
        );

        new ControlSlot.Builder(this, x + 11, y + 3 + 10)
                .assign(Incubator.SLOT_INCUBATOR);

        x += 40;
        new ControlIconDisplay(
                this,
                x,
                y + 3 + 10,
                GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
        );

        x += 18;
        new ControlSlotArray.Builder(this, x, y + 3, 1, 3)
                .create(Incubator.SLOT_OUTPUT);

        x += 26;
        new ControlLiquidTank(this, x, y, Incubator.TANK_OUTPUT);

        x += 34;
        new ControlEnergyBar(
                this,
                x,
                y + 3,
                16,
                54,
                Alignment.BOTTOM
        );

        new ControlErrorState(this, 91, 82);
        new ControlPlayerInventory(this);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "forestry.machine.lab_machine.incubator"
        );
    }

    @Override
    protected String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "incubator";
    }
}

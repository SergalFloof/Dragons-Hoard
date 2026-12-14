
package dragonshoard.forestry.genetics.machine.genepool;


import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.gui.minecraft.GUIIcon;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.forestry.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.forestry.core.gui.minecraft.control.ControlMachineProgress;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotCharge;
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

public class WindowGenepool extends WindowMachine {

    private static final Texture PROGRESS_BASE =
            new StandardTexture(
                    64, 0, 130, 21,
                    GeneticsTexture.GUI_PROCESS_3
            );

    private static final Texture PROGRESS =
            new StandardTexture(
                    64, 21, 130, 21,
                    GeneticsTexture.GUI_PROCESS_3
            );

    public WindowGenepool(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        super(280, 198, player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        int x = 16;
        final int y = 32;

        new ControlLiquidTank(this, x, y, Genepool.TANK_ETHANOL);

        x += 26;
        new ControlSlotArray.Builder(this, x, y + 3, 2, 3)
                .create(Genepool.SLOT_RESERVE);

        x += 38;
        new ControlIconDisplay(
                this,
                x,
                y + 3 + 18 + 1,
                GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
        );

        x += 18;
        new ControlSlot.Builder(this, x, y + 3 + 18).assign(0);

        x += 18;
        new ControlMachineProgress(
                this,
                x,
                y + 19,
                PROGRESS_BASE,
                PROGRESS,
                Alignment.LEFT
        );

        x += 130;
        new ControlLiquidTank(this, x, y, Genepool.TANK_DNA);

        new ControlEnergyBar(
                this, 21, 115, 16, 60, Alignment.BOTTOM
        );

        new ControlSlot.Builder(this, 121, 82).assign(7);
        new ControlSlotCharge(this, 143, 82, 7).setColor(15722671);
        new ControlErrorState(this, 181, 83);
        new ControlPlayerInventory(this);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "forestry.machine.lab_machine.genepool"
        );
    }

    @Override
    protected String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "genepool";
    }
}


package dragonshoard.arboretum.genetics.machine.polymeriser;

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
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlotCharge;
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

public class WindowPolymeriser extends WindowMachine {

    private static final Texture PROGRESS_BASE =
            new StandardTexture(
                    76, 170, 160, 79,
                    GeneticsTexture.GUI_PROCESS
            );

    private static final Texture PROGRESS =
            new StandardTexture(
                    76, 91, 160, 79,
                    GeneticsTexture.GUI_PROCESS
            );

    public WindowPolymeriser(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        super(278, 212, player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        int x = 16;
        final int y = 38;

        new ControlSlotArray.Builder(this, x, y, 1, 4)
                .create(Polymeriser.SLOT_SERUM_RESERVE);

        new ControlIconDisplay(
                this,
                x + 18,
                y + 1,
                GUIIcon.ARROW_RIGHT.getIcon().getResourceLocation()
        );

        x += 34;

        new ControlMachineProgress(
                this,
                x + 18,
                y - 6,
                PROGRESS_BASE,
                PROGRESS,
                Alignment.LEFT
        );

        new ControlSlot.Builder(this, x, y).assign(0);

        new ControlLiquidTank(
                this,
                x,
                y + 18 + 16,
                Polymeriser.TANK_BACTERIA,
                true
        );

        new ControlLiquidTank(
                this,
                x,
                y + 18 + 16 + 18 + 8,
                Polymeriser.TANK_DNA,
                true
        );

        new ControlEnergyBar(
                this,
                x + 120,
                96,
                64,
                16,
                Alignment.LEFT
        );

        x += 40;

        new ControlSlot.Builder(
                this,
                x + 30,
                y + 18 + 8
        ).assign(1);

        new ControlSlotCharge(
                this,
                x + 30 + 20,
                y + 18 + 8,
                1
        ).setColor(16766976);

        x += 138;

        new ControlSlotArray.Builder(this, x, y + 9, 2, 2)
                .create(Polymeriser.SLOT_SERUM_FINISHED);

        new ControlErrorState(this, 244, 97);

        new ControlPlayerInventory(this);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "forestry.machine.polymeriser"
        );
    }

    @Override
    protected String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "polymeriser";
    }
}

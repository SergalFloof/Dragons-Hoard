
package dragonshoard.forestry.genetics.machine.acclimatiser;

import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlProgress;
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

public class WindowAcclimatiser extends WindowMachine {

    private static final Texture PROGRESS_BASE =
            new StandardTexture(0, 64, 64, 64, GeneticsTexture.GUI_PROCESS_3);

    private static final Texture PROGRESS =
            new StandardTexture(0, 64, 64, 64, GeneticsTexture.GUI_PROCESS_3);

    public WindowAcclimatiser(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(280, 198, player, inventory, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        new ControlProgress(
                this,
                65,
                28,
                PROGRESS_BASE,
                PROGRESS,
                Alignment.RIGHT
        );

        int x = 16;
        final int y = 32;

        new ControlSlotArray.Builder(this, x, y, 2, 2)
                .create(Acclimatiser.SLOT_RESERVE);

        x += 54;

        new ControlSlot.Builder(this, x + 18, y)
                .assign(Acclimatiser.SLOT_TARGET);

        new ControlSlotArray.Builder(this, x, y + 18 + 18, 3, 1)
                .create(Acclimatiser.SLOT_ACCLIMATISER);

        x += 72;

        new ControlSlotArray.Builder(this, x, y, 2, 2)
                .create(Acclimatiser.SLOT_DRONE);

        new ControlEnergyBar(this, 21, 115, 16, 60, Alignment.BOTTOM);
        new ControlErrorState(this, 181, 83);
        new ControlPlayerInventory(this);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "genetics.machine.lab_machine.acclimatiser"
        );
    }

    @Override
    protected String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "acclimatiser";
    }
}

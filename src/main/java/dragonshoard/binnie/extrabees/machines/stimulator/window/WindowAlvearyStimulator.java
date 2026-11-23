
package dragonshoard.binnie.extrabees.machines.stimulator.window;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.machines.stimulator.AlvearyStimulator;
import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;

public class WindowAlvearyStimulator extends Window {

    public WindowAlvearyStimulator(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(176, 144, player, inventory, side);
    }

    @Nullable
    public static Window create(
            final Player player,
            @Nullable final Container inventory,
            final Dist side
    ) {
        if (inventory == null) {
            return null;
        }

        return new WindowAlvearyStimulator(player, inventory, side);
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Translator.translateToLocal(
                        "extrabees.alveary.stimulator.title"
                )
        );

        new ControlEnergyBar(
                this,
                75,
                29,
                60,
                16,
                Alignment.LEFT
        );

        new ControlSlot.Builder(this, 41, 28)
                .assign(AlvearyStimulator.SLOT_CIRCUIT);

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

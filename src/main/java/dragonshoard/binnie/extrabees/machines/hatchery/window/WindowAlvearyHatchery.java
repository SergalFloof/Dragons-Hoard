
package dragonshoard.binnie.extrabees.machines.hatchery.window;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.machines.hatchery.AlvearyHatchery;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;

public class WindowAlvearyHatchery extends Window {

    public WindowAlvearyHatchery(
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

        return new WindowAlvearyHatchery(player, inventory, side);
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Machine.getMachine(this.getInventory())
                        .getPackage()
                        .getDisplayName()
        );

        new ControlPlayerInventory(this);

        final ControlSlotArray.Builder slot =
                new ControlSlotArray.Builder(this, 43, 30, 5, 1);

        slot.create(AlvearyHatchery.SLOT_LARVAE);
    }

    @Override
    protected String getModId() {
        return Constants.EXTRA_BEES_MOD_ID;
    }

    @Override
    public String getBackgroundTextureName() {
        return "AlvearyHatchery";
    }
}

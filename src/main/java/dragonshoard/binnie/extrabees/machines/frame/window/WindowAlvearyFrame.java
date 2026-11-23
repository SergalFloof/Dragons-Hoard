
package dragonshoard.binnie.extrabees.machines.frame.window;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;

public class WindowAlvearyFrame extends Window {

    public WindowAlvearyFrame(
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

        return new WindowAlvearyFrame(player, inventory, side);
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Machine.getMachine(this.getInventory())
                        .getPackage()
                        .getDisplayName()
        );

        new ControlPlayerInventory(this);
        new ControlSlot.Builder(this, 79, 30).assign(0);
    }

    @Override
    protected String getModId() {
        return Constants.EXTRA_BEES_MOD_ID;
    }

    @Override
    public String getBackgroundTextureName() {
        return "AlvearyFrame";
    }
}

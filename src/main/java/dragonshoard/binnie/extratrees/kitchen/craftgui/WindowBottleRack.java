
package dragonshoard.binnie.extratrees.kitchen.craftgui;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class WindowBottleRack extends Window {

    public WindowBottleRack(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(248, 180, player, inventory, side);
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

        return new WindowBottleRack(player, inventory, side);
    }

    @Override
    protected String getModId() {
        return ExtraTrees.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "BottleBank";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        final var machine = Machine.getMachine(this.getInventory());

        if (machine != null) {
            this.setTitle(machine.getPackage().getDisplayName());
        }

        for (int i = 0; i < 36; ++i) {
            final int x = i % 12;
            final int y = i / 12;

            new ControlTankSlot(this, 16 + x * 18, 32 + y * 18, i);
        }

        new ControlPlayerInventory(this);
    }
}

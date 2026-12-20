
package dragonshoard.arboretum.factory.machines.lumbermill.window;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlot;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.factory.machines.lumbermill.LumbermillMachine;

public class WindowLumbermill extends Window {

    public WindowLumbermill(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(220, 192, player, inventory, side);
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

        return new WindowLumbermill(player, inventory, side);
    }

    @Override
    protected String getModId() {
        return Constants.ASSETS;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "lumbermill";
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Machine.getMachine(this.getInventory())
                        .getPackage()
                        .getDisplayName()
        );

        new ControlSlot.Builder(this, 42, 43)
                .assign(LumbermillMachine.SLOT_LOG);

        new ControlSlot.Builder(this, 148, 43)
                .assign(LumbermillMachine.SLOT_PLANKS);

        new ControlSlot.Builder(this, 172, 28)
                .assign(LumbermillMachine.SLOT_BARK);

        new ControlSlot.Builder(this, 172, 58)
                .assign(LumbermillMachine.SLOT_SAWDUST);

        new ControlLumbermillProgress(this, 70, 43);

        new ControlLiquidTank(this, 16, 32, LumbermillMachine.TANK_WATER);

        new ControlEnergyBar(this, 8, 112, 16, 60, Alignment.BOTTOM);

        new ControlPlayerInventory(this);

        new ControlErrorState(this, 95, 73);
    }
}

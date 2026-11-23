
package dragonshoard.binnie.extratrees.machines.lumbermill.window;

import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.machines.lumbermill.LumbermillMachine;

import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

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
        return ExtraTrees.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "Lumbermill";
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

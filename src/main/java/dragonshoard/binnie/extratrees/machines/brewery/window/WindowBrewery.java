
package dragonshoard.binnie.extratrees.machines.brewery.window;


import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.machines.brewery.BreweryMachine;
import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlot;
import dragonshoard.forestry.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

public class WindowBrewery extends Window {

    public static final String LANG_KEY = "extratrees.machine.brewery";

    public WindowBrewery(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(228, 218, player, inventory, side);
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

        return new WindowBrewery(player, inventory, side);
    }

    @Override
    protected String getModId() {
        return ExtraTrees.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "Brewery";
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Machine.getMachine(this.getInventory())
                        .getPackage()
                        .getDisplayName()
        );

        new ControlSlotArray.Builder(
                this, 42, 32, 1, 3
        ).create(BreweryMachine.SLOT_RECIPE_GRAINS);

        new ControlSlot.Builder(
                this, 16, 41
        ).assign(BreweryMachine.SLOT_RECIPE_INPUT);

        new ControlSlot.Builder(
                this, 105, 77
        ).assign(BreweryMachine.SLOT_YEAST);

        new ControlLiquidTank(
                this, 76, 32, BreweryMachine.TANK_INPUT
        );

        new ControlLiquidTank(
                this, 162, 32, BreweryMachine.TANK_OUTPUT
        );

        new ControlEnergyBar(
                this, 196, 32, 16, 60, Alignment.BOTTOM
        );

        new ControlBreweryProgress(this, 110, 32);

        new ControlSlotArray.Builder(
                this,
                this.getSize().xPos() / 2 - 81,
                104,
                9,
                1
        ).create(BreweryMachine.SLOTS_INVENTORY);

        new ControlPlayerInventory(this);

        new ControlErrorState(this, 133, 79);
    }
}

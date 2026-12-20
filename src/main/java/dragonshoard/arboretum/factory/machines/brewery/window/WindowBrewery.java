
package dragonshoard.arboretum.factory.machines.brewery.window;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;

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
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.factory.machines.brewery.BreweryMachine;

public class WindowBrewery extends Window {

    public static final String LANG_KEY = "dragonshoard.arboretum.machine.brewery";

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
        return Constants.ASSETS;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "brewery";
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

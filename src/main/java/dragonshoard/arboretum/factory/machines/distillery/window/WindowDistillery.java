
package dragonshoard.arboretum.factory.machines.distillery.window;

import net.minecraft.nbt.CompoundTag;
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
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.factory.machines.distillery.DistilleryLogic;
import dragonshoard.arboretum.factory.machines.distillery.DistilleryMachine;

public class WindowDistillery extends Window {

    public WindowDistillery(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(224, 192, player, inventory, side);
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

        return new WindowDistillery(player, inventory, side);
    }

    @Override
    protected String getModId() {
        return Constants.ASSETS;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "distillery";
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Machine.getMachine(this.getInventory())
                        .getPackage()
                        .getDisplayName()
        );

        int x = 16;

        new ControlLiquidTank(
                this, x, 35, DistilleryMachine.TANK_INPUT
        );

        x += 34;

        new ControlDistilleryProgress(this, x, 32);

        x += 64;

        new ControlLiquidTank(
                this, x, 35, DistilleryMachine.TANK_OUTPUT
        );

        x += 34;

        new ControlEnergyBar(
                this, x, 36, 60, 16, Alignment.LEFT
        );

        new ControlPlayerInventory(this);
        new ControlErrorState(this, x + 21, 62);
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        if ("still-level".equals(name)) {
            final DistilleryLogic distilleryLogic =
                    Machine.getInterface(
                            DistilleryLogic.class,
                            Window.get(this).getInventory()
                    );

            if (distilleryLogic != null) {
                distilleryLogic.setLevel(nbt.getByte("i"));
            }
        }
    }
}

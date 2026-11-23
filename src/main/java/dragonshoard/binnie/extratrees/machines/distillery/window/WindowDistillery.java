
package dragonshoard.binnie.extratrees.machines.distillery.window;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.machines.distillery.DistilleryLogic;
import dragonshoard.binnie.extratrees.machines.distillery.DistilleryMachine;
import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.forestry.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.forestry.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.forestry.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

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
        return ExtraTrees.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "Distillery";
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

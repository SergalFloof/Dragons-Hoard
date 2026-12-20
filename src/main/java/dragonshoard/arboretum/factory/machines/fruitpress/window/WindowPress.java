
package dragonshoard.arboretum.factory.machines.fruitpress.window;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.minecraft.InventoryType;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlEnergyBar;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlErrorState;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlLiquidTank;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlot;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.factory.machines.fruitpress.FruitPressLogic;
import dragonshoard.arboretum.factory.machines.fruitpress.FruitPressMachine;

public class WindowPress extends Window {

    public WindowPress(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        super(194, 192, player, inventory, side);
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

        return new WindowPress(player, inventory, side);
    }

    @Override
    protected String getModId() {
        return Constants.ASSETS;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "press";
    }

    @Override
    public void initialiseClient() {
        this.setTitle(
                Machine.getMachine(this.getInventory())
                        .getPackage()
                        .getDisplayName()
        );

        new ControlSlot.Builder(this, 24, 52)
                .assign(FruitPressMachine.SLOT_FRUIT);

        new ControlLiquidTank(
                this,
                99,
                32,
                FruitPressMachine.TANK_OUTPUT
        );

        new ControlEnergyBar(
                this,
                154,
                32,
                16,
                60,
                Alignment.BOTTOM
        );

        new ControlPlayerInventory(this);
        new ControlErrorState(this, 128, 54);

        new ControlFruitPressProgress(this, 62, 24);

        ((Window) this.getTopParent())
                .getContainer()
                .createClientSlot(
                        InventoryType.MACHINE,
                        FruitPressMachine.SLOT_CURRENT
                );
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        super.receiveGuiNBTOnServer(player, name, nbt);

        final FruitPressLogic logic = Machine.getInterface(
                FruitPressLogic.class,
                this.getInventory()
        );

        if (logic == null) {
            return;
        }

        if ("fruitpress-click".equals(name)
                && logic.canWork() == null
                && (logic.canProgress() == null
                || logic.canProgress().isPowerError())) {

            logic.alterProgress(2.0F);

        } else if ("clear-fruit".equals(name)) {
            logic.setProgress(0.0F);

            this.getInventory().setItem(
                    FruitPressMachine.SLOT_CURRENT,
                    ItemStack.EMPTY
            );
        }
    }
}

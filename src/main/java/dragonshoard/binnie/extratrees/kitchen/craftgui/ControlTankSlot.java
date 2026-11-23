
package dragonshoard.binnie.extratrees.kitchen.craftgui;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.events.EventMouse;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.minecraft.Window;

import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlTankSlot extends ControlSlotFluid {

    private final int tankID;

    public ControlTankSlot(
            final IWidget parent,
            final int x,
            final int y,
            final int tankID
    ) {
        super(parent, x, y, null);

        this.tankID = tankID;

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            if (event.getButton() == 0) {
                final CompoundTag tag = new CompoundTag();
                tag.putByte("id", (byte) this.tankID);

                Window.get(this).sendClientAction("tank-click", tag);
            }
        });
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        this.fluidStack = Window.get(this)
                .getContainer()
                .getTankInfo(this.tankID)
                .getLiquid();

        final int amount = this.fluidStack == null
                ? 0
                : this.fluidStack.getAmount();

        final int height = 16 * (amount / 1000);

        this.itemDisplay.setCroppedZone(
                this.itemDisplay,
                new Area(0, 16 - height, 16, 16)
        );

        super.onUpdateClient();
    }
}

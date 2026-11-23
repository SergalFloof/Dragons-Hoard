
package dragonshoard.forestry.genetics.machine.lab;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IRender;
import dragonshoard.forestry.core.utils.EntityItemRenderer;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class LabFX extends MachineComponent implements IRender.Render {

    private final EntityItemRenderer entityItemRenderer;

    public LabFX(final IMachine machine) {
        super(machine);
        this.entityItemRenderer = new EntityItemRenderer();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void renderInWorld(final double x, final double y, final double z) {
        final ItemStack stack = this.getUtil().getStack(0);
        final Level level = this.getMachine().getWorld();

        this.entityItemRenderer.renderInWorld(
                stack,
                level,
                x + 0.5,
                y + 0.8,
                z + 0.5
        );
    }

    @Override
    public void onInventoryUpdate() {
        this.getUtil().refreshBlock();
    }
}

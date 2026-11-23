
package dragonshoard.forestry.genetics.machine;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IInteraction;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ComponentGeneticGUI extends MachineComponent implements IInteraction.RightClick {

    private final GeneticsGUI id;

    public ComponentGeneticGUI(final Machine machine, final GeneticsGUI id) {
        super(machine);
        this.id = id;
    }

    @Override
    public void onRightClick(
            final Level world,
            final BlockPos pos,
            final BlockState state,
            final Player player,
            final InteractionHand hand,
            final Direction facing,
            final float hitX,
            final float hitY,
            final float hitZ
    ) {
        if (!player.isShiftKeyDown()) {
            Genetics.proxy.openGui(this.id, player, pos);
        }
    }
}

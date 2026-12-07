package dragonshoard.forestry.factory.machines;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.forestry.factory.FactoryGUI;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IInteraction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ComponentFactoryGUI extends MachineComponent
        implements IInteraction.RightClick {

    private final FactoryGUI id;

    public ComponentFactoryGUI(
            final Machine machine,
            final FactoryGUI id
    ) {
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
            ExtraTrees.proxy.openGui(this.id, player, pos);
        }
    }
}
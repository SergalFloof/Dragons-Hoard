package dragonshoard.forestry.core.machines.storage;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.gui.BinnieCoreGUI;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IInteraction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

class ComponentBinnieCoreGUI extends MachineComponent implements IInteraction.RightClick {

    private final BinnieCoreGUI id;

    public ComponentBinnieCoreGUI(Machine machine, BinnieCoreGUI id) {
        super(machine);
        this.id = id;
    }

    @Override
    public void onRightClick(
            Level world,
            BlockPos pos,
            BlockState state,
            Player player,
            InteractionHand hand,
            Direction facing,
            float hitX,
            float hitY,
            float hitZ
    ) {
        if (!player.isShiftKeyDown()) {
            BinnieCore.getBinnieProxy().openGui(this.id, player, pos);
        }
    }
}
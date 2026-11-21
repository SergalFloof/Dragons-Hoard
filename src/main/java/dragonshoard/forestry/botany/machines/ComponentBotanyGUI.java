package dragonshoard.forestry.botany.machines;


import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.gui.BotanyGUI;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.component.IInteraction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ComponentBotanyGUI extends MachineComponent
        implements IInteraction.RightClick {

    private final BotanyGUI id;

    public ComponentBotanyGUI(final Machine machine, final BotanyGUI id) {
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
            Botany.proxy.openGui(this.id, player, pos);
        }
    }
}
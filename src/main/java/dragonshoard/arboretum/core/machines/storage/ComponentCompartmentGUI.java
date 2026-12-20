
package dragonshoard.arboretum.core.machines.storage;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineComponent;
import dragonshoard.arboretum.core.machines.TileEntityMachine;
import dragonshoard.arboretum.core.machines.component.IInteraction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.network.NetworkHooks;

public class ComponentCompartmentGUI extends MachineComponent
        implements IInteraction.RightClick {

    public ComponentCompartmentGUI(Machine machine) {
        super(machine);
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
        if (player.isShiftKeyDown()
                || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        if (!(getMachine().getTileEntity() instanceof TileEntityMachine tile)
                || tile.isRemoved()
                || tile.getLevel() != world) {
            return;
        }

        NetworkHooks.openScreen(
                serverPlayer,
                new SimpleMenuProvider(
                        (containerId, inventory, menuPlayer) ->
                                new ContainerCompartment(
                                        containerId,
                                        inventory,
                                        tile
                                ),
                        Component.literal(
                                getMachine().getPackage().getDisplayName()
                        )
                ),
                buffer -> buffer.writeBlockPos(pos)
        );
    }
}

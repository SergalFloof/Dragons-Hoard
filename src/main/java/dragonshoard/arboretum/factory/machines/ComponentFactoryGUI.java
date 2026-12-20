
package dragonshoard.arboretum.factory.machines;

import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineComponent;
import dragonshoard.arboretum.core.machines.component.IInteraction;
import dragonshoard.arboretum.factory.gui.FactoryGUI;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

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
        if (player.isShiftKeyDown()
                || world.isClientSide
                || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        SimpleMenuProvider menuProvider = new SimpleMenuProvider(
                (containerId, inventory, openingPlayer) -> {
                    Window window = Window.createWithMenu(
                            MenuRegistry.FACTORY_MACHINE.get(),
                            containerId,
                            () -> this.id.getWindow(
                                    openingPlayer,
                                    world,
                                    pos.getX(),
                                    pos.getY(),
                                    pos.getZ(),
                                    Dist.DEDICATED_SERVER
                            )
                    );

                    if (window == null) {
                        throw new IllegalStateException(
                                "Could not create Factory GUI: " + this.id
                        );
                    }

                    return window.getContainer();
                },
                Component.empty()
        );

        NetworkHooks.openScreen(
                serverPlayer,
                menuProvider,
                buffer -> {
                    buffer.writeBlockPos(pos);
                    buffer.writeVarInt(this.id.ordinal());
                }
        );
    }
}

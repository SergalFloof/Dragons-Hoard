package dragonshoard.arboretum.botany.machines;

import dragonshoard.arboretum.botany.gui.BotanyGUI;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineComponent;
import dragonshoard.arboretum.core.machines.component.IInteraction;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.NetworkHooks;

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
        if (player.isShiftKeyDown()
                || world.isClientSide
                || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        SimpleMenuProvider menuProvider = new SimpleMenuProvider(
                (containerId, inventory, openingPlayer) -> {
                    Window window = Window.createWithMenu(
                            MenuRegistry.BOTANY_MACHINE.get(),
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
                                "Could not create Botany GUI: " + this.id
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

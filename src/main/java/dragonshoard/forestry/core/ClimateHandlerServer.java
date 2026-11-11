
package dragonshoard.forestry.core;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

import dragonshoard.forestry.api.climate.ClimateManager;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.climate.IWorldClimateHolder;
import dragonshoard.forestry.core.climate.ClimateStateHelper;
import dragonshoard.forestry.core.network.packets.PacketClimatePlayer;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.core.utils.TickHelper;

public class ClimateHandlerServer {

    private static final TickHelper tickHelper = new TickHelper();

    private static IClimateState previousState =
            ClimateStateHelper.INSTANCE.absent();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || event.side != LogicalSide.SERVER) {
            return;
        }

        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        Level level = player.level();
        BlockPos pos = player.blockPosition();

        IWorldClimateHolder worldClimateHolder =
                ClimateManager.climateRoot.getWorldClimate(level);

        IClimateState climateState = worldClimateHolder.getState(pos);

        tickHelper.onTick();

        if (tickHelper.updateOnInterval(100)
                && !climateState.equals(previousState)) {

            previousState = climateState;

            NetworkUtil.sendToPlayer(
                    new PacketClimatePlayer(climateState),
                    player);
        }
    }
}

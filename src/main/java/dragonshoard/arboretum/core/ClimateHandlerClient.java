
package dragonshoard.arboretum.core;

import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.core.climate.ClimateStateHelper;
import dragonshoard.arboretum.core.render.ParticleRender;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraftforge.fml.LogicalSide;

@OnlyIn(Dist.CLIENT)
public class ClimateHandlerClient {

    // The current climate state at the position of the player.
    private static IClimateState currentState =
            ClimateStateHelper.INSTANCE.absent();

    public static void setCurrentState(IClimateState currentState) {
        ClimateHandlerClient.currentState = currentState;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || event.side != LogicalSide.CLIENT) {
            return;
        }

        Player player = event.player;
        Level level = player.level();
        BlockPos pos = player.blockPosition();

        if (currentState.isPresent()) {
            int x = level.random.nextInt(11) - 5;
            int y = level.random.nextInt(5) - 1;
            int z = level.random.nextInt(11) - 5;

            ParticleRender.addClimateParticles(
                    level,
                    pos.offset(x, y, z),
                    level.random,
                    currentState.getTemperatureEnum(),
                    currentState.getHumidityEnum());
        }
    }
}

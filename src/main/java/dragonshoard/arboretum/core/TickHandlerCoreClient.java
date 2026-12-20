
package dragonshoard.arboretum.core;

import dragonshoard.arboretum.core.utils.GeneticsUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class TickHandlerCoreClient {

    private boolean hasNaturalistEye;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (player == null) {
            return;
        }

        boolean hasNaturalistEye = GeneticsUtil.hasNaturalistEye(player);

        if (this.hasNaturalistEye != hasNaturalistEye) {
            this.hasNaturalistEye = hasNaturalistEye;

            LevelRenderer levelRenderer = minecraft.levelRenderer;
            if (levelRenderer != null) {
                int x = player.blockPosition().getX();
                int y = player.blockPosition().getY();
                int z = player.blockPosition().getZ();

                levelRenderer.setBlocksDirty(
                        x - 32, y - 32, z - 32,
                        x + 32, y + 32, z + 32
                );
            }
        }
    }
}

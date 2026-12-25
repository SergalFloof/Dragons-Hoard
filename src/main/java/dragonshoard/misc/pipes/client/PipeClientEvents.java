package dragonshoard.misc.pipes.client;

import dragonshoard.misc.pipes.client.model.PipeBaseModelGenStandard;

import net.minecraft.client.renderer.texture.TextureAtlas;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class PipeClientEvents {

    private PipeClientEvents() {
    }

    @SubscribeEvent
    public static void onTextureStitchPost(TextureStitchEvent.Post event) {
        if (!TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) {
            return;
        }

        PipeBaseModelGenStandard.clearSpriteCache();
    }
}

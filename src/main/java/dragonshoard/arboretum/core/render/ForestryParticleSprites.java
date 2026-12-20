
package dragonshoard.arboretum.core.render;

import java.util.Objects;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ForestryParticleSprites {

    private static final ResourceLocation SNOW_1 =
            new ResourceLocation(Constants.ASSETS, "entity/particles/snow.1");
    private static final ResourceLocation SNOW_2 =
            new ResourceLocation(Constants.ASSETS, "entity/particles/snow.2");
    private static final ResourceLocation SNOW_3 =
            new ResourceLocation(Constants.ASSETS, "entity/particles/snow.3");
    private static final ResourceLocation SWARM_BEE =
            new ResourceLocation(Constants.ASSETS, "entity/particles/swarm_bee");

    private static SpriteSet snow;
    private static SpriteSet bee;
    private static SpriteSet smoke;
    private static SpriteSet flame;
    private static SpriteSet generic;

    private ForestryParticleSprites() {
    }

    @SubscribeEvent
    public static void onTextureStitchPost(TextureStitchEvent.Post event) {
        TextureAtlas atlas = event.getAtlas();

        if (!TextureAtlas.LOCATION_PARTICLES.equals(atlas.location())) {
            return;
        }

        snow = new FixedSpriteSet(
                atlas.getSprite(SNOW_1),
                atlas.getSprite(SNOW_2),
                atlas.getSprite(SNOW_3)
        );

        bee = new FixedSpriteSet(atlas.getSprite(SWARM_BEE));

        smoke = new FixedSpriteSet(
                atlas.getSprite(new ResourceLocation("minecraft", "smoke_0"))
        );

        flame = new FixedSpriteSet(
                atlas.getSprite(new ResourceLocation("minecraft", "flame_0"))
        );

        generic = new FixedSpriteSet(
                atlas.getSprite(new ResourceLocation("minecraft", "generic_0"))
        );
    }

    public static SpriteSet snow() {
        return Objects.requireNonNull(snow, "Snow sprites have not been stitched");
    }

    public static SpriteSet bee() {
        return Objects.requireNonNull(bee, "Bee sprites have not been stitched");
    }

    public static SpriteSet smoke() {
        return Objects.requireNonNull(smoke, "Smoke sprites have not been stitched");
    }

    public static SpriteSet flame() {
        return Objects.requireNonNull(flame, "Flame sprites have not been stitched");
    }

    public static SpriteSet generic() {
        return Objects.requireNonNull(generic, "Generic sprites have not been stitched");
    }

    private static final class FixedSpriteSet implements SpriteSet {

        private final TextureAtlasSprite[] sprites;

        private FixedSpriteSet(TextureAtlasSprite... sprites) {
            this.sprites = sprites;
        }

        @Override
        public TextureAtlasSprite get(int age, int lifetime) {
            if (sprites.length == 1 || lifetime <= 0) {
                return sprites[0];
            }

            int index = age * sprites.length / lifetime;
            index = Math.max(0, Math.min(index, sprites.length - 1));

            return sprites[index];
        }

        @Override
        public TextureAtlasSprite get(RandomSource random) {
            return sprites[random.nextInt(sprites.length)];
        }
    }
}

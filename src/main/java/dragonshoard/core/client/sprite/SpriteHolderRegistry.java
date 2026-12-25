package dragonshoard.core.client.sprite;

import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.resource.DataMetadataSection;
import dragonshoard.core.client.resource.MetadataLoader;
import dragonshoard.core.util.SpriteUtil;

import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


@Mod.EventBusSubscriber(
        modid = "dragons_hoard",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
@OnlyIn(Dist.CLIENT)
public final class SpriteHolderRegistry {

    public static final boolean DEBUG =
            BCDebugging.shouldDebugLog("lib.sprite.holder");

    private static final Map<ResourceLocation, SpriteHolder> HOLDER_MAP =
            new HashMap<>();

    private SpriteHolderRegistry() {
    }

    public static SpriteHolder getHolder(ResourceLocation location) {
        SpriteHolder holder = HOLDER_MAP.get(location);

        if (holder == null) {
            holder = new SpriteHolder(location);
            HOLDER_MAP.put(location, holder);

            if (DEBUG) {
                BCLog.logger.info(
                        "[lib.sprite.holder] Created a new sprite holder for " + location
                );
            }
        } else if (DEBUG) {
            BCLog.logger.info(
                    "[lib.sprite.holder] Returned existing sprite holder for " + location
            );
        }

        return holder;
    }

    public static SpriteHolder getHolder(String location) {
        return getHolder(new ResourceLocation(location));
    }

    /**
     * Refreshes all holders after the block texture atlas has been stitched.
     * Call this from the existing post-stitch handling.
     */
    @SubscribeEvent
    public static void onTextureStitchPost(TextureStitchEvent.Post event) {
        TextureAtlas atlas = event.getAtlas();

        if (!TextureAtlas.LOCATION_BLOCKS.equals(atlas.location())) {
            return;
        }

        for (SpriteHolder holder : HOLDER_MAP.values()) {
            holder.refresh(atlas::getSprite);
        }

        if (DEBUG) {
            logRegisteredSprites(atlas::getSprite);
        }
    }

    private static void logRegisteredSprites(
            Function<ResourceLocation, TextureAtlasSprite> sprites
    ) {
        BCLog.logger.info("[lib.sprite.holder] List of registered sprites:");

        List<ResourceLocation> locations = new ArrayList<>(HOLDER_MAP.keySet());
        locations.sort(Comparator.comparing(ResourceLocation::toString));

        TextureAtlasSprite missing =
                sprites.apply(MissingTextureAtlasSprite.getLocation());

        for (ResourceLocation location : locations) {
            SpriteHolder holder = HOLDER_MAP.get(location);
            TextureAtlasSprite stitched = holder.sprite;

            String status = "  ";

            if (stitched == null) {
                status += "(Sprite has not been resolved)";
            } else if (stitched == missing) {
                status += "(Sprite did not exist in a resource pack or atlas)";
            }

            BCLog.logger.info("  - " + location + status);
        }

        BCLog.logger.info(
                "[lib.sprite.holder] Total of " + HOLDER_MAP.size() + " sprites"
        );
    }
    public static void exportTextureMap() {
        if (!DEBUG) {
            return;
        }

        Function<ResourceLocation, TextureAtlasSprite> sprites =
                Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);

        RenderSystem.bindTexture(Minecraft.getInstance()
                .getModelManager()
                .getAtlas(InventoryMenu.BLOCK_ATLAS)
                .getId());
        
        for (int level = 0; level < 4; level++) {
            int width = GL11.glGetTexLevelParameteri(
                    GL11.GL_TEXTURE_2D,
                    level,
                    GL11.GL_TEXTURE_WIDTH
            );

            int height = GL11.glGetTexLevelParameteri(
                    GL11.GL_TEXTURE_2D,
                    level,
                    GL11.GL_TEXTURE_HEIGHT
            );

            if (width <= 0 || height <= 0) {
                continue;
            }

            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);

            int totalSize = width * height;
            IntBuffer buffer = BufferUtils.createIntBuffer(totalSize);
            int[] pixels = new int[totalSize];

            GL11.glGetTexImage(
                    GL11.GL_TEXTURE_2D,
                    level,
                    0x80E1,
                    0x8367,
                    buffer
            );

            buffer.get(pixels);

            BufferedImage image = new BufferedImage(
                    width,
                    height,
                    BufferedImage.TYPE_INT_ARGB
            );

            image.setRGB(
                    0,
                    0,
                    width,
                    height,
                    pixels,
                    0,
                    width
            );

            try {
                ImageIO.write(
                        image,
                        "png",
                        new File("bc_spritemap_" + level + ".png")
                );
            } catch (IOException exception) {
                BCLog.logger.warn("Failed to export texture atlas level " + level, exception);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class SpriteHolder implements ISprite {

        public final ResourceLocation spriteLocation;

        private TextureAtlasSprite sprite;
        private DataMetadataSection extraData;
        private boolean hasCalled;

        private SpriteHolder(ResourceLocation spriteLocation) {
            this.spriteLocation = spriteLocation;
        }

        private void refresh(
                Function<ResourceLocation, TextureAtlasSprite> sprites
        ) {
            extraData = null;
            sprite = sprites.apply(spriteLocation);
            hasCalled = false;
        }

        private TextureAtlasSprite getSpriteChecking() {
            Function<ResourceLocation, TextureAtlasSprite> sprites =
                    Minecraft.getInstance().getTextureAtlas(
                            InventoryMenu.BLOCK_ATLAS
                    );

            TextureAtlasSprite missing =
                    sprites.apply(MissingTextureAtlasSprite.getLocation());

            if (sprite == null || sprite == missing) {
                TextureAtlasSprite resolved = sprites.apply(spriteLocation);

                if (resolved != missing) {
                    sprite = resolved;
                    extraData = null;
                    hasCalled = false;
                }
            }

            if (sprite == null || sprite == missing) {
                if (!hasCalled) {
                    hasCalled = true;

                    String warning =
                            "[lib.sprite.holder] Could not resolve sprite "
                                    + spriteLocation;

                    if (DEBUG) {
                        BCLog.logger.warn(warning, new Throwable());
                    } else {
                        BCLog.logger.warn(warning);
                    }
                }

                return missing;
            }

            return sprite;
        }
        
        public TextureAtlasSprite getSprite() {
            return getSpriteChecking();
        }

        @Override
        public double getInterpU(double u) {
            TextureAtlasSprite current = getSpriteChecking();

            return current == null
                    ? u
                    : current.getU(u);
        }

        @Override
        public double getInterpV(double v) {
            TextureAtlasSprite current = getSpriteChecking();

            return current == null
                    ? v
                    : current.getV(v);
        }

        @Override
        public void bindTexture() {
            SpriteUtil.bindBlockTextureMap();
        }

        public DataMetadataSection getExtraData(boolean samePack) {
            if (extraData == null) {
                ResourceLocation actualLocation =
                        SpriteUtil.transformLocation(spriteLocation);

                extraData = MetadataLoader.getData(actualLocation, samePack);
            }

            if (extraData == null) {
                extraData = new DataMetadataSection(new JsonObject());
            }

            return extraData;
        }
    }
}
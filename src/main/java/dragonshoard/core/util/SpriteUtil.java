package dragonshoard.core.util;


import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

import com.mojang.blaze3d.systems.RenderSystem;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.BCLibSprites;
import dragonshoard.core.client.sprite.SpriteRaw;

public final class SpriteUtil {

    private static final ResourceLocation LOCATION_SKIN_LOADING =
            new ResourceLocation("skin", "loading");

    private static final Map<GameProfile, ResourceLocation> CACHED = new HashMap<>();
    private static final Set<GameProfile> PENDING = new HashSet<>();

    private SpriteUtil() {
    }

    public static void bindBlockTextureMap() {
        bindTexture(TextureAtlas.LOCATION_BLOCKS);
    }

    public static void bindTexture(String identifier) {
        bindTexture(new ResourceLocation(identifier));
    }

    public static void bindTexture(ResourceLocation identifier) {
        RenderSystem.setShaderTexture(0, identifier);
    }

    public static ResourceLocation transformLocation(ResourceLocation location) {
        return new ResourceLocation(
                location.getNamespace(),
                "textures/" + location.getPath() + ".png"
        );
    }

    @Nullable
    public static ResourceLocation getSkinSpriteLocation(GameProfile profile) {
        ResourceLocation location = getSkinSpriteLocation0(profile);
        return location == LOCATION_SKIN_LOADING ? null : location;
    }

    @Nullable
    private static ResourceLocation getSkinSpriteLocation0(@Nullable GameProfile profile) {
        if (profile == null) {
            return null;
        }

        ResourceLocation cached = CACHED.get(profile);
        if (cached != null) {
            return cached;
        }

        if (PENDING.add(profile)) {
            SkullBlockEntity.updateGameprofile(profile, resolvedProfile -> {
                Minecraft minecraft = Minecraft.getInstance();

                try {
                    Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures =
                            minecraft.getSkinManager().getInsecureSkinInformation(resolvedProfile);

                    MinecraftProfileTexture skin =
                            textures.get(MinecraftProfileTexture.Type.SKIN);

                    ResourceLocation location = skin == null
                            ? null
                            : minecraft.getSkinManager().registerTexture(
                                    skin,
                                    MinecraftProfileTexture.Type.SKIN
                            );

                    CACHED.put(profile, location);
                } catch (RuntimeException exception) {
                    CACHED.put(profile, null);
                    exception.printStackTrace();
                } finally {
                    PENDING.remove(profile);
                }
            });
        }

        return LOCATION_SKIN_LOADING;
    }

    public static ISprite getFaceSprite(GameProfile profile) {
        if (profile == null) {
            return BCLibSprites.HELP;
        }

        ResourceLocation location = getSkinSpriteLocation0(profile);

        if (location == null) {
            return BCLibSprites.LOCK;
        }

        return new SpriteRaw(location, 8.0D, 8.0D, 8.0D, 8.0D, 64.0D);
    }

    @Nullable
    public static ISprite getFaceOverlaySprite(GameProfile profile) {
        if (profile == null) {
            return null;
        }

        ResourceLocation location = getSkinSpriteLocation0(profile);

        if (location == null) {
            return null;
        }

        return new SpriteRaw(location, 40.0D, 8.0D, 8.0D, 8.0D, 64.0D);
    }

    public static TextureAtlasSprite missingSprite() {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(MissingTextureAtlasSprite.getLocation());
    }
}
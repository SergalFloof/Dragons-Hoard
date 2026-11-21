package dragonshoard.binnie.core.resource;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.core.gui.IBinnieSprite;
import dragonshoard.forestry.core.AbstractMod;

import com.google.common.base.Preconditions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class BinnieSprite extends BinnieResource implements IBinnieSprite {

    @Nullable
    private TextureAtlasSprite sprite;

    public BinnieSprite(
        AbstractMod mod,
        ResourceType type,
        String path
    ) {
        this(mod.getModId(), type, path);
    }

    public BinnieSprite(
        String modId,
        ResourceType type,
        String path
    ) {
        super(modId, type, path);
        this.sprite = null;

        Binnie.RESOURCE.registerSprite(this);
    }

    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSprite() {
        Preconditions.checkState(
            sprite != null,
            "Tried to get sprite before it is registered."
        );

        return sprite;
    }

    @OnlyIn(Dist.CLIENT)
    public void registerSprites() {
        TextureAtlas textureAtlas =
            Minecraft.getInstance().getModelManager().getAtlas(
                net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS
            );

        sprite = textureAtlas.getSprite(getResourceLocation());
    }
}
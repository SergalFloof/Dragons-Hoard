
package dragonshoard.forestry.core.models;

import java.util.Objects;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DefaultTextureGetter implements Function<ResourceLocation, TextureAtlasSprite> {

    public static final DefaultTextureGetter INSTANCE = new DefaultTextureGetter();

    private DefaultTextureGetter() {
    }

    @Override
    public TextureAtlasSprite apply(ResourceLocation location) {
        Objects.requireNonNull(location, "Texture location cannot be null");

        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(location);
    }
}

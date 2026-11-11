
package dragonshoard.forestry.arboriculture.genetics;

import java.util.Locale;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.EnumForestryWoodType;
import dragonshoard.forestry.api.arboriculture.IWoodProvider;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.ITextureManager;
import dragonshoard.forestry.core.config.Constants;

@Deprecated
public class WoodProvider implements IWoodProvider {

    private final String name;
    private final EnumForestryWoodType woodType;

    @OnlyIn(Dist.CLIENT)
    private TextureAtlasSprite woodTop;

    @OnlyIn(Dist.CLIENT)
    private TextureAtlasSprite woodBark;

    public WoodProvider(EnumForestryWoodType woodType) {
        this.name = woodType.toString().toLowerCase(Locale.ENGLISH);
        this.woodType = woodType;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerSprites(Item item, ITextureManager manager) {
        woodTop = manager.registerGuiSprite(
                new ResourceLocation(
                        Constants.MOD_ID,
                        "blocks/wood/heart." + name
                )
        );

        woodBark = manager.registerGuiSprite(
                new ResourceLocation(
                        Constants.MOD_ID,
                        "blocks/wood/bark." + name
                )
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSprite(boolean isTop) {
        return isTop ? woodTop : woodBark;
    }

    @Override
    public ItemStack getWoodStack() {
        return TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.LOG,
                false
        );
    }
}


package dragonshoard.arboretum.arboriculture.genetics;

import java.util.Locale;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.api.arboriculture.IWoodProvider;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.api.core.ITextureManager;
import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@Deprecated
public class WoodProvider implements IWoodProvider {

    private final String name;
    private final EnumForestryWoodType woodType;

    @OnlyIn(Dist.CLIENT)
    private TextureAtlasSprite woodTop;

    @OnlyIn(Dist.CLIENT)
    private TextureAtlasSprite woodBark;

    @Deprecated
	public WoodProvider(EnumForestryWoodType woodType) {
        this.name = woodType.toString().toLowerCase(Locale.ENGLISH);
        this.woodType = woodType;
    }

    @Deprecated
	@Override
    @OnlyIn(Dist.CLIENT)
    public void registerSprites(Item item, ITextureManager manager) {
    	woodTop = manager.registerGuiSprite(
    	        new ResourceLocation(
    	                Constants.ASSETS,
    	                "block/wood/heart." + name
    	        )
    	);

    	woodBark = manager.registerGuiSprite(
    	        new ResourceLocation(
    	                Constants.ASSETS,
    	                "block/wood/bark." + name
    	        )
    	);
    }

    @Deprecated
	@Override
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSprite(boolean isTop) {
        return isTop ? woodTop : woodBark;
    }

    @Deprecated
	@Override
    public ItemStack getWoodStack() {
        return TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.LOG,
                false
        );
    }
}


package dragonshoard.forestry.arboriculture.genetics;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IWoodProvider;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.ITextureManager;

@Deprecated
public class WoodProviderVanilla implements IWoodProvider {

    private final EnumVanillaWoodType woodType;

    @OnlyIn(Dist.CLIENT)
    private TextureAtlasSprite woodTop;

    @OnlyIn(Dist.CLIENT)
    private TextureAtlasSprite woodBark;

    public WoodProviderVanilla(EnumVanillaWoodType woodType) {
        this.woodType = woodType;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerSprites(Item item, ITextureManager manager) {
        String name;

        switch (woodType) {
            case OAK:
                name = "oak";
                break;
            case SPRUCE:
                name = "spruce";
                break;
            case BIRCH:
                name = "birch";
                break;
            case JUNGLE:
                name = "jungle";
                break;
            case ACACIA:
                name = "acacia";
                break;
            case DARK_OAK:
                name = "dark_oak";
                break;
            default:
                return;
        }

        woodTop = manager.registerGuiSprite(
                new ResourceLocation(
                        "minecraft",
                        "block/" + name + "_log_top"
                )
        );

        woodBark = manager.registerGuiSprite(
                new ResourceLocation(
                        "minecraft",
                        "block/" + name + "_log"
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

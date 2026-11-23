
package dragonshoard.binnie.extratrees.wood.planks;

import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.design.IDesignMaterial;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IPlankType extends IDesignMaterial {

    String getDescription();

    IWoodType getWoodType();

    String getPlankTextureName();

    @OnlyIn(Dist.CLIENT)
    TextureAtlasSprite getSprite();
}

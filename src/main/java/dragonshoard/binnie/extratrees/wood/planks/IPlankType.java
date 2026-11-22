package dragonshoard.binnie.extratrees.wood.planks;

import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.design.api.IDesignMaterial;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IPlankType extends IDesignMaterial {
	String getDescription();

	IWoodType getWoodType();

	String getPlankTextureName();

	@SideOnly(Side.CLIENT)
	TextureAtlasSprite getSprite();

	@SideOnly(Side.CLIENT)
	void registerSprites(TextureMap map);
}

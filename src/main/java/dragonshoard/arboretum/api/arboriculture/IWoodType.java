package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.util.StringRepresentable;

/**
 * @see EnumForestryWoodType
 * @see EnumVanillaWoodType
 */
public interface IWoodType extends StringRepresentable {
	int getMetadata();

	float getHardness();

	String getPlankTexture();

	String getDoorLowerTexture();

	String getDoorUpperTexture();

	String getBarkTexture();

	String getHeartTexture();
}
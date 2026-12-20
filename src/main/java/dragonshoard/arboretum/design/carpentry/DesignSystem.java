
package dragonshoard.arboretum.design.carpentry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.CarpentryManager;
import dragonshoard.arboretum.api.design.DesignAPI;
import dragonshoard.arboretum.api.design.IDesignMaterial;
import dragonshoard.arboretum.api.design.IDesignSystem;
import dragonshoard.arboretum.api.design.IPattern;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.design.EnumPattern;
import dragonshoard.arboretum.factory.items.FactoryItems;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public enum DesignSystem implements IDesignSystem {
	Wood,
	Glass;

	private final Map<Integer, TextureAtlasSprite> primary;
	private final Map<Integer, TextureAtlasSprite> secondary;

	DesignSystem() {
		this.primary = new HashMap<>();
		this.secondary = new HashMap<>();
		DesignAPI.manager.registerDesignSystem(this);
	}

	@Override
	public IDesignMaterial getDefaultMaterial() {
	    return switch (this) {
	        case Glass -> GlassType.get(0);
	        case Wood -> CarpentryWoodMaterial.FIR;
	    };
	}

	@Override
	public IDesignMaterial getDefaultMaterial2() {
	    return switch (this) {
	        case Glass -> GlassType.get(1);
	        case Wood -> CarpentryWoodMaterial.WHITEBEAM;
	    };
	}

	@Override
	@Nullable
	public IDesignMaterial getMaterial(int id) {
		return switch (this) {
		case Glass -> GlassType.get(id);
		case Wood -> CarpentryManager.carpentryInterface.getWoodMaterial(id);
		};
	}

	@Override
	public int getMaterialIndex(IDesignMaterial material) {
		return switch (this) {
		case Glass -> GlassType.getIndex(material);
		case Wood -> CarpentryManager.carpentryInterface.getCarpentryWoodIndex(material);
		};
	}

	public String getTexturePath() {
		return switch (this) {
		case Glass -> "glass";
		case Wood -> "patterns";
		};
	}

	@Override
	@Nullable
	public IDesignMaterial getMaterial(ItemStack stack) {
		return switch (this) {
		case Glass -> GlassType.get(stack);
		case Wood -> CarpentryManager.carpentryInterface.getWoodMaterial(stack);
		};
	}

	@Override
	public ItemStack getAdhesive() {
		return switch (this) {
		case Glass -> FactoryItems.GLASS_FITTING.get(1);
		case Wood -> FactoryItems.WOOD_WAX.get(1);
		};
	}

	@Override
	@Nullable
	@OnlyIn(Dist.CLIENT)
	public TextureAtlasSprite getPrimarySprite(IPattern pattern) {
		return primary.get(pattern.getIndex());
	}

	@Override
	@Nullable
	@OnlyIn(Dist.CLIENT)
	public TextureAtlasSprite getSecondarySprite(IPattern pattern) {
		return secondary.get(pattern.getIndex());
	}


	@Override
	@OnlyIn(Dist.CLIENT)
	public void registerSprites() {
		Function<ResourceLocation, TextureAtlasSprite> textureAtlas =
				Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

		for (EnumPattern pattern : EnumPattern.values()) {
			ResourceLocation primaryLocation = new ResourceLocation(
					getModId(),
					"block/" + getTexturePath() + '/'
					+ pattern.toString().toLowerCase() + ".0"
					);

			ResourceLocation secondaryLocation = new ResourceLocation(
					getModId(),
					"block/" + getTexturePath() + '/'
					+ pattern.toString().toLowerCase() + ".1"
					);

			this.primary.put(
					pattern.ordinal(),
					textureAtlas.apply(primaryLocation)
					);

			this.secondary.put(
					pattern.ordinal(),
					textureAtlas.apply(secondaryLocation)
					);
		}
	}


	/**
	 * Resolve the carpentry pattern sprites after the block atlas has stitched.
	 * The matching locations are declared in the block atlas definition.
	 */
	@OnlyIn(Dist.CLIENT)
	public void resolveSprites(TextureAtlas atlas) {
		for (EnumPattern pattern : EnumPattern.values()) {
			String basePath = "block/" + getTexturePath() + '/'
					+ pattern.toString().toLowerCase();

			ResourceLocation primaryLocation = new ResourceLocation(
					getModId(), basePath + ".0"
			);
			ResourceLocation secondaryLocation = new ResourceLocation(
					getModId(), basePath + ".1"
			);

			this.primary.put(
					pattern.getIndex(),
					atlas.getSprite(primaryLocation)
			);
			this.secondary.put(
					pattern.getIndex(),
					atlas.getSprite(secondaryLocation)
			);
		}
	}


	public String getModId() {
	    return Constants.ASSETS;
	}
}

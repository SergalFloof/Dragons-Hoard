package dragonshoard.arboretum.api.design;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public interface IDesignSystem {
	@Nullable
	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getPrimarySprite(final IPattern pattern);

	@Nullable
	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getSecondarySprite(final IPattern pattern);

	@OnlyIn(Dist.CLIENT)
	void registerSprites();

	IDesignMaterial getDefaultMaterial();

	@Nullable
	IDesignMaterial getMaterial(final int p0);

	int getMaterialIndex(final IDesignMaterial p0);

	IDesignMaterial getDefaultMaterial2();

	ItemStack getAdhesive();

	@Nullable
	IDesignMaterial getMaterial(final ItemStack p0);
}

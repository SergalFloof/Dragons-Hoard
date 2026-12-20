package dragonshoard.arboretum.api.core.gui;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IForestrySprite {
	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getSprite();
}

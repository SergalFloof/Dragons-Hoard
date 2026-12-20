package dragonshoard.arboretum.api.core.gui;


import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ITexture {
	IArea getArea();

	IBorder getBorder();

	@OnlyIn(Dist.CLIENT)
	ResourceLocation getResourceLocation();

	IBorder getTotalPadding();

	int width();

	int height();

	ITexture crop(Alignment anchor, int dist);

	ITexture crop(IBorder crop);
}

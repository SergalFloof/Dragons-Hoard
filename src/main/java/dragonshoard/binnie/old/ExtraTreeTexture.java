package binnie.extratrees.core;

import binnie.core.Binnie;
import binnie.core.resource.BinnieResource;
import binnie.core.resource.IBinnieTexture;
import binnie.core.resource.ResourceType;
import binnie.extratrees.ExtraTrees;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public enum ExtraTreeTexture implements IBinnieTexture {
	GUI(ResourceType.GUI, "gui");

	private final String texture;
	private final ResourceType type;

	@OnlyIn(Dist.CLIENT)
	@Nullable
	private BinnieResource resource;

	ExtraTreeTexture(final ResourceType base, final String texture) {
		this.texture = texture;
		this.type = base;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public BinnieResource getTexture() {
		if (resource == null) {
			resource = Binnie.RESOURCE.getPNG(ExtraTrees.instance, this.type, this.texture);
		}
		return resource;
	}

}

package dragonshoard.forestry.genetics.core;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.render.ForestryResource;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.core.render.ResourceType;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.core.render.ForestrySprite;
import dragonshoard.binnie.core.resource.IForestryTexture;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public enum GeneticsTexture implements IForestryTexture {
	GUI_PROCESS(ResourceType.GUI, "process"),
	GUI_PROCESS_2(ResourceType.GUI, "process2"),
	GUI_PROCESS_3(ResourceType.GUI, "process3"),
	;

	public static ForestrySprite dnaIcon;

	private final String texture;
	private final ResourceType type;

	@SideOnly(Side.CLIENT)
	@Nullable
	private ForestryResource resource;

	GeneticsTexture(ResourceType base, String texture) {
		this.texture = texture;
		type = base;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ForestryResource getTexture() {
		if (resource == null) {
			resource = ForestryResourceManager.getInstance().getPNG(Genetics.instance, type, texture);
		}
		return resource;
	}

}

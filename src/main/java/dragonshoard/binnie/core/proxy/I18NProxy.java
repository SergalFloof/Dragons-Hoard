package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.ModId;
import net.minecraft.resources.ResourceLocation;


public interface I18NProxy {
	String localiseOrBlank(String key);

	String localise(String key);

	String localise(ModId modId, String path, Object... format);

	String localise(ResourceLocation key);

	boolean canLocalise(String key);

	String localise(String key, Object... format);

	String localise(ResourceLocation key, Object... format);
}

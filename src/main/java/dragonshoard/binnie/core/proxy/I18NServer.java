package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.ModId;
import dragonshoard.binnie.core.util.Log;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.IllegalFormatException;

@OnlyIn(Dist.DEDICATED_SERVER)
public class I18NServer implements I18NProxy {

    @Override
    public String localiseOrBlank(String key) {
        String translation = localise(key);
        return translation.equals(key) ? "" : translation;
    }

    @Override
    public String localise(String key) {
        return key;
    }

    @Override
    public String localise(ModId modId, String path, Object... format) {
        return localise(modId.getDomain() + "." + path, format);
    }

    @Override
    public String localise(ResourceLocation key) {
        return localise(key.getNamespace() + "." + key.getPath());
    }

    @Override
    public boolean canLocalise(String key) {
        return false;
    }

    @Override
    public String localise(String key, Object... format) {
        try {
            return String.format(key, format);
        } catch (IllegalFormatException e) {
            String errorMessage = "Format error: " + key;
            Log.error(errorMessage, e);
            return errorMessage;
        }
    }

    @Override
    public String localise(ResourceLocation key, Object... format) {
        return localise(key.getNamespace() + "." + key.getPath(), format);
    }
}
package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.ModId;
import dragonshoard.binnie.core.util.Log;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.loading.FMLEnvironment;

@OnlyIn(Dist.CLIENT)
public class I18NClient implements I18NProxy {

    private final boolean devEnvironment = !FMLEnvironment.production;

    @Override
    public String localiseOrBlank(String key) {
        String translation = localise(key);
        return translation.equals(key) ? "" : translation;
    }

    @Override
    public String localise(String key) {
        if (I18n.exists(key)) {
            return I18n.get(key);
        }

        if (devEnvironment) {
            Log.warning("Key not localized: " + key);
        }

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
        return I18n.exists(key);
    }

    @Override
    public String localise(String key, Object... format) {
        if (I18n.exists(key)) {
            return I18n.get(key, format);
        }

        if (devEnvironment) {
            Log.warning("Key(format) not localized: " + key);
        }

        return key;
    }

    @Override
    public String localise(ResourceLocation key, Object... format) {
        return localise(key.getNamespace() + "." + key.getPath(), format);
    }
}
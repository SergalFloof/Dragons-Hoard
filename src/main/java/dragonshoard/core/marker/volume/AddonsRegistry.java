
package dragonshoard.core.marker.volume;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;

public enum AddonsRegistry {

    INSTANCE;

    private final Map<ResourceLocation, Class<? extends Addon>> addonClasses =
            new HashMap<>();

    public void register(
            ResourceLocation name,
            Class<? extends Addon> clazz
    ) {
        if (!addonClasses.containsKey(name)) {
            addonClasses.put(name, clazz);
        }
    }

    public Class<? extends Addon> getClassByName(ResourceLocation name) {
        return addonClasses.get(name);
    }

    public ResourceLocation getNameByClass(
            Class<? extends Addon> clazz
    ) {
        return addonClasses.entrySet()
                .stream()
                .filter(entry -> entry.getValue().equals(clazz))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }
}

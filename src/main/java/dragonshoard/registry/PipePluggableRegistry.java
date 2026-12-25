
package dragonshoard.registry;

import java.util.HashMap;
import java.util.Map;

import dragonshoard.api.pipes.pluggable.IPluggableRegistry;
import dragonshoard.api.pipes.pluggable.PluggableDefinition;
import net.minecraft.resources.ResourceLocation;

public enum PipePluggableRegistry implements IPluggableRegistry {
    INSTANCE;

    private final Map<ResourceLocation, PluggableDefinition> definitions =
            new HashMap<>();

    @Override
    public void register(
            ResourceLocation identifier,
            PluggableDefinition definition
    ) {
        if (identifier == null || definition == null) {
            throw new IllegalArgumentException(
                    "Pluggable identifier and definition cannot be null."
            );
        }

        definitions.put(identifier, definition);
    }

    @Override
    public PluggableDefinition getDefinition(ResourceLocation identifier) {
        return definitions.get(identifier);
    }
}

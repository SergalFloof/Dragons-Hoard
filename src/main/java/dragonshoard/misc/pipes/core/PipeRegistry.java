
package dragonshoard.misc.pipes.core;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import dragonshoard.api.core.InvalidInputDataException;
import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.api.pipes.core.IPipeRegistry;
import dragonshoard.api.pipes.core.PipeDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public enum PipeRegistry implements IPipeRegistry {
    INSTANCE;

    private final Map<ResourceLocation, PipeDefinition> definitions =
            new HashMap<>();

    private final Map<PipeDefinition, IItemPipe> pipeItems =
            new IdentityHashMap<>();

    @Override
    public void registerPipe(PipeDefinition definition) {
        if (definition == null) {
            throw new NullPointerException("definition");
        }

        definitions.put(definition.identifier, definition);
    }

    @Override
    public void setItemForPipe(
            PipeDefinition definition,
            @Nullable IItemPipe item
    ) {
        if (definition == null) {
            throw new NullPointerException("definition");
        }

        if (item == null) {
            pipeItems.remove(definition);
        } else {
            pipeItems.put(definition, item);
        }
    }

    @Override
    public IItemPipe getItemForPipe(PipeDefinition definition) {
        return pipeItems.get(definition);
    }

    @Override
    @Nullable
    public PipeDefinition getDefinition(ResourceLocation identifier) {
        return definitions.get(identifier);
    }

    public PipeDefinition loadDefinition(String identifier)
            throws InvalidInputDataException {
        ResourceLocation location = ResourceLocation.tryParse(identifier);

        PipeDefinition definition =
                location == null ? null : getDefinition(location);

        if (definition == null) {
            throw new InvalidInputDataException(
                    "Unknown pipe definition " + identifier
            );
        }

        return definition;
    }

    @Override
    public Iterable<PipeDefinition> getAllRegisteredPipes() {
        return ImmutableList.copyOf(definitions.values());
    }

    @Override
    public IItemPipe createItemForPipe(PipeDefinition definition) {
        throw new UnsupportedOperationException(
                "Pipe items must be registered through ItemReg."
        );
    }

    @Override
    public IItemPipe createUnnamedItemForPipe(
            PipeDefinition definition,
            Consumer<Item> postCreate
    ) {
        throw new UnsupportedOperationException(
                "Pipe items must be registered through ItemReg."
        );
    }
}

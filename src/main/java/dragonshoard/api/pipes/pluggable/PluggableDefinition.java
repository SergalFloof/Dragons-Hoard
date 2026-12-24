package dragonshoard.api.pipes.pluggable;

import javax.annotation.Nullable;

import dragonshoard.api.core.InvalidInputDataException;
import dragonshoard.api.pipes.core.IPipeHolder;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class PluggableDefinition {

    public final ResourceLocation identifier;
    public final IPluggableNetLoader loader;
    public final IPluggableNbtReader reader;

    @Nullable
    public final IPluggableCreator creator;

    public PluggableDefinition(
            ResourceLocation identifier,
            IPluggableNbtReader reader,
            IPluggableNetLoader loader
    ) {
        this.identifier = identifier;
        this.reader = reader;
        this.loader = loader;
        this.creator = null;
    }

    public PluggableDefinition(
            ResourceLocation identifier,
            @Nullable IPluggableCreator creator
    ) {
        this.identifier = identifier;
        this.reader = creator;
        this.loader = creator;
        this.creator = creator;
    }

    public PipePluggable readFromNbt(
            IPipeHolder holder,
            Direction side,
            CompoundTag nbt
    ) {
        return reader.readFromNbt(this, holder, side, nbt);
    }

    public PipePluggable loadFromBuffer(
            IPipeHolder holder,
            Direction side,
            FriendlyByteBuf buffer
    ) throws InvalidInputDataException {
        return loader.loadFromBuffer(this, holder, side, buffer);
    }

    @FunctionalInterface
    public interface IPluggableCreator
            extends IPluggableNbtReader, IPluggableNetLoader {

        default PipePluggable loadFromBuffer(
                PluggableDefinition definition,
                IPipeHolder holder,
                Direction side,
                FriendlyByteBuf buffer
        ) {
            return createSimplePluggable(definition, holder, side);
        }

        default PipePluggable readFromNbt(
                PluggableDefinition definition,
                IPipeHolder holder,
                Direction side,
                CompoundTag nbt
        ) {
            return createSimplePluggable(definition, holder, side);
        }

        PipePluggable createSimplePluggable(
                PluggableDefinition definition,
                IPipeHolder holder,
                Direction side
        );
    }

    @FunctionalInterface
    public interface IPluggableNetLoader {

        PipePluggable loadFromBuffer(
                PluggableDefinition definition,
                IPipeHolder holder,
                Direction side,
                FriendlyByteBuf buffer
        ) throws InvalidInputDataException;
    }

    @FunctionalInterface
    public interface IPluggableNbtReader {

        PipePluggable readFromNbt(
                PluggableDefinition definition,
                IPipeHolder holder,
                Direction side,
                CompoundTag nbt
        );
    }
}
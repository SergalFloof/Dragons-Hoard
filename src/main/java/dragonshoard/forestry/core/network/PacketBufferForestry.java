package dragonshoard.forestry.core.network;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.List;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.core.climate.AbsentClimateState;
import dragonshoard.forestry.core.climate.ClimateStateHelper;

import io.netty.buffer.ByteBuf;

public class PacketBufferForestry extends FriendlyByteBuf {

    public PacketBufferForestry(ByteBuf wrapped) {
        super(wrapped);
    }

    public String readString() {
        return super.readUtf(1024);
    }

    public void writeItemStacks(NonNullList<ItemStack> itemStacks) {
        writeVarInt(itemStacks.size());
        for (ItemStack stack : itemStacks) {
            writeItem(stack);
        }
    }

    public NonNullList<ItemStack> readItemStacks() {
        int stackCount = readVarInt();
        NonNullList<ItemStack> itemStacks =
                NonNullList.withSize(stackCount, ItemStack.EMPTY);

        for (int i = 0; i < stackCount; i++) {
            itemStacks.set(i, readItem());
        }

        return itemStacks;
    }

    public void writeInventory(Container inventory) {
        int size = inventory.getContainerSize();
        writeVarInt(size);

        for (int i = 0; i < size; i++) {
            writeItem(inventory.getItem(i));
        }
    }

    public void readInventory(Container inventory) throws IOException {
        int size = readVarInt();

        for (int i = 0; i < size && i < inventory.getContainerSize(); i++) {
            inventory.setItem(i, readItem());
        }

        for (int i = inventory.getContainerSize(); i < size; i++) {
            readItem();
        }
    }

    public void writeFluidStack(@Nullable FluidStack fluidStack) {
        if (fluidStack == null || fluidStack.isEmpty()) {
            writeVarInt(-1);
        } else {
            writeVarInt(fluidStack.getAmount());
            writeResourceLocation(ForgeRegistries.FLUIDS.getKey(fluidStack.getFluid()));
        }
    }

    @Nullable
    public FluidStack readFluidStack() {
        int amount = readVarInt();

        if (amount <= 0) {
            return null;
        }

        var fluidId = readResourceLocation();
        var fluid = ForgeRegistries.FLUIDS.getValue(fluidId);

        if (fluid == null) {
            return null;
        }

        return new FluidStack(fluid, amount);
    }

    public void writeEntityById(Entity entity) {
        writeVarInt(entity.getId());
    }

    @Nullable
    public Entity readEntityById(Level level) {
        int entityId = readVarInt();
        return level.getEntity(entityId);
    }

    public <T extends Enum<T>> void writeEnum(T enumValue, T[] enumValues) {
        if (enumValues.length <= 256) {
            writeByte(enumValue.ordinal());
        } else {
            writeVarInt(enumValue.ordinal());
        }
    }

    public <T extends Enum<T>> T readEnum(T[] enumValues) {
        int ordinal = enumValues.length <= 256 ? readUnsignedByte() : readVarInt();

        if (ordinal < 0 || ordinal >= enumValues.length) {
            throw new IllegalArgumentException("Invalid enum ordinal: " + ordinal);
        }

        return enumValues[ordinal];
    }

    public void writeStreamable(@Nullable Object object) {
        if (object instanceof IStreamable streamable) {
            writeBoolean(true);
            streamable.writeData(this);
        } else {
            writeBoolean(false);
        }
    }

    public void writeStreamable(@Nullable IStreamable streamable) {
        if (streamable != null) {
            writeBoolean(true);
            streamable.writeData(this);
        } else {
            writeBoolean(false);
        }
    }

    @Nullable
    public <T extends IStreamable> T readStreamable(IStreamableFactory<T> factory)
            throws IOException {
        return readBoolean() ? factory.create(this) : null;
    }

    public <T extends IStreamable> void writeStreamables(
            @Nullable List<T> streamables) {
        if (streamables == null) {
            writeVarInt(0);
            return;
        }

        writeVarInt(streamables.size());
        for (T streamable : streamables) {
            writeStreamable(streamable);
        }
    }

    public <T extends IStreamable> void readStreamables(
            List<T> outputList,
            IStreamableFactory<T> factory) throws IOException {
        outputList.clear();
        int length = readVarInt();

        for (int i = 0; i < length; i++) {
            T streamable = readStreamable(factory);
            if (streamable != null) {
                outputList.add(streamable);
            }
        }
    }

    public interface IStreamableFactory<T extends IStreamable> {
        T create(PacketBufferForestry data) throws IOException;
    }

    public void writeClimateState(IClimateState climateState) {
        if (climateState.isPresent()) {
            writeBoolean(true);
            writeFloat(climateState.getTemperature());
            writeFloat(climateState.getHumidity());
            writeBoolean(climateState.isMutable());
        } else {
            writeBoolean(false);
        }
    }

    public IClimateState readClimateState() {
        if (readBoolean()) {
            float temperature = readFloat();
            float humidity = readFloat();
            boolean mutable = readBoolean();
            return ClimateStateHelper.of(temperature, humidity, mutable);
        }

        return AbsentClimateState.INSTANCE;
    }
}
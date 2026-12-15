package dragonshoard.core.network;

import java.io.IOException;

import javax.annotation.Nullable;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

public class CorePacketBuffer extends FriendlyByteBuf {
	
	public CorePacketBuffer(ByteBuf wrapped) {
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

}

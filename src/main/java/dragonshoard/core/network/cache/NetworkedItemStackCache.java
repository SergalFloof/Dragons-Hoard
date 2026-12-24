package dragonshoard.core.network.cache;

import java.util.Objects;

import dragonshoard.core.network.PacketBufferBC;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import net.minecraft.world.item.ItemStack;

public class NetworkedItemStackCache extends NetworkedObjectCache<ItemStack> {

    public NetworkedItemStackCache() {
        super(ItemStack.EMPTY);
    }

    @Override
    protected Object2IntMap<ItemStack> createObject2IntMap() {
        return new Object2IntOpenCustomHashMap<>(
                new Hash.Strategy<ItemStack>() {

                    @Override
                    public int hashCode(ItemStack stack) {
                        if (stack == null || stack.isEmpty()) {
                            return 0;
                        }

                        return Objects.hash(
                                stack.getItem(),
                                stack.getTag()
                        );
                    }

                    @Override
                    public boolean equals(ItemStack first, ItemStack second) {
                        if (first == null || second == null) {
                            return first == second;
                        }

                        if (first.isEmpty() || second.isEmpty()) {
                            return first.isEmpty() && second.isEmpty();
                        }

                        return ItemStack.isSameItemSameTags(
                                first,
                                second
                        );
                    }
                }
        );
    }

    @Override
    protected ItemStack copyOf(ItemStack object) {
        return object == null
                ? ItemStack.EMPTY
                : object.copyWithCount(1);
    }

    @Override
    protected void writeObject(ItemStack object, PacketBufferBC buffer) {
        buffer.writeItem(
                object == null ? ItemStack.EMPTY : object.copyWithCount(1)
        );
    }

    @Override
    protected ItemStack readObject(PacketBufferBC buffer) {
        ItemStack stack = buffer.readItem();

        return stack.isEmpty()
                ? ItemStack.EMPTY
                : stack.copyWithCount(1);
    }

    @Override
    protected String getCacheName() {
        return "ItemStack";
    }
}
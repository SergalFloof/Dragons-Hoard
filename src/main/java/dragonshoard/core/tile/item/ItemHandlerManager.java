
package dragonshoard.core.tile.item;


import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dragonshoard.api.core.EnumPipePart;
import dragonshoard.core.util.InventoryUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;

public class ItemHandlerManager implements ICapabilityProvider, INBTSerializable<CompoundTag> {

    public final StackChangeCallback callback;

    public enum EnumAccess {
        NONE,
        PHANTOM,
        INSERT,
        EXTRACT,
        BOTH
    }

    private final List<IItemHandlerModifiable> handlersToDrop = new ArrayList<>();
    private final Map<EnumPipePart, Wrapper> wrappers = new EnumMap<>(EnumPipePart.class);
    private final Map<String, INBTSerializable<CompoundTag>> handlers = new HashMap<>();

    public ItemHandlerManager(StackChangeCallback defaultCallback) {
        this.callback = defaultCallback;

        for (EnumPipePart part : EnumPipePart.VALUES) {
            wrappers.put(part, new Wrapper());
        }
    }

    public <T extends INBTSerializable<CompoundTag> & IItemHandlerModifiable> T addInvHandler(
            String key,
            T handler,
            EnumAccess access,
            EnumPipePart... parts
    ) {
        if (parts == null) {
            parts = new EnumPipePart[0];
        }

        IItemHandlerModifiable external = handler;

        if (access == EnumAccess.NONE || access == EnumAccess.PHANTOM) {
            external = null;

            if (parts.length > 0) {
                throw new IllegalArgumentException(
                        "Completely useless to not allow access to multiple sides! Just don't pass any sides!"
                );
            }
        } else if (access == EnumAccess.EXTRACT) {
            external = new WrappedItemHandlerExtract(handler);
        } else if (access == EnumAccess.INSERT) {
            external = new WrappedItemHandlerInsert(handler);
        }

        if (external != null) {
            Set<EnumPipePart> visited = EnumSet.noneOf(EnumPipePart.class);

            for (EnumPipePart part : parts) {
                if (part == null) {
                    part = EnumPipePart.CENTER;
                }

                if (visited.add(part)) {
                    Wrapper wrapper = wrappers.get(part);
                    wrapper.handlers.add(external);
                    wrapper.genWrapper();
                }
            }
        }

        if (access != EnumAccess.PHANTOM) {
            handlersToDrop.add(handler);
        }

        handlers.put(key, handler);
        return handler;
    }

    public ItemHandlerSimple addInvHandler(
            String key,
            int size,
            EnumAccess access,
            EnumPipePart... parts
    ) {
        ItemHandlerSimple handler = new ItemHandlerSimple(size, callback);
        return addInvHandler(key, handler, access, parts);
    }

    public ItemHandlerSimple addInvHandler(
            String key,
            int size,
            StackInsertionChecker checker,
            EnumAccess access,
            EnumPipePart... parts
    ) {
        ItemHandlerSimple handler = new ItemHandlerSimple(size, callback);
        handler.setChecker(checker);
        return addInvHandler(key, handler, access, parts);
    }

    public ItemHandlerSimple addInvHandler(
            String key,
            int size,
            StackInsertionFunction insertionFunction,
            EnumAccess access,
            EnumPipePart... parts
    ) {
        ItemHandlerSimple handler = new ItemHandlerSimple(size, callback);
        handler.setInsertor(insertionFunction);
        return addInvHandler(key, handler, access, parts);
    }

    public ItemHandlerSimple addInvHandler(
            String key,
            int size,
            StackInsertionChecker checker,
            StackInsertionFunction insertionFunction,
            EnumAccess access,
            EnumPipePart... parts
    ) {
        ItemHandlerSimple handler = new ItemHandlerSimple(
                size,
                checker,
                insertionFunction,
                callback
        );
        return addInvHandler(key, handler, access, parts);
    }

    public void addDrops(NonNullList<ItemStack> toDrop) {
        for (IItemHandlerModifiable itemHandler : handlersToDrop) {
            InventoryUtil.addAll(itemHandler, toDrop);
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction facing
    ) {
        if (capability != ForgeCapabilities.ITEM_HANDLER) {
            return LazyOptional.empty();
        }

        Wrapper wrapper = wrappers.get(EnumPipePart.fromFacing(facing));

        if (wrapper == null || wrapper.combined == null) {
            return LazyOptional.empty();
        }

        @SuppressWarnings("unchecked")
        T handler = (T) wrapper.combined;

        return LazyOptional.of(() -> handler);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag nbt = new CompoundTag();

        for (Map.Entry<String, INBTSerializable<CompoundTag>> entry : handlers.entrySet()) {
            nbt.put(entry.getKey(), entry.getValue().serializeNBT());
        }

        return nbt;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        for (Map.Entry<String, INBTSerializable<CompoundTag>> entry : handlers.entrySet()) {
            String key = entry.getKey();

            if (nbt.contains(key, CompoundTag.TAG_COMPOUND)) {
                entry.getValue().deserializeNBT(nbt.getCompound(key));
            }
        }
    }

    private static class Wrapper {
        private final List<IItemHandlerModifiable> handlers = new ArrayList<>();
        private IItemHandlerModifiable combined;

        private void genWrapper() {
            if (handlers.size() == 1) {
                combined = handlers.get(0);
            } else if (!handlers.isEmpty()) {
                IItemHandlerModifiable[] array =
                        handlers.toArray(new IItemHandlerModifiable[0]);
                combined = new CombinedItemHandlerWrapper(array);
            }
        }
    }
}

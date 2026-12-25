
package dragonshoard.misc.facades.item;

import dragonshoard.api.facades.FacadeType;
import dragonshoard.api.facades.IFacade;
import dragonshoard.api.facades.IFacadeItem;
import dragonshoard.api.pipes.IItemPluggable;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.core.item.ItemBC_Neptune;
import dragonshoard.misc.facades.plug.FacadeBlockStateInfo;
import dragonshoard.misc.facades.plug.FacadeInstance;
import dragonshoard.misc.facades.plug.FacadeStateManager;
import dragonshoard.misc.facades.plug.PluggableFacade;
import dragonshoard.registry.FacadePlugs;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ItemPluggableFacade extends ItemBC_Neptune
    implements IItemPluggable, IFacadeItem {

    private static final String FACADE_TAG = "facade";

    public ItemPluggableFacade(String id) {
        super(id);
    }

    public ItemStack createItemStack(FacadeInstance facade) {
        ItemStack stack = new ItemStack(this);
        stack.getOrCreateTag().put(
            FACADE_TAG,
            facade.writeToNbt()
        );
        return stack;
    }

    public static FacadeInstance getStates(ItemStack stack) {
        if (stack.isEmpty()) {
            return FacadeInstance.createSingle(
                FacadeStateManager.defaultState,
                false
            );
        }

        CompoundTag tag = stack.getOrCreateTag();

        if ("basic".equalsIgnoreCase(tag.getString("preview"))) {
            return FacadeInstance.createSingle(
                FacadeStateManager.previewState,
                false
            );
        }

        // Convert the older direct "states" item format.
        if (!tag.contains(FACADE_TAG, CompoundTag.TAG_COMPOUND)
            && tag.contains("states", CompoundTag.TAG_LIST)) {

            ListTag states = tag.getList(
                "states",
                CompoundTag.TAG_COMPOUND
            );

            if (!states.isEmpty()) {
                CompoundTag facadeTag = new CompoundTag();
                facadeTag.put("states", states.copy());
                facadeTag.putBoolean(
                    "isHollow",
                    states.getCompound(0).getBoolean("isHollow")
                );

                tag.put(FACADE_TAG, facadeTag);
            }
        }

        return FacadeInstance.readFromNbt(
        	    tag.getCompound(FACADE_TAG),
        	    BuiltInRegistries.BLOCK.asLookup()
        	);
    }

    @Override
    public FacadeType getFacadeType(ItemStack stack) {
        return getStates(stack).getType();
    }

    @Override
    public ItemStack getFacadeForBlock(BlockState state) {
        FacadeBlockStateInfo info =
            FacadeStateManager.validFacadeStates.get(state);

        if (info == null) {
            return ItemStack.EMPTY;
        }

        return createItemStack(
            FacadeInstance.createSingle(info, false)
        );
    }

    @Override
    @Nullable
    public PipePluggable onPlace(
        ItemStack stack,
        IPipeHolder holder,
        Direction side,
        Player player,
        InteractionHand hand
    ) {
        FacadeInstance facade = getStates(stack);

        return new PluggableFacade(
        	FacadePlugs.facade,
            holder,
            side,
            facade
        );
    }

    @Override
    public ItemStack createFacadeStack(IFacade facade) {
        return createItemStack((FacadeInstance) facade);
    }

    @Override
    public IFacade getFacade(ItemStack stack) {
        return getStates(stack);
    }
}

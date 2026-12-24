package dragonshoard.misc.facades.plug;


import dragonshoard.core.world.SingleBlockAccess;
import dragonshoard.api.facades.IFacadeState;

import com.google.common.collect.ImmutableSet;

import java.util.Objects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class FacadeBlockStateInfo implements IFacadeState {

    public final BlockState state;
    public final ItemStack requiredStack;
    public final ImmutableSet<Property<?>> varyingProperties;
    public final boolean isTransparent;
    public final boolean isVisible;
    public final boolean[] isSideSolid = new boolean[6];

    public FacadeBlockStateInfo(
        BlockState state,
        ItemStack requiredStack,
        ImmutableSet<Property<?>> varyingProperties
    ) {
        this.state = Objects.requireNonNull(state, "state must not be null!");
        Objects.requireNonNull(state.getBlock(), "state.getBlock must not be null!");
        Objects.requireNonNull(
            state.getBlock().builtInRegistryHolder().key(),
            "state.getBlock registry key must not be null!"
        );

        this.requiredStack = Objects.requireNonNull(requiredStack);
        this.varyingProperties = Objects.requireNonNull(varyingProperties);
        this.isTransparent = !state.canOcclude();
        this.isVisible = !requiredStack.isEmpty();

        SingleBlockAccess access = new SingleBlockAccess(state);

        for (Direction side : Direction.values()) {
            this.isSideSolid[side.ordinal()] =
                state.isFaceSturdy(access, BlockPos.ZERO, side);
        }
    }

    public FacadePhasedState createPhased(
        net.minecraft.world.item.DyeColor activeColour
    ) {
        return new FacadePhasedState(this, activeColour);
    }

    @Override
    public BlockState getBlockState() {
        return state;
    }

    @Override
    public boolean isTransparent() {
        return isTransparent;
    }

    @Override
    public ItemStack getRequiredStack() {
        return requiredStack;
    }

    @Override
    public String toString() {
        return "StateInfo [id=" + System.identityHashCode(this)
            + ", block=" + state.getBlock()
            + ", state=" + state + "]";
    }
}
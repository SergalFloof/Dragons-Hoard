
package dragonshoard.misc.facades.plug;

import dragonshoard.api.BCModules;
import dragonshoard.api.facades.FacadeType;
import dragonshoard.api.facades.IFacade;
import dragonshoard.api.facades.IFacadePhasedState;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.api.pipes.pluggable.PluggableDefinition;
import dragonshoard.api.pipes.pluggable.PluggableModelKey;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.util.MathUtil;
import dragonshoard.misc.facades.client.model.key.KeyPlugFacade;
import dragonshoard.misc.pipes.client.model.key.KeyPlugBlocker;
import dragonshoard.registry.FacadeItems;



import io.netty.buffer.ByteBuf;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class PluggableFacade extends PipePluggable implements IFacade {

    private static final AABB[] BOXES = new AABB[6];

    static {
        double low = 0.0D;
        double lowUpper = 0.125D;
        double upperLower = 0.875D;
        double upper = 1.0D;

        BOXES[Direction.DOWN.ordinal()] =
            new AABB(low, low, low, upper, lowUpper, upper);

        BOXES[Direction.UP.ordinal()] =
            new AABB(low, upperLower, low, upper, upper, upper);

        BOXES[Direction.NORTH.ordinal()] =
            new AABB(low, low, low, upper, upper, lowUpper);

        BOXES[Direction.SOUTH.ordinal()] =
            new AABB(low, low, upperLower, upper, upper, upper);

        BOXES[Direction.WEST.ordinal()] =
            new AABB(low, low, low, lowUpper, upper, upper);

        BOXES[Direction.EAST.ordinal()] =
            new AABB(upperLower, low, low, upper, upper, upper);
    }

    public static final int SIZE = 2;

    public final FacadeInstance states;
    public final boolean isSideSolid;
    public int activeState;

    public PluggableFacade(
        PluggableDefinition definition,
        IPipeHolder holder,
        Direction side,
        FacadeInstance states
    ) {
        super(definition, holder, side);

        this.states = states;
        this.isSideSolid = states.areAllStatesSolid(side);
        this.activeState = 0;
    }

    public PluggableFacade(
        PluggableDefinition definition,
        IPipeHolder holder,
        Direction side,
        CompoundTag nbt
    ) {
        super(definition, holder, side);

        // Support the old format where facade states were stored directly.
        if (nbt.contains("states", CompoundTag.TAG_LIST)
            && !nbt.contains("facade", CompoundTag.TAG_COMPOUND)) {

            CompoundTag facadeTag = new CompoundTag();
            facadeTag.put("states", nbt.getList(
                "states",
                CompoundTag.TAG_COMPOUND
            ));

            boolean hollow = false;

            if (!facadeTag.getList(
                "states",
                CompoundTag.TAG_COMPOUND
            ).isEmpty()) {
                hollow = facadeTag.getList(
                    "states",
                    CompoundTag.TAG_COMPOUND
                ).getCompound(0).getBoolean("isHollow");
            }

            facadeTag.putBoolean("isHollow", hollow);
            nbt.put("facade", facadeTag);
        }

        this.states = FacadeInstance.readFromNbt(
        	    nbt.getCompound("facade"),
        	    holder.getPipeWorld()
        	        .registryAccess()
        	        .lookupOrThrow(Registries.BLOCK)
        	);

        this.activeState = MathUtil.clamp(
            nbt.getInt("activeState"),
            0,
            this.states.phasedStates.length - 1
        );

        this.isSideSolid = states.areAllStatesSolid(side);
    }

    public PluggableFacade(
        PluggableDefinition definition,
        IPipeHolder holder,
        Direction side,
        FriendlyByteBuf buffer
    ) {
        super(definition, holder, side);

        PacketBufferBC buf =
            PacketBufferBC.asPacketBufferBc((ByteBuf) buffer);

        this.states = FacadeInstance.readFromBuffer(buf);
        this.isSideSolid = buf.readBoolean();
        this.activeState = 0;
    }

    @Override
    public CompoundTag writeToNbt() {
        CompoundTag nbt = super.writeToNbt();

        nbt.put("facade", this.states.writeToNbt());
        nbt.putInt("activeState", this.activeState);

        return nbt;
    }

    @Override
    public void writeCreationPayload(FriendlyByteBuf buffer) {
        PacketBufferBC buf =
            PacketBufferBC.asPacketBufferBc((ByteBuf) buffer);

        this.states.writeToBuffer(buf);
        buf.writeBoolean(this.isSideSolid);
    }

    @Override
    public AABB getBoundingBox() {
        return BOXES[this.side.ordinal()];
    }

    @Override
    public boolean isBlocking() {
        return !isHollow();
    }

    @Override
    public boolean canBeConnected() {
        return !isHollow();
    }

    @Override
    public boolean isSideSolid() {
        return this.isSideSolid;
    }

    @Override
    public float getExplosionResistance(
        @Nullable Entity exploder,
        Explosion explosion
    ) {
        return this.states.phasedStates[this.activeState]
            .stateInfo.state.getBlock().getExplosionResistance();
    }

    @Override
    public ItemStack getPickStack() {
    	return FacadeItems.FACADE.get().createItemStack(this.states);
    }

    @Override
    @Nullable
    public PluggableModelKey getModelRenderKey(RenderType layer) {
        if (this.states.type == FacadeType.Basic) {
            FacadePhasedState facadeState =
                this.states.phasedStates[this.activeState];

            BlockState blockState = facadeState.stateInfo.state;

            RenderType targetLayer =
                ItemBlockRenderTypes.getRenderType(blockState, false);

            if (targetLayer == RenderType.translucent()) {
                if (layer != targetLayer) {
                    return null;
                }
            } else if (layer == RenderType.translucent()) {
                return null;
            }

            return new KeyPlugFacade(
                layer,
                this.side,
                blockState,
                isHollow()
            );
        }

        if (layer == RenderType.cutout() && BCModules.TRANSPORT.isLoaded()) {
            return KeyPlugBlocker.create(this.side);
        }

        return null;
    }

    @Override
    public int getBlockColor(int tintIndex) {
        FacadePhasedState state =
            this.states.phasedStates[this.activeState];

        BlockColors colours =
            Minecraft.getInstance().getBlockColors();

        return colours.getColor(
            state.stateInfo.state,
            this.holder.getPipeWorld(),
            this.holder.getPipePos(),
            tintIndex
        );
    }

    @Override
    public FacadeType getType() {
        return this.states.getType();
    }

    @Override
    public boolean isHollow() {
        return this.states.isHollow();
    }

    @Override
    public IFacadePhasedState[] getPhasedStates() {
        return this.states.getPhasedStates();
    }
}

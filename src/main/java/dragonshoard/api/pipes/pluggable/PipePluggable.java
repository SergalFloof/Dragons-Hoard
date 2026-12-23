package dragonshoard.api.pipes.pluggable;

import java.io.IOException;

import javax.annotation.Nullable;

import dragonshoard.api.pipes.core.IPipeHolder;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Explosion;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.network.NetworkEvent;

public abstract class PipePluggable {

    public final PluggableDefinition definition;
    public final IPipeHolder holder;
    public final Direction side;

    public PipePluggable(
            PluggableDefinition definition,
            IPipeHolder holder,
            Direction side
    ) {
        this.definition = definition;
        this.holder = holder;
        this.side = side;
    }

    public CompoundTag writeToNbt() {
        return new CompoundTag();
    }

    public void writeCreationPayload(FriendlyByteBuf buffer) {
    }

    public void writePayload(
            FriendlyByteBuf buffer,
            NetworkEvent.Context context
    ) {
    }

    public void readPayload(
            FriendlyByteBuf buffer,
            NetworkEvent.Context context
    ) throws IOException {
    }

    public final void scheduleNetworkUpdate() {
        holder.scheduleNetworkUpdate(
                IPipeHolder.PipeMessageReceiver.PLUGGABLES[side.ordinal()]
        );
    }

    public void onTick() {
    }

    public abstract AABB getBoundingBox();

    public boolean isBlocking() {
        return false;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> capability) {
        return LazyOptional.empty();
    }

    public <T> LazyOptional<T> getInternalCapability(Capability<T> capability) {
        return LazyOptional.empty();
    }

    public void onRemove() {
    }

    public void addDrops(NonNullList<ItemStack> toDrop, int fortune) {
        ItemStack stack = getPickStack();

        if (!stack.isEmpty()) {
            toDrop.add(stack);
        }
    }

    public ItemStack getPickStack() {
        return ItemStack.EMPTY;
    }

    public boolean onPluggableActivate(
            Player player,
            BlockHitResult trace,
            float hitX,
            float hitY,
            float hitZ
    ) {
        return false;
    }

    @Nullable
    public PluggableModelKey getModelRenderKey(
            net.minecraft.client.renderer.RenderType renderType
    ) {
        return null;
    }

    public int getBlockColor(int tintIndex) {
        return -1;
    }

    public boolean canBeConnected() {
        return false;
    }

    public boolean isSideSolid() {
        return false;
    }

    public float getExplosionResistance(
            @Nullable Entity exploder,
            Explosion explosion
    ) {
        return 0.0F;
    }

    public boolean canConnectToRedstone(@Nullable Direction to) {
        return false;
    }

    public void onPlacedBy(Player player) {
    }
}
package dragonshoard.api.pipes.core;

import java.io.IOException;

import javax.annotation.Nonnull;

import dragonshoard.api.core.EnumPipePart;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.LogicalSide;


public abstract class PipeBehaviour implements ICapabilityProvider {

    public final IPipe pipe;

    public PipeBehaviour(IPipe pipe) {
        this.pipe = pipe;
    }

    public PipeBehaviour(IPipe pipe, CompoundTag nbt) {
        this.pipe = pipe;
    }

    public CompoundTag writeToNbt() {
        return new CompoundTag();
    }

    public void writePayload(FriendlyByteBuf buffer, LogicalSide side) {
    }

    public void readPayload(
            FriendlyByteBuf buffer,
            LogicalSide side
    ) throws IOException {
    }

    @Deprecated
    public int getTextureIndex(Direction face) {
        return 0;
    }

    public PipeFaceTex getTextureData(Direction face) {
        return PipeFaceTex.get(getTextureIndex(face));
    }

    public boolean canConnect(Direction face, PipeBehaviour other) {
        return true;
    }

    public boolean canConnect(Direction face, BlockEntity otherTile) {
        return true;
    }

    public boolean shouldForceConnection(Direction face, BlockEntity otherTile) {
        return false;
    }

    public boolean onPipeActivate(
            Player player,
            HitResult trace,
            float hitX,
            float hitY,
            float hitZ,
            EnumPipePart part
    ) {
        return false;
    }

    public void onEntityCollide(Entity entity) {
    }

    public void onTick() {
    }

    public boolean hasCapability(
            @Nonnull Capability<?> capability,
            Direction direction
    ) {
        return getCapability(capability, direction).isPresent();
    }

    @Override
    @Nonnull
    public <T> LazyOptional<T> getCapability(
            @Nonnull Capability<T> capability,
            Direction direction
    ) {
        return LazyOptional.empty();
    }

    public void addDrops(NonNullList<ItemStack> toDrop, int fortune) {
    }
}
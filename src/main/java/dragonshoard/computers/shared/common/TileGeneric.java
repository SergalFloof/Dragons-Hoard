package dragonshoard.computers.shared.common;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import dragonshoard.computers.shared.util.InputDebugLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.Connection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public abstract class TileGeneric extends BlockEntity
{
    protected TileGeneric(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);
    }

    public void requestTileEntityUpdate()
    {
        if (level != null && level.isClientSide)
        {
            ComputerCraftPacket packet = new ComputerCraftPacket();
            packet.m_packetType = ComputerCraftPacket.RequestTileEntityUpdate;

            BlockPos pos = getBlockPos();
            packet.m_dataInt = new int[]
            {
                pos.getX(),
                pos.getY(),
                pos.getZ()
            };

            InputDebugLog.log(
                "CLIENT requesting block-entity update; pos=" + pos
            );
            DragonsComputers.sendToServer(packet);
        }
    }

    public void destroy()
    {
    }

    @Nullable
    public BlockGeneric getBlock()
    {
        if (level == null)
        {
            return null;
        }

        Block block = getBlockState().getBlock();

        if (block instanceof BlockGeneric generic)
        {
            return generic;
        }

        return null;
    }

    public final void updateBlock()
    {
        setChanged();

        if (level != null)
        {
            BlockPos pos = getBlockPos();
            BlockState state = getBlockState();

            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    protected final void setWorldBlockState(BlockState newState)
    {
        if (level != null)
        {
            level.setBlock(getBlockPos(), newState, 3);
        }
    }

    public void getDroppedItems(
        @Nonnull List<ItemStack> drops,
        boolean creative
    )
    {
    }

    @Nullable
    public ItemStack getPickedItem()
    {
        return null;
    }

    public boolean onActivate(
        Player player,
        Direction side,
        float hitX,
        float hitY,
        float hitZ
    )
    {
        return false;
    }

    public void onNeighbourChange()
    {
    }

    public void onNeighbourTileEntityChange(@Nonnull BlockPos neighbour)
    {
    }

    public boolean isSolidOnSide(int side)
    {
        return true;
    }

    public boolean isImmuneToExplosion(@Nullable Entity exploder)
    {
        return false;
    }

    @Nonnull
    public AABB getBounds()
    {
        return new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }

    public void getCollisionBounds(@Nonnull List<AABB> bounds)
    {
        bounds.add(getBounds());
    }

    public boolean getRedstoneConnectivity(@Nullable Direction side)
    {
        return false;
    }

    public int getRedstoneOutput(@Nullable Direction side)
    {
        return 0;
    }

    public boolean getBundledRedstoneConnectivity(@Nonnull Direction side)
    {
        return false;
    }

    public int getBundledRedstoneOutput(@Nonnull Direction side)
    {
        return 0;
    }

    protected double getInteractRange(Player player)
    {
        return 8.0;
    }

    public boolean isUsable(Player player, boolean ignoreRange)
    {
        if (player == null || !player.isAlive() || level == null)
        {
            return false;
        }

        if (level.getBlockEntity(getBlockPos()) != this)
        {
            return false;
        }

        if (ignoreRange)
        {
            return true;
        }

        double range = getInteractRange(player);
        BlockPos pos = getBlockPos();

        return player.level() == level &&
            player.distanceToSqr(
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5
            ) <= range * range;
    }

    protected void writeDescription(@Nonnull CompoundTag tag)
    {
    }

    protected void readDescription(@Nonnull CompoundTag tag)
    {
    }

    public final void sendBlockEvent(int eventID)
    {
        sendBlockEvent(eventID, 0);
    }

    public final void sendBlockEvent(int eventID, int eventParameter)
    {
        if (level != null)
        {
            level.blockEvent(
                getBlockPos(),
                getBlockState().getBlock(),
                eventID,
                eventParameter
            );
        }
    }

    public void onBlockEvent(int eventID, int eventParameter)
    {
    }

    @Override
    public void onDataPacket(
        Connection connection,
        ClientboundBlockEntityDataPacket packet
    )
    {
        CompoundTag tag = packet.getTag();
        InputDebugLog.log(
            (level != null && level.isClientSide ? "CLIENT" : "SERVER")
                + " received block-entity data packet; pos=" + getBlockPos()
                + ", hasInstanceID=" + (tag != null && tag.contains("instanceID"))
                + ", instanceID=" + (tag != null && tag.contains("instanceID") ? tag.getInt("instanceID") : "missing")
        );

        // Runtime-only fields such as a computer's instanceID are written
        // by writeDescription(), not by the persistent save/load methods.
        // Route network updates through handleUpdateTag() so those fields
        // are applied when the server assigns an instance after placement.
        handleUpdateTag(tag);
    }

    @Override
    public final ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public final CompoundTag getUpdateTag()
    {
        CompoundTag tag = super.getUpdateTag();
        writeDescription(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(@Nonnull CompoundTag tag)
    {
        super.handleUpdateTag(tag);
        readDescription(tag);
    }
}

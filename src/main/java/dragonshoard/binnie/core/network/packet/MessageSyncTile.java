package dragonshoard.binnie.core.network.packet;

import io.netty.buffer.ByteBuf;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

import java.io.IOException;

public class MessageSyncTile extends MessageNBT {

    private int posX;
    private int posY;
    private int posZ;

    public MessageSyncTile(final MessageBinnie message) {
        super(message);
    }

    public MessageSyncTile(
            final int id,
            final BlockEntity tile,
            final CompoundTag nbt
    ) {
        super(id, nbt);

        final BlockPos pos = tile.getBlockPos();

        this.posX = pos.getX();
        this.posY = pos.getY();
        this.posZ = pos.getZ();
    }

    @Override
    public void writeData(final ByteBuf data) throws IOException {
        data.writeInt(this.posX);
        data.writeInt(this.posY);
        data.writeInt(this.posZ);

        super.writeData(data);
    }

    @Override
    public void readData(final ByteBuf data) throws IOException {
        this.posX = data.readInt();
        this.posY = data.readInt();
        this.posZ = data.readInt();

        super.readData(data);
    }

    @Nullable
    public BlockEntity getTarget(final Level level) {
        final BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);

        if (!level.hasChunkAt(pos)) {
            return null;
        }

        return level.getBlockEntity(pos);
    }

    public int getX() {
        return this.posX;
    }

    public int getY() {
        return this.posY;
    }

    public int getZ() {
        return this.posZ;
    }
}
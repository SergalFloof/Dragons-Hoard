
package dragonshoard.arboretum.core.owner;

import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.core.util.CorePlayerUtil;

public class OwnerHandler
        implements IOwnerHandler, IStreamable, INbtWritable, INbtReadable {

    @Nullable
    private GameProfile owner;

    @Override
    @Nullable
    public GameProfile getOwner() {
        return owner;
    }

    @Override
    public void setOwner(@Nullable GameProfile owner) {
        this.owner = owner;
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        if (owner == null) {
            data.writeBoolean(false);
        } else {
            data.writeBoolean(true);
            data.writeLong(owner.getId().getMostSignificantBits());
            data.writeLong(owner.getId().getLeastSignificantBits());
            data.writeUtf(owner.getName() == null ? "" : owner.getName());
        }
    }

    @Override
    public void readData(PacketBufferForestry data) {
        if (data.readBoolean()) {
            UUID id = new UUID(data.readLong(), data.readLong());
            String name = data.readString();
            setOwner(new GameProfile(id, name.isEmpty() ? null : name));
        } else {
            setOwner(null);
        }
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        if (data.contains("owner", CompoundTag.TAG_COMPOUND)) {
            GameProfile loadedOwner =
            		CorePlayerUtil.readGameProfileFromNBT(data.getCompound("owner"));

            if (loadedOwner != null) {
                setOwner(loadedOwner);
            }
        } else {
            setOwner(null);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag data) {
        if (owner != null) {
            CompoundTag ownerTag = new CompoundTag();
            CorePlayerUtil.writeGameProfile(ownerTag, owner);
            data.put("owner", ownerTag);
        } else {
            data.remove("owner");
        }

        return data;
    }
}

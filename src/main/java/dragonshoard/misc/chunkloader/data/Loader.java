package dragonshoard.misc.chunkloader.data;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import dragonshoard.misc.chunkloader.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;

public class Loader {

    private BlockPos pos;
    private String owner;

    private boolean active;
    private boolean fuelOK;
    private boolean onlineOK;
    private boolean quotaOK;
    private boolean added;

    private Set<ChunkPos> coveredChunks = new HashSet<>();

    public Loader(
            BlockPos pos,
            String owner,
            Collection<ChunkPos> coveredChunks
    ) {
        this.pos = pos.immutable();
        this.owner = owner;
        this.coveredChunks.addAll(coveredChunks);
        this.active = false;
    }

    public Loader(CompoundTag tag) {
        this.pos = new BlockPos(
                tag.getInt("X"),
                tag.getInt("Y"),
                tag.getInt("Z")
        );

        this.owner = tag.getString("owner");
        this.active = tag.getBoolean("active");
        this.fuelOK = tag.getBoolean("fuelOK");
        this.quotaOK = tag.getBoolean("quotaOK");

        // Compatibility with older Dimensional Anchors data.
        if (tag.contains("player", Tag.TAG_STRING)) {
            this.owner = Owner.getNonUUIDPlayerOwnerString(
                    tag.getString("player")
            );
        }

        if (tag.getBoolean("isServerOwned")) {
            this.owner = Owner.SERVER_OWNER_STRING;
        }

        if (this.owner.isEmpty()) {
            this.owner = Owner.DATA_LOST_STRING;
        }

        ListTag chunks = tag.getList("chunks", Tag.TAG_COMPOUND);

        if (tag.contains("chunks", Tag.TAG_LIST)) {
            for (int i = 0; i < chunks.size(); i++) {
                CompoundTag chunk = chunks.getCompound(i);

                coveredChunks.add(new ChunkPos(
                        chunk.getInt("x"),
                        chunk.getInt("z")
                ));
            }
        } else {
            // Older versions only recorded the anchor's own chunk.
            coveredChunks.add(new ChunkPos(
                    pos.getX() >> 4,
                    pos.getZ() >> 4
            ));
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();

        tag.putInt("X", pos.getX());
        tag.putInt("Y", pos.getY());
        tag.putInt("Z", pos.getZ());

        tag.putString("owner", owner);

        tag.putBoolean("active", active);
        tag.putBoolean("fuelOK", fuelOK);
        tag.putBoolean("quotaOK", quotaOK);

        ListTag chunks = new ListTag();

        for (ChunkPos chunk : coveredChunks) {
            CompoundTag entry = new CompoundTag();

            entry.putInt("x", chunk.x);
            entry.putInt("z", chunk.z);

            chunks.add(entry);
        }

        tag.put("chunks", chunks);

        return tag;
    }

    public BlockPos getPos() {
        return pos;
    }

    public String getOwner() {
        return owner;
    }

    public boolean isActive() {
        return active;
    }

    public boolean hasFuel() {
        return fuelOK;
    }

    public boolean isOnline() {
        return onlineOK;
    }
    
    public boolean isAdded() {
        return added;
    }

    public void setAdded(boolean added) {
        this.added = added;
    }

    public boolean hasQuota() {
        return quotaOK;
    }

    public Set<ChunkPos> getCoveredChunks() {
        return coveredChunks;
    }

    public void setPosition(BlockPos pos) {
        this.pos = pos.immutable();
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setFuelOK(boolean fuelOK) {
        this.fuelOK = fuelOK;
    }

    public void setOnlineOK(boolean onlineOK) {
        this.onlineOK = onlineOK;
    }

    public void setQuotaOK(boolean quotaOK) {
        this.quotaOK = quotaOK;
    }

    public void setCoveredChunks(Collection<ChunkPos> chunks) {
        coveredChunks.clear();
        coveredChunks.addAll(chunks);
    }

    public String getLogString() {
        return "owner=" + Owner.getDisplayString(owner)
                + ", #chunks=" + coveredChunks.size();
    }

    @Override
    public String toString() {
        return "(" + pos + ", #chunks=" + coveredChunks.size() + ")";
    }
    
    public boolean shouldBeActive(
            boolean requireFuel,
            boolean requireOnline,
            int chunksUsed,
            int maxQuota
    ) {
        boolean quotaAllowed;

        if (maxQuota == -2) {
            // Unlimited quota.
            quotaAllowed = true;
        } else if (active) {
            // An active loader is allowed to remain active
            // while its current usage does not exceed the quota.
            quotaAllowed = chunksUsed <= maxQuota;
        } else {
            // An inactive loader must fit within the remaining quota.
            quotaAllowed = chunksUsed + coveredChunks.size() <= maxQuota;
        }

        setQuotaOK(quotaAllowed);

        return owner.equals(Owner.SERVER_OWNER_STRING)
                || (
                        (!requireFuel || fuelOK)
                        && (
                                !requireOnline
                                || onlineOK
                                || owner.equals(Owner.NON_PLAYER_STRING)
                        )
                        && quotaAllowed
                );
    }
}
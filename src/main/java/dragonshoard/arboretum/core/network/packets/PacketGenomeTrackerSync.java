
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.api.core.ForestryEvent;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.BreedingTracker;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.genetics.genetics.GeneTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketGenomeTrackerSync extends ForestryPacket
        implements IForestryPacketClient {

    private final CompoundTag nbt;

    public PacketGenomeTrackerSync(CompoundTag nbtTagCompound) {
        this.nbt = nbtTagCompound;
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.GENOME_TRACKER_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeNbt(nbt);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                Player player
        ) throws IOException {
            CompoundTag nbt = data.readNbt();

            if (nbt == null) {
                return;
            }

            if (nbt.getBoolean(GeneTracker.SYNC_KEY)) {
                GeneTracker.getClientTracker(
                        player.getGameProfile()
                ).readFromNBT(nbt);

                return;
            }

            String type = nbt.getString(BreedingTracker.TYPE_KEY);

            ISpeciesRoot root =
                    AlleleManager.alleleRegistry.getSpeciesRoot(type);

            if (root != null) {
                IBreedingTracker tracker = root.getBreedingTracker(
                        player.level(),
                        player.getGameProfile()
                );

                tracker.decodeFromNBT(nbt);

                MinecraftForge.EVENT_BUS.post(
                        new ForestryEvent.SyncedBreedingTracker(
                                tracker,
                                player
                        )
                );
            }
        }
    }
}

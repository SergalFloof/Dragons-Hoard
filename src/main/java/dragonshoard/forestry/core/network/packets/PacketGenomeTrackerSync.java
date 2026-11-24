
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.core.ForestryEvent;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.BreedingTracker;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.genetics.genetics.GeneTracker;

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

    @SideOnly(Side.CLIENT)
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

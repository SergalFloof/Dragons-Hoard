
package dragonshoard.arboretum.genetics.genetics;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.network.packets.PacketGenomeTrackerSync;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GeneTracker extends SavedData {

    public static final String SYNC_KEY = "GeneTrackerSync";

    private static final Map<String, GeneTracker> CLIENT_TRACKERS =
            new ConcurrentHashMap<>();

    private final ArrayList<IGene> discoveredGenes;

    @Nullable
    private final GameProfile username;

    @Nullable
    private final ServerLevel world;

    public GeneTracker(
            String name,
            @Nullable GameProfile username,
            @Nullable ServerLevel world
    ) {
        super();
        this.discoveredGenes = new ArrayList<>();
        this.username = username;
        this.world = world;
    }

    public GeneTracker(String name, @Nullable GameProfile username) {
        this(name, username, null);
    }

    public GeneTracker(String name) {
        this(name, null, null);
    }

    public static GeneTracker getTracker(
            ServerLevel world,
            @Nullable GameProfile player
    ) {
        String filename = "GeneTracker."
                + (player == null ? "common" : player.getId());

        return world.getDataStorage().computeIfAbsent(
                nbt -> load(nbt, player, world),
                () -> new GeneTracker(filename, player, world),
                filename
        );
    }

    public static GeneTracker getClientTracker(GameProfile player) {
        String key = player.getId().toString();

        return CLIENT_TRACKERS.computeIfAbsent(
                key,
                ignored -> new GeneTracker("ClientGeneTracker", player, null)
        );
    }

    private static GeneTracker load(
            CompoundTag nbt,
            @Nullable GameProfile player,
            ServerLevel world
    ) {
        GeneTracker tracker =
                new GeneTracker("GeneTracker", player, world);

        tracker.readFromNBT(nbt);
        return tracker;
    }

    public void synchToPlayer(ServerPlayer player) {
        CompoundTag nbt = new CompoundTag();
        writeToNBT(nbt);

        NetworkUtil.sendToPlayer(
                new PacketGenomeTrackerSync(nbt),
                player
        );
    }

    private void syncToPlayer() {
        if (this.world == null || this.username == null) {
            return;
        }

        ServerPlayer player = this.world.getServer()
                .getPlayerList()
                .getPlayer(this.username.getId());

        if (player != null) {
            this.synchToPlayer(player);
        }
    }

    public void readFromNBT(CompoundTag nbt) {
        this.discoveredGenes.clear();

        for (ISpeciesRoot root :
                AlleleManager.alleleRegistry.getSpeciesRoot().values()) {

            if (!nbt.contains(root.getUID(), Tag.TAG_COMPOUND)) {
                continue;
            }

            CompoundTag nbtRoot = nbt.getCompound(root.getUID());

            for (IChromosomeType chromosome : root.getKaryotype()) {
                String chromosomeKey = String.valueOf(chromosome.ordinal());

                if (!nbtRoot.contains(chromosomeKey, Tag.TAG_LIST)) {
                    continue;
                }

                ListTag nbtChromosome = nbtRoot.getList(
                        chromosomeKey,
                        Tag.TAG_STRING
                );

                for (int i = 0; i < nbtChromosome.size(); i++) {
                    String uid = nbtChromosome.getString(i);
                    IAllele allele =
                            AlleleManager.alleleRegistry.getAllele(uid);

                    if (allele == null) {
                        continue;
                    }

                    Gene gene = new Gene(allele, chromosome, root);

                    if (!this.discoveredGenes.contains(gene)) {
                        this.discoveredGenes.add(gene);
                    }
                }
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        return writeToNBT(nbt);
    }

    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt.putBoolean(SYNC_KEY, true);

        for (ISpeciesRoot root :
                AlleleManager.alleleRegistry.getSpeciesRoot().values()) {

            CompoundTag nbtRoot = new CompoundTag();

            for (IChromosomeType chromosome : root.getKaryotype()) {
                ListTag nbtChromosome = new ListTag();

                for (IGene gene : this.discoveredGenes) {
                    if (gene.getSpeciesRoot() == root
                            && gene.getChromosome() == chromosome) {
                        nbtChromosome.add(
                                StringTag.valueOf(gene.getAllele().getUID())
                        );
                    }
                }

                nbtRoot.put(
                        String.valueOf(chromosome.ordinal()),
                        nbtChromosome
                );
            }

            nbt.put(root.getUID(), nbtRoot);
        }

        return nbt;
    }

    public void registerGene(IGene gene) {
        if (!this.discoveredGenes.contains(gene)) {
            this.discoveredGenes.add(gene);
            this.setDirty();
            this.syncToPlayer();
        }
    }

    public int getGenesSequenced() {
        return this.discoveredGenes.size();
    }

    public boolean isSequenced(Gene gene) {
        return this.discoveredGenes.contains(gene);
    }
}

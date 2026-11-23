
package dragonshoard.forestry.genetics.genetics;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.core.genetics.IGene;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.genetics.Gene;
import dragonshoard.forestry.core.network.packets.PacketGenomeTrackerSync;
import dragonshoard.forestry.core.utils.NetworkUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;


import javax.annotation.Nullable;
import java.util.ArrayList;

public class GeneTracker extends SavedData {

    private final ArrayList<IGene> discoveredGenes;

    @Nullable
    private GameProfile username;

    public GeneTracker(String name, @Nullable GameProfile username) {
        super();
        discoveredGenes = new ArrayList<>();
        this.username = username;
    }

    public GeneTracker(String name) {
        this(name, null);
    }

    @Nullable
    protected static GeneTracker getCommonTracker(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return null;
        }

        return getTracker(serverLevel, null);
    }

    public static GeneTracker getTracker(
            ServerLevel world,
            @Nullable GameProfile player
    ) {
        String filename = "GeneTracker."
                + (player == null ? "common" : player.getId());

        return world.getDataStorage().computeIfAbsent(
                nbt -> load(nbt, player),
                () -> new GeneTracker(filename, player),
                filename
        );
    }

    private static GeneTracker load(
            CompoundTag nbt,
            @Nullable GameProfile player
    ) {
        GeneTracker tracker = new GeneTracker("GeneTracker", player);
        tracker.readFromNBT(nbt);
        return tracker;
    }

    public void synchToPlayer(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        CompoundTag nbt = new CompoundTag();
        writeToNBT(nbt);

        NetworkUtil.sendToPlayer(
                new PacketGenomeTrackerSync(nbt),
                serverPlayer
        );
    }

    public void readFromNBT(CompoundTag nbt) {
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

                    if (!discoveredGenes.contains(gene)) {
                        discoveredGenes.add(gene);
                    }
                }
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        writeToNBT(nbt);
        return nbt;
    }

    public CompoundTag writeToNBT(CompoundTag nbt) {
        for (ISpeciesRoot root :
                AlleleManager.alleleRegistry.getSpeciesRoot().values()) {

            CompoundTag nbtRoot = new CompoundTag();

            for (IChromosomeType chromosome : root.getKaryotype()) {
                ListTag nbtChromosome = new ListTag();

                for (IGene gene : discoveredGenes) {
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
        if (!discoveredGenes.contains(gene)) {
            discoveredGenes.add(gene);
            setDirty();
        }
    }

    public int getGenesSequenced() {
        return discoveredGenes.size();
    }

    public boolean isSequenced(Gene gene) {
        return discoveredGenes.contains(gene);
    }
}


package dragonshoard.arboretum.core.genetics;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.Set;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.ForestryEvent;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.network.packets.PacketGenomeTrackerSync;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;

public abstract class BreedingTracker extends SavedData implements IBreedingTracker {

    private static final String SPECIES_COUNT_KEY = "SpeciesCount";
    private static final String MUTATIONS_COUNT_KEY = "MutationsCount";
    private static final String RESEARCHED_COUNT_KEY = "ResearchedCount";
    private static final String SPECIES_KEY = "SD";
    private static final String MUTATIONS_KEY = "MD";
    private static final String RESEARCHED_KEY = "RD";
    private static final String MODE_NAME_KEY = "BMS";
    private static final String MUTATION_FORMAT = "%s-%s=%s";

    private static final Collection<String> EMPTY_STRINGS = Collections.emptyList();
    private static final Map<String, BreedingTracker> CLIENT_TRACKERS = new ConcurrentHashMap<>();

    public static <T extends BreedingTracker> T getClientTracker(
            String key,
            Class<T> trackerType,
            Supplier<T> factory
    ) {
        return trackerType.cast(
                CLIENT_TRACKERS.computeIfAbsent(key, ignored -> factory.get())
        );
    }

    public static final String TYPE_KEY = "TYPE";

    private final Set<String> discoveredSpecies = new HashSet<>();
    private final Set<String> discoveredMutations = new HashSet<>();
    private final Set<String> researchedMutations = new HashSet<>();

    private String modeName;

    @Nullable
    private GameProfile username;

    @Nullable
    private Level world;

    protected BreedingTracker(String name, String defaultModeName) {
        super();
        this.modeName = defaultModeName;
    }

    public void setUsername(@Nullable GameProfile username) {
        this.username = username;
    }

    public void setWorld(@Nullable Level world) {
        this.world = world;
    }

    @Override
    public String getModeName() {
        return modeName;
    }

    @Override
    public void setModeName(String name) {
        this.modeName = name;
        setDirty();
    }

    /**
     * Returns the common tracker for the player's world.
     */
    protected abstract IBreedingTracker getBreedingTracker(Player player);

    /**
     * Identifies the species root associated with this tracker.
     */
    protected abstract String speciesRootUID();

    @Override
    public void synchToPlayer(Player player) {
        if (player instanceof ServerPlayer serverPlayer
                && !(player instanceof FakePlayer)) {

            IBreedingTracker breedingTracker = getBreedingTracker(player);
            setModeName(breedingTracker.getModeName());

            CompoundTag tag = new CompoundTag();
            encodeToNBT(tag);

            NetworkUtil.sendToPlayer(new PacketGenomeTrackerSync(tag), serverPlayer);
        }
    }

    private void syncToPlayer(
            Collection<String> discoveredSpecies,
            Collection<String> discoveredMutations,
            Collection<String> researchedMutations) {

        if (world == null || username == null
                || username.getName() == null || username.getId() == null) {
            return;
        }

        Player player = world.getPlayerByUUID(username.getId());

        if (!(player instanceof ServerPlayer serverPlayer)
                || player instanceof FakePlayer) {
            return;
        }

        IBreedingTracker breedingTracker = getBreedingTracker(player);
        setModeName(breedingTracker.getModeName());

        CompoundTag tag = new CompoundTag();
        writeToNBT(
                tag,
                discoveredSpecies,
                discoveredMutations,
                researchedMutations
        );

        NetworkUtil.sendToPlayer(new PacketGenomeTrackerSync(tag), serverPlayer);
    }

    @Override
    public void decodeFromNBT(CompoundTag tag) {
        load(tag);
    }

    @Override
    public void encodeToNBT(CompoundTag tag) {
        writeToNBT(
                tag,
                discoveredSpecies,
                discoveredMutations,
                researchedMutations
        );
    }

    /**
     * Loads tracker data from saved data.
     */
    public void load(CompoundTag tag) {
        if (tag.contains(MODE_NAME_KEY)) {
            modeName = tag.getString(MODE_NAME_KEY);
        }

        readValuesFromNBT(tag, discoveredSpecies, SPECIES_COUNT_KEY, SPECIES_KEY);
        readValuesFromNBT(tag, discoveredMutations, MUTATIONS_COUNT_KEY, MUTATIONS_KEY);
        readValuesFromNBT(tag, researchedMutations, RESEARCHED_COUNT_KEY, RESEARCHED_KEY);
    }

    /**
     * Writes tracker data to NBT.
     */
    public CompoundTag save(CompoundTag tag) {
        writeToNBT(tag, discoveredSpecies, discoveredMutations, researchedMutations);
        return tag;
    }

    private void writeToNBT(
            CompoundTag tag,
            Collection<String> discoveredSpecies,
            Collection<String> discoveredMutations,
            Collection<String> researchedMutations) {

        if (modeName != null && !modeName.isEmpty()) {
            tag.putString(MODE_NAME_KEY, modeName);
        }

        tag.putString(TYPE_KEY, speciesRootUID());

        writeValuesToNBT(tag, discoveredSpecies, SPECIES_COUNT_KEY, SPECIES_KEY);
        writeValuesToNBT(tag, discoveredMutations, MUTATIONS_COUNT_KEY, MUTATIONS_KEY);
        writeValuesToNBT(tag, researchedMutations, RESEARCHED_COUNT_KEY, RESEARCHED_KEY);
    }

    private static void readValuesFromNBT(
            CompoundTag tag,
            Set<String> values,
            String countKey,
            String key) {

        if (!tag.contains(countKey)) {
            return;
        }

        int count = tag.getInt(countKey);

        for (int i = 0; i < count; i++) {
            String value = tag.getString(key + i);

            if (!value.isEmpty()) {
                values.add(value);
            }
        }
    }

    private static void writeValuesToNBT(
            CompoundTag tag,
            Collection<String> values,
            String countKey,
            String key) {

        tag.putInt(countKey, values.size());

        Iterator<String> iterator = values.iterator();

        for (int i = 0; i < values.size(); i++) {
            String value = iterator.next();

            if (value != null && !value.isEmpty()) {
                tag.putString(key + i, value);
            }
        }
    }

    private static String getMutationString(IMutation mutation) {
        String species0 = mutation.getAllele0().getUID();
        String species1 = mutation.getAllele1().getUID();
        String resultSpecies = mutation.getTemplate()[0].getUID();

        return String.format(MUTATION_FORMAT, species0, species1, resultSpecies);
    }

    @Override
    public void registerMutation(IMutation mutation) {
        String mutationString = getMutationString(mutation);

        if (!discoveredMutations.contains(mutationString)) {
            discoveredMutations.add(mutationString);
            setDirty();

            ISpeciesRoot speciesRoot =
                    AlleleManager.alleleRegistry.getSpeciesRoot(speciesRootUID());

            ForestryEvent event = new ForestryEvent.MutationDiscovered(
                    speciesRoot,
                    username,
                    mutation,
                    this
            );

            MinecraftForge.EVENT_BUS.post(event);

            syncToPlayer(
                    EMPTY_STRINGS,
                    Collections.singleton(mutationString),
                    EMPTY_STRINGS
            );
        }
    }

    @Override
    public boolean isDiscovered(IMutation mutation) {
        String mutationString = getMutationString(mutation);

        return discoveredMutations.contains(mutationString)
                || researchedMutations.contains(mutationString);
    }

    @Override
    public boolean isDiscovered(IAlleleSpecies species) {
        return discoveredSpecies.contains(species.getUID());
    }

    @Override
    public Set<String> getDiscoveredSpecies() {
        return discoveredSpecies;
    }

    @Override
    public int getSpeciesBred() {
        return discoveredSpecies.size();
    }

    @Override
    public void registerBirth(IIndividual individual) {
        registerSpecies(individual.getGenome().getPrimary());
        registerSpecies(individual.getGenome().getSecondary());
    }

    @Override
    public void registerSpecies(IAlleleSpecies species) {
        if (!discoveredSpecies.contains(species.getUID())) {
            discoveredSpecies.add(species.getUID());
            setDirty();

            ISpeciesRoot speciesRoot =
                    AlleleManager.alleleRegistry.getSpeciesRoot(speciesRootUID());

            ForestryEvent event = new ForestryEvent.SpeciesDiscovered(
                    speciesRoot,
                    username,
                    species,
                    this
            );

            MinecraftForge.EVENT_BUS.post(event);

            syncToPlayer(
                    Collections.singleton(species.getUID()),
                    EMPTY_STRINGS,
                    EMPTY_STRINGS
            );
        }
    }

    @Override
    public void researchMutation(IMutation mutation) {
        String mutationString = getMutationString(mutation);

        if (!researchedMutations.contains(mutationString)) {
            researchedMutations.add(mutationString);
            setDirty();

            registerMutation(mutation);

            syncToPlayer(
                    EMPTY_STRINGS,
                    EMPTY_STRINGS,
                    Collections.singleton(mutationString)
            );
        }
    }

    @Override
    public boolean isResearched(IMutation mutation) {
        return researchedMutations.contains(getMutationString(mutation));
    }
}

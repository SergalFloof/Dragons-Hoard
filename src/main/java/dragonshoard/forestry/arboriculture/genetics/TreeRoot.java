
package dragonshoard.forestry.arboriculture.genetics;

import com.google.common.base.Preconditions;
import com.mojang.authlib.GameProfile;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.IArboristTracker;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ILeafTickHandler;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.ITreeMutation;
import dragonshoard.forestry.api.arboriculture.ITreeRoot;
import dragonshoard.forestry.api.arboriculture.ITreekeepingMode;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlyzerPlugin;
import dragonshoard.forestry.api.genetics.ICheckPollinatable;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IDatabasePlugin;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.IPollinatable;
import dragonshoard.forestry.api.genetics.ISpeciesType;

import dragonshoard.forestry.arboriculture.ModuleArboriculture;
import dragonshoard.forestry.arboriculture.blocks.BlockFruitPod;
import dragonshoard.forestry.arboriculture.blocks.BlockSapling;
import dragonshoard.forestry.arboriculture.tiles.TileFruitPod;
import dragonshoard.forestry.arboriculture.tiles.TileSapling;
import dragonshoard.forestry.core.genetics.SpeciesRoot;
import dragonshoard.forestry.core.network.packets.PacketFXSignal;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.BlockUtil;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

public class TreeRoot extends SpeciesRoot implements ITreeRoot {

    public static final String UID = "rootTrees";

    private static int treeSpeciesCount = -1;

    @Nullable
    private static ITreekeepingMode activeTreekeepingMode;

    public static final List<ITree> treeTemplates = new ArrayList<>();

    private final Map<IFruitFamily, Collection<IFruitProvider>> providersForFamilies =
            new HashMap<>();

    private final List<ITreekeepingMode> treekeepingModes =
            new ArrayList<>();

    private static final List<ITreeMutation> treeMutations =
            new ArrayList<>();

    private final LinkedList<ILeafTickHandler> leafTickHandlers =
            new LinkedList<>();

    public TreeRoot() {
        setResearchSuitability(new ItemStack(Blocks.OAK_SAPLING), 1.0F);
    }

    @Override
    public String getUID() {
        return UID;
    }

    @Override
    public Class<? extends IIndividual> getMemberClass() {
        return ITree.class;
    }

    @Override
    public int getSpeciesCount() {
        if (treeSpeciesCount < 0) {
            treeSpeciesCount = 0;

            for (Entry<String, IAllele> entry :
                    AlleleManager.alleleRegistry.getRegisteredAlleles().entrySet()) {

                if (entry.getValue() instanceof IAlleleTreeSpecies species
                        && species.isCounted()) {
                    treeSpeciesCount++;
                }
            }
        }

        return treeSpeciesCount;
    }

    @Override
    public boolean isMember(ItemStack stack) {
        return getType(stack) != null;
    }

    @Override
    public boolean isMember(ItemStack stack, ISpeciesType type) {
        return getType(stack) == type;
    }

    @Override
    public boolean isMember(IIndividual individual) {
        return individual instanceof ITree;
    }

    /* TREE SPECIFIC */

    @Override
    @Nullable
    public EnumGermlingType getType(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        Item item = stack.getItem();

        if (item == ItemRegistration.SAPLING.get()) {
            return EnumGermlingType.SAPLING;
        } else if (item == ItemRegistration.POLLEN_FERTILE.get()) {
            return EnumGermlingType.POLLEN;
        }

        return null;
    }

    @Override
    public EnumGermlingType getIconType() {
        return EnumGermlingType.SAPLING;
    }

    @Override
    public ISpeciesType[] getTypes() {
        return EnumGermlingType.values();
    }

    @Override
    @Nullable
    public ITree getTree(Level level, BlockPos pos) {
        return TileUtil.getResultFromTile(
                level,
                pos,
                TileSapling.class,
                TileSapling::getTree
        );
    }

    @Override
    @Nullable
    public ITree getMember(ItemStack stack) {
        if (!isMember(stack) || !stack.hasTag()) {
            return null;
        }

        return new Tree(stack.getTag());
    }

    @Override
    public ITree getMember(CompoundTag compound) {
        return new Tree(compound);
    }

    @Override
    public ITree getTree(Level level, ITreeGenome genome) {
        return new Tree(genome);
    }

    @Override
    public ItemStack getMemberStack(IIndividual tree, ISpeciesType type) {
        Preconditions.checkArgument(
                tree instanceof ITree,
                "individual is not a tree"
        );

        Preconditions.checkArgument(
                type instanceof EnumGermlingType,
                "type is not an EnumGermlingType"
        );

        Item germlingItem;

        switch ((EnumGermlingType) type) {
            case SAPLING:
                germlingItem = ItemRegistration.SAPLING.get();
                break;

            case POLLEN:
                germlingItem = ItemRegistration.POLLEN_FERTILE.get();
                break;

            default:
                throw new IllegalArgumentException(
                        "Cannot instantiate a tree of type " + type
                );
        }

        CompoundTag tag = new CompoundTag();
        tree.writeToNBT(tag);

        ItemStack treeStack = new ItemStack(germlingItem);
        treeStack.setTag(tag);

        return treeStack;
    }

    @Override
    public boolean plantSapling(
            Level level,
            ITree tree,
            GameProfile owner,
            BlockPos pos) {

        BlockSapling saplingBlock = BlockRegistration.SAPLING_GE.get();

        BlockState state = saplingBlock.defaultBlockState()
                .setValue(
                        BlockSapling.TREE,
                        tree.getGenome().getPrimary()
                );

        if (!level.setBlock(pos, state, Block.UPDATE_ALL)) {
            return false;
        }

        BlockState placedState = level.getBlockState(pos);

        if (!placedState.is(saplingBlock)) {
            return false;
        }

        TileSapling sapling =
                TileUtil.getTile(level, pos, TileSapling.class);

        if (sapling == null) {
            level.removeBlock(pos, false);
            return false;
        }

        sapling.setTree(tree.copy());
        sapling.getOwnerHandler().setOwner(owner);

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.SoundFXType.BLOCK_PLACE,
                pos,
                placedState
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        return true;
    }

    @Override
    public boolean setFruitBlock(
            Level level,
            ITreeGenome genome,
            IAlleleFruit allele,
            float yield,
            BlockPos pos) {

        var facing = BlockUtil.getValidPodFacing(level, pos);

        if (facing == null) {
            return false;
        }

        BlockFruitPod fruitPod =
                BlockRegistration.getFruitPod(allele);

        if (fruitPod == null) {
            return false;
        }

        BlockState state = fruitPod.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facing);

        if (!level.setBlock(pos, state, Block.UPDATE_ALL)) {
            return false;
        }

        BlockState placedState = level.getBlockState(pos);

        if (!placedState.is(fruitPod)) {
            return false;
        }

        TileFruitPod pod =
                TileUtil.getTile(level, pos, TileFruitPod.class);

        if (pod == null) {
            level.removeBlock(pos, false);
            return false;
        }

        pod.setProperties(genome, allele, yield);
        level.sendBlockUpdated(pos, placedState, placedState, 3);

        return true;
    }

    /* GENOME CONVERSIONS */

    @Override
    public ITreeGenome templateAsGenome(IAllele[] template) {
        return new TreeGenome(templateAsChromosomes(template));
    }

    @Override
    public ITreeGenome templateAsGenome(
            IAllele[] templateActive,
            IAllele[] templateInactive) {

        return new TreeGenome(
                templateAsChromosomes(templateActive, templateInactive)
        );
    }

    @Override
    public ITree templateAsIndividual(IAllele[] template) {
        return new Tree(templateAsGenome(template));
    }

    @Override
    public ITree templateAsIndividual(
            IAllele[] templateActive,
            IAllele[] templateInactive) {

        return new Tree(
                templateAsGenome(templateActive, templateInactive)
        );
    }

    /* BREEDING TRACKER */

    @Override
    public IArboristTracker getBreedingTracker(
            Level level,
            @Nullable GameProfile player) {

        String filename = "ArboristTracker."
                + (player == null ? "common" : player.getId());

        ArboristTracker tracker;

        if (level instanceof ServerLevel serverLevel) {
            tracker = serverLevel.getDataStorage().computeIfAbsent(
                    tag -> {
                        ArboristTracker loaded = new ArboristTracker(filename);
                        loaded.load(tag);
                        return loaded;
                    },
                    () -> new ArboristTracker(filename),
                    filename
            );
        } else {
            tracker = forestry.core.genetics.BreedingTracker.getClientTracker(
                    filename,
                    () -> new ArboristTracker(filename)
            );
        }

        tracker.setUsername(player);
        tracker.setWorld(level);

        return tracker;
    }

    /* BREEDING MODES */

    @Override
    public List<ITreekeepingMode> getTreekeepingModes() {
        return treekeepingModes;
    }

    @Override
    public ITreekeepingMode getTreekeepingMode(Level level) {
        if (activeTreekeepingMode != null) {
            return activeTreekeepingMode;
        }

        IArboristTracker tracker = getBreedingTracker(level, null);

        String modeName = tracker.getModeName();
        ITreekeepingMode mode = getTreekeepingMode(modeName);

        Preconditions.checkNotNull(mode);

        setTreekeepingMode(level, mode);

        Log.debug("Set Treekeeping mode for a world to " + mode);

        return activeTreekeepingMode;
    }

    @Override
    public void registerTreekeepingMode(ITreekeepingMode mode) {
        treekeepingModes.add(mode);
    }

    @Override
    public void setTreekeepingMode(
            Level level,
            ITreekeepingMode mode) {

        activeTreekeepingMode = mode;
        getBreedingTracker(level, null).setModeName(mode.getName());
    }

    @Override
    @Nullable
    public ITreekeepingMode getTreekeepingMode(String name) {
        for (ITreekeepingMode mode : treekeepingModes) {
            if (mode.getName().equals(name)
                    || mode.getName().equals(name.toLowerCase(Locale.ENGLISH))) {
                return mode;
            }
        }

        Log.debug(
                "Failed to find a Treekeeping mode called '%s', reverting to fallback."
        );

        return treekeepingModes.get(0);
    }

    /* TEMPLATES */

    @Override
    public List<ITree> getIndividualTemplates() {
        return treeTemplates;
    }

    @Override
    public void registerTemplate(String identifier, IAllele[] template) {
        treeTemplates.add(
                new Tree(TreeManager.treeRoot.templateAsGenome(template))
        );

        speciesTemplates.put(identifier, template);
    }

    @Override
    public IAllele[] getDefaultTemplate() {
        return TreeDefinition.Oak.getTemplate();
    }

    /* MUTATIONS */

    @Override
    public List<ITreeMutation> getMutations(boolean shuffle) {
        if (shuffle) {
            Collections.shuffle(treeMutations);
        }

        return treeMutations;
    }

    @Override
    public void registerMutation(IMutation mutation) {
        if (AlleleManager.alleleRegistry.isBlacklisted(
                mutation.getTemplate()[0].getUID())) {
            return;
        }

        if (AlleleManager.alleleRegistry.isBlacklisted(
                mutation.getAllele0().getUID())) {
            return;
        }

        if (AlleleManager.alleleRegistry.isBlacklisted(
                mutation.getAllele1().getUID())) {
            return;
        }

        treeMutations.add((ITreeMutation) mutation);
    }

    /* LEAF TICK HANDLERS */

    @Override
    public void registerLeafTickHandler(ILeafTickHandler handler) {
        leafTickHandlers.add(handler);
    }

    @Override
    public Collection<ILeafTickHandler> getLeafTickHandlers() {
        return leafTickHandlers;
    }

    @Override
    public IChromosomeType[] getKaryotype() {
        return EnumTreeChromosome.values();
    }

    @Override
    public IChromosomeType getSpeciesChromosomeType() {
        return EnumTreeChromosome.SPECIES;
    }

    @Override
    public IAlyzerPlugin getAlyzerPlugin() {
        return TreeAlyzerPlugin.INSTANCE;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public IDatabasePlugin getSpeciesPlugin() {
        return TreePlugin.INSTANCE;
    }

    @Override
    public ICheckPollinatable createPollinatable(IIndividual individual) {
        Preconditions.checkArgument(
                individual instanceof ITree,
                "individual must be a tree"
        );

        return new CheckPollinatableTree((ITree) individual);
    }

    @Override
    @Nullable
    public IPollinatable tryConvertToPollinatable(
            @Nullable GameProfile owner,
            Level level,
            BlockPos pos,
            IIndividual individual) {

        Preconditions.checkArgument(
                individual instanceof ITree,
                "pollen must be an instance of ITree"
        );

        ITree pollen = (ITree) individual;

        if (pollen.setLeaves(level, owner, pos)) {
            return TileUtil.getTile(level, pos, IPollinatable.class);
        }

        return null;
    }

    @Override
    public Collection<IFruitProvider> getFruitProvidersForFruitFamily(
            IFruitFamily fruitFamily) {

        if (providersForFamilies.isEmpty()) {
            @SuppressWarnings("unchecked")
            Collection<IAlleleFruit> fruitAlleles =
                    (Collection<IAlleleFruit>) (Object)
                            AlleleManager.alleleRegistry.getRegisteredAlleles(
                                    EnumTreeChromosome.FRUITS
                            );

            for (IAlleleFruit alleleFruit : fruitAlleles) {
                IFruitProvider fruitProvider =
                        alleleFruit.getProvider();

                Collection<IFruitProvider> fruitProviders =
                        providersForFamilies.computeIfAbsent(
                                fruitProvider.getFamily(),
                                key -> new ArrayList<>()
                        );

                fruitProviders.add(fruitProvider);
            }
        }

        return providersForFamilies.computeIfAbsent(
                fruitFamily,
                key -> new ArrayList<>()
        );
    }
}

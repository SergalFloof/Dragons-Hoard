
package dragonshoard.arboretum.lepidopterology.genetics;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlyzerPlugin;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IDatabasePlugin;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyGenome;
import dragonshoard.arboretum.api.lepidopterology.IButterflyMutation;
import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.api.lepidopterology.IButterflyRoot;
import dragonshoard.arboretum.api.lepidopterology.ILepidopteristTracker;
import dragonshoard.arboretum.core.genetics.SpeciesRoot;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.lepidopterology.entities.EntityButterfly;
import dragonshoard.arboretum.lepidopterology.items.ItemButterflyGE;
import dragonshoard.arboretum.lepidopterology.tiles.TileCocoon;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.EntityRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.core.util.CoreBlockUtil;
import dragonshoard.core.util.EntityUtil;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class ButterflyRoot extends SpeciesRoot implements IButterflyRoot {

    private static int butterflySpeciesCount = -1;

    public static final String UID = "rootButterflies";

    private static final List<IButterfly> butterflyTemplates = new ArrayList<>();

    private static final List<IButterflyMutation> butterflyMutations = new ArrayList<>();

    @Override
    public String getUID() {
        return UID;
    }

    @Override
    public Class<? extends IIndividual> getMemberClass() {
        return IButterfly.class;
    }

    @Override
    public int getSpeciesCount() {
        if (butterflySpeciesCount < 0) {
            butterflySpeciesCount = 0;

            for (Entry<String, IAllele> entry :
                    AlleleManager.alleleRegistry.getRegisteredAlleles().entrySet()) {

                if (entry.getValue() instanceof IAlleleButterflySpecies species
                        && species.isCounted()) {
                    butterflySpeciesCount++;
                }
            }
        }

        return butterflySpeciesCount;
    }

    @Override
    public boolean isMember(ItemStack stack) {
        return getType(stack) != null;
    }

    @Nullable
    @Override
    public EnumFlutterType getType(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

     

        Item item = stack.getItem();

        if (ItemRegistration.BUTTERFLY_GE.get() == item) {
            return EnumFlutterType.BUTTERFLY;
        } else if (ItemRegistration.SERUM_GE.get() == item) {
            return EnumFlutterType.SERUM;
        } else if (ItemRegistration.CATERPILLAR_GE.get() == item) {
            return EnumFlutterType.CATERPILLAR;
        } else if (ItemRegistration.COCOON_GE.get() == item) {
            return EnumFlutterType.COCOON;
        }

        return null;
    }

    @Override
    public EnumFlutterType getIconType() {
        return EnumFlutterType.BUTTERFLY;
    }

    @Override
    public ISpeciesType[] getTypes() {
        return EnumFlutterType.values();
    }

    @Override
    public boolean isMember(ItemStack stack, ISpeciesType type) {
        return getType(stack) == type;
    }

    @Override
    public boolean isMember(IIndividual individual) {
        return individual instanceof IButterfly;
    }

    @Nullable
    @Override
    public IButterfly getMember(ItemStack stack) {
        if (!isMember(stack) || !stack.hasTag()) {
            return null;
        }

        return new Butterfly(stack.getTag());
    }

    @Override
    public IButterfly getMember(CompoundTag compound) {
        return new Butterfly(compound);
    }

    @Override
    public ItemStack getMemberStack(
            IIndividual individual,
            ISpeciesType type) {

        Preconditions.checkArgument(type instanceof EnumFlutterType);

       

        Item butterflyItem;

        switch ((EnumFlutterType) type) {
            case SERUM:
                butterflyItem = ItemRegistration.SERUM_GE.get();
                break;

            case CATERPILLAR:
                butterflyItem = ItemRegistration.CATERPILLAR_GE.get();
                break;

            case COCOON:
                butterflyItem = ItemRegistration.COCOON_GE.get();
                break;

            case BUTTERFLY:
            default:
                butterflyItem = ItemRegistration.BUTTERFLY_GE.get();
                break;
        }

        CompoundTag tag = new CompoundTag();
        individual.writeToNBT(tag);

        ItemStack stack = new ItemStack(butterflyItem);
        stack.setTag(tag);

        if (type == EnumFlutterType.CATERPILLAR) {
            ItemButterflyGE.setAge(stack, 0);
        }

        return stack;
    }

    @Override
    public Entity spawnButterflyInWorld(
            Level level,
            IButterfly butterfly,
            double x,
            double y,
            double z) {

        EntityButterfly entity = new EntityButterfly(
                EntityRegistration.BUTTERFLY.get(),
                level,
                butterfly,
                BlockPos.containing(x, y, z)
        );

        return EntityUtil.spawnEntity(
                level,
                entity,
                x,
                y,
                z
        );
    }

    @Override
    public BlockPos plantCocoon(
            Level level,
            BlockPos coordinates,
            @Nullable IButterfly caterpillar,
            GameProfile owner,
            int age,
            boolean createNursery) {

        if (caterpillar == null) {
            return BlockPos.ZERO;
        }

        BlockPos pos = getValidCocoonPos(
                level,
                coordinates,
                owner,
                createNursery
        );

        if (pos == null) {
            return BlockPos.ZERO;
        }

        Block cocoonBlock = BlockRegistration.COCOON.get();

        if (!level.setBlock(
                pos,
                cocoonBlock.defaultBlockState(),
                Block.UPDATE_ALL)) {
            return BlockPos.ZERO;
        }

        if (level.getBlockState(pos).getBlock() != cocoonBlock) {
            return BlockPos.ZERO;
        }

        TileCocoon cocoon =
        		CoreBlockEntityUtil.getTile(level, pos, TileCocoon.class);

        if (cocoon == null) {
            level.removeBlock(pos, false);
            return BlockPos.ZERO;
        }

        cocoon.setCaterpillar(caterpillar);
        cocoon.getOwnerHandler().setOwner(owner);
        cocoon.setAge(age);

        return pos;
    }

    @Nullable
    private BlockPos getValidCocoonPos(
            Level level,
            BlockPos pos,
            GameProfile gameProfile,
            boolean createNursery) {

        BlockPos below = pos.below();

        if (isPositionValid(level, below, gameProfile, createNursery)) {
            return below;
        }

        for (int tries = 0; tries < 3; tries++) {
            for (int y = 1; y < level.random.nextInt(5); y++) {
                BlockPos coordinate = pos.offset(
                        level.random.nextInt(6) - 3,
                        -y,
                        level.random.nextInt(6) - 3
                );

                if (isPositionValid(
                        level,
                        coordinate,
                        gameProfile,
                        createNursery)) {
                    return coordinate;
                }
            }
        }

        return null;
    }

    /**
     * @deprecated Call {@link #isPositionValid(Level, BlockPos, GameProfile, boolean)}
     * without a caterpillar parameter.
     */
    @Deprecated
    public boolean isPositionValid(
            Level level,
            BlockPos pos,
            @Nullable IButterfly caterpillar,
            GameProfile gameProfile,
            boolean createNursery) {

        return isPositionValid(level, pos, gameProfile, createNursery);
    }

    private static boolean isPositionValid(
            Level level,
            BlockPos pos,
            GameProfile gameProfile,
            boolean createNursery) {

        if (!level.hasChunkAt(pos)) {
            return false;
        }

        var blockState = level.getBlockState(pos);

        if (CoreBlockUtil.canReplace(blockState, level, pos)) {
            BlockPos nurseryPos = pos.above();

            IButterflyNursery nursery =
                    GeneticsUtil.getNursery(level, nurseryPos);

            if (nursery != null) {
                return true;
            } else if (createNursery
                    && GeneticsUtil.canCreateNursery(level, nurseryPos)) {

                nursery = GeneticsUtil.getOrCreateNursery(
                        gameProfile,
                        level,
                        nurseryPos,
                        false
                );

                return nursery != null
                        && nursery.getCaterpillar() == null;
            }
        }

        return false;
    }

    @Override
    public boolean isMated(ItemStack stack) {
        IButterfly butterfly = getMember(stack);
        return butterfly != null && butterfly.getMate() != null;
    }

    /* GENOME CONVERSIONS */

    @Override
    public IButterfly templateAsIndividual(IAllele[] template) {
        return new Butterfly(templateAsGenome(template));
    }

    @Override
    public IButterfly templateAsIndividual(
            IAllele[] templateActive,
            IAllele[] templateInactive) {

        return new Butterfly(
                templateAsGenome(templateActive, templateInactive)
        );
    }

    @Override
    public IButterflyGenome templateAsGenome(IAllele[] template) {
        return new ButterflyGenome(templateAsChromosomes(template));
    }

    @Override
    public IButterflyGenome templateAsGenome(
            IAllele[] templateActive,
            IAllele[] templateInactive) {

        return new ButterflyGenome(
                templateAsChromosomes(templateActive, templateInactive)
        );
    }

    /* TEMPLATES */

    @Override
    public List<IButterfly> getIndividualTemplates() {
        return butterflyTemplates;
    }

    @Override
    public IAllele[] getDefaultTemplate() {
        return MothDefinition.Brimstone.getTemplate();
    }

    @Override
    public void registerTemplate(String identifier, IAllele[] template) {
        butterflyTemplates.add(
                ButterflyManager.butterflyRoot.templateAsIndividual(template)
        );

        speciesTemplates.put(identifier, template);
    }

    /* MUTATIONS */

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

        butterflyMutations.add((IButterflyMutation) mutation);
    }

    @Override
    public List<IButterflyMutation> getMutations(boolean shuffle) {
        if (shuffle) {
            Collections.shuffle(butterflyMutations);
        }

        return butterflyMutations;
    }

    /* BREEDING TRACKER */

    @Override
    public ILepidopteristTracker getBreedingTracker(
            Level level,
            @Nullable GameProfile player) {

        String filename = "LepidopteristTracker."
                + (player == null ? "common" : player.getId());

        LepidopteristTracker tracker;
        if (level instanceof ServerLevel serverLevel) {
            tracker = serverLevel.getDataStorage().computeIfAbsent(
                        tag -> {
                            LepidopteristTracker loaded =
                                    new LepidopteristTracker(filename);
                            loaded.load(tag);
                            return loaded;
                        },
                        () -> new LepidopteristTracker(filename),
                        filename
                );
        } else {
            tracker = dragonshoard.arboretum.core.genetics.BreedingTracker.getClientTracker(
                    filename,
                    LepidopteristTracker.class,
                    () -> new LepidopteristTracker(filename)
            );
        }

        tracker.setUsername(player);
        tracker.setWorld(level);

        return tracker;
    }

    @Override
    public IChromosomeType[] getKaryotype() {
        return EnumButterflyChromosome.values();
    }

    @Override
    public IChromosomeType getSpeciesChromosomeType() {
        return EnumButterflyChromosome.SPECIES;
    }

    @Override
    public IAlyzerPlugin getAlyzerPlugin() {
        return FlutterlyzerPlugin.INSTANCE;
    }

    @Override
    public IDatabasePlugin getSpeciesPlugin() {
        return ButterflyPlugin.INSTANCE;
    }
}


package dragonshoard.arboretum.arboriculture.tiles;

import java.util.Random;
import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import dragonshoard.arboretum.api.arboriculture.EnumFruitFamily;
import dragonshoard.arboretum.api.arboriculture.EnumTreeChromosome;
import dragonshoard.arboretum.api.arboriculture.IAlleleFruit;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.IFruitProvider;
import dragonshoard.arboretum.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.arboretum.api.arboriculture.ILeafTickHandler;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.arboriculture.ITreekeepingMode;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.api.genetics.IFruitBearer;
import dragonshoard.arboretum.api.genetics.IFruitFamily;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IPollinatable;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyGenome;
import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.apiculture.ModuleApiculture;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.arboriculture.network.IRipeningPacketReceiver;
import dragonshoard.arboretum.arboriculture.network.PacketRipeningUpdate;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.packets.PacketTileStream;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.core.util.ColourUtil;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class TileLeaves extends TileTreeContainer
        implements IPollinatable, IFruitBearer, IButterflyNursery,
        IRipeningPacketReceiver {

    public static final ModelProperty<IAlleleTreeSpecies> MODEL_SPECIES =
            new ModelProperty<>();
    public static final ModelProperty<Boolean> MODEL_POLLINATED =
            new ModelProperty<>();
    public static final ModelProperty<ResourceLocation> MODEL_FRUIT_SPRITE =
            new ModelProperty<>();

    private static final byte HAS_FRUIT_FLAG = 1;
    private static final byte IS_POLLINATED_FLAG = 1 << 1;

    private int colourFruits;

    @Nullable
    private ResourceLocation fruitSprite;

    @Nullable
    private IAlleleTreeSpecies species;

    @Nullable
    private IButterfly caterpillar;

    private boolean isFruitLeaf;
    private boolean checkFruit = true;
    private boolean isPollinatedState;

    private int ripeningTime;
    private short ripeningPeriod = Short.MAX_VALUE - 1;

    private int maturationTime;
    private int damage;

    private IEffectData[] effectData = new IEffectData[2];

    /**
     * Tracks whether this leaf has checked if it should be converted
     * into a default leaf block.
     */
    private boolean checkedForConversionToDefaultLeaves;

    public TileLeaves(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    @Override
    public ModelData getModelData() {
        ModelData.Builder builder = ModelData.builder()
                .with(MODEL_POLLINATED, isPollinatedState);

        if (species != null) {
            builder.with(MODEL_SPECIES, species);
        }

        if (fruitSprite != null) {
            builder.with(MODEL_FRUIT_SPRITE, fruitSprite);
        }

        return builder.build();
    }

    private void refreshLeafModel() {
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(
                    getBlockPos(),
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }
    }

    /* SAVING & LOADING */

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        ripeningTime = tag.getInt("RT");
        damage = tag.getInt("ENC");
        isFruitLeaf = tag.getBoolean("FL");
        checkFruit = !tag.contains("FL", Tag.TAG_BYTE);

        if (tag.contains("CATER", Tag.TAG_COMPOUND)) {
            maturationTime = tag.getInt("CATMAT");
            caterpillar = ButterflyManager.butterflyRoot.getMember(
                    tag.getCompound("CATER")
            );
        } else {
            caterpillar = null;
            maturationTime = 0;
        }

        ITree tree = getTree();
        if (tree != null) {
            setTree(tree);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("RT", getRipeningTime());
        tag.putInt("ENC", damage);
        tag.putBoolean("FL", isFruitLeaf);

        if (caterpillar != null) {
            tag.putInt("CATMAT", maturationTime);

            CompoundTag caterpillarTag = new CompoundTag();
            caterpillar.writeToNBT(caterpillarTag);
            tag.put("CATER", caterpillarTag);
        }
    }

    /* UPDATING */

    @Override
    public void onBlockTick(
            Level level,
            BlockPos pos,
            BlockState state,
            Random random
    ) {
        ITree tree = getTree();
        if (tree == null) {
            return;
        }

        ITreeGenome genome = tree.getGenome();
        IAlleleTreeSpecies primary = genome.getPrimary();

        if (!checkedForConversionToDefaultLeaves) {
            if (shouldConvertToDefaultLeaves()) {
                BlockState defaultLeaves = null;

                if (isFruitLeaf) {
                    defaultLeaves = BlockRegistration.getDefaultLeavesFruit(
                            primary.getUID()
                    );
                }

                if (defaultLeaves == null) {
                    defaultLeaves = BlockRegistration.getDefaultLeaves(
                            primary.getUID()
                    );
                }

                if (defaultLeaves != null) {
                    level.setBlock(pos, defaultLeaves, 3);
                }

                return;
            }

            checkedForConversionToDefaultLeaves = true;
        }

        boolean isDestroyed = isDestroyed(tree, damage);

        for (ILeafTickHandler tickHandler :
                primary.getRoot().getLeafTickHandlers()) {
            if (tickHandler.onRandomLeafTick(
                    tree, level, random, pos, isDestroyed
            )) {
                return;
            }
        }

        if (isDestroyed) {
            return;
        }

        if (damage > 0) {
            damage--;
        }

        if (hasFruit() && getRipeningTime() < ripeningPeriod) {
            ITreekeepingMode treekeepingMode =
                    TreeManager.treeRoot.getTreekeepingMode(level);

            float sappinessModifier =
                    treekeepingMode.getSappinessModifier(genome, 1.0F);
            float sappiness = genome.getSappiness() * sappinessModifier;

            if (random.nextFloat() < sappiness) {
                ripeningTime++;
                sendNetworkUpdateRipening();
            }
        }

        if (caterpillar != null) {
            matureCaterpillar();
        }

        effectData = tree.doEffect(effectData, level, pos);
    }

    /**
     * Worldgen trees with default genomes should be converted to leaves
     * without block entities.
     */
    private boolean shouldConvertToDefaultLeaves() {
        if (getOwnerHandler().getOwner() == null) {
            ITree tree = getTree();
            return tree != null && tree.getGenome().matchesTemplateGenome();
        }

        return false;
    }

    /* TREE */

    @Override
    public void setTree(@Nullable ITree tree) {
        ITree oldTree = getTree();

        super.setTree(tree);

        if (tree == null) {
            species = null;
            fruitSprite = null;
            isFruitLeaf = false;
            colourFruits = 0;
            setChanged();
            refreshLeafModel();
            return;
        }

        ITreeGenome genome = tree.getGenome();
        species = genome.getPrimary();

        if (oldTree != null && !tree.equals(oldTree)) {
            checkFruit = true;
        }

        if (tree.canBearFruit() && checkFruit
                && level != null && !level.isClientSide) {
            IFruitProvider fruitProvider = genome.getFruitProvider();

            if (fruitProvider.isFruitLeaf(genome, level, getBlockPos())) {
                isFruitLeaf = fruitProvider.getFruitChance(
                        genome, level, getBlockPos()
                ) >= level.random.nextFloat();
            } else {
                isFruitLeaf = false;
            }

            checkFruit = false;
        }

        if (isFruitLeaf) {
            IFruitProvider fruitProvider = genome.getFruitProvider();

            if (level != null && level.isClientSide) {
                fruitSprite = fruitProvider.getSprite(
                        genome, level, getBlockPos(), getRipeningTime()
                );
            }

            ripeningPeriod = (short) fruitProvider.getRipeningPeriod();
        } else {
            if (level != null && level.isClientSide) {
                fruitSprite = null;
            }
        }

        setChanged();
        refreshLeafModel();
    }

    /* INFORMATION */

    private static boolean isDestroyed(
            @Nullable ITree tree,
            int damage
    ) {
        return tree != null && damage > tree.getResilience();
    }

    @Override
    public boolean isPollinated() {
        ITree tree = getTree();

        return tree != null
                && !isDestroyed(tree, damage)
                && tree.getMate() != null;
    }

    @OnlyIn(Dist.CLIENT)
    public int getFoliageColour(Player player) {
        boolean showPollinated =
                isPollinatedState && GeneticsUtil.hasNaturalistEye(player);

        int baseColor = getLeafSpriteProvider().getColor(showPollinated);

        ITree tree = getTree();

        if (isDestroyed(tree, damage)) {
            return ColourUtil.addRGBComponents(baseColor, 92, 61, 0);
        } else if (caterpillar != null) {
            return ColourUtil.multiplyRGBComponents(baseColor, 1.5F);
        }

        return baseColor;
    }

    public int getFruitColour() {
        if (colourFruits == 0 && hasFruit()) {
            colourFruits = determineFruitColour();
        }

        return colourFruits;
    }

    private int determineFruitColour() {
        ITree tree = getTree();

        if (tree == null) {
            tree = TreeDefinition.Cherry.getIndividual();
        }

        ITreeGenome genome = tree.getGenome();
        IFruitProvider fruit = genome.getFruitProvider();

        return fruit.getColour(
                genome, level, getBlockPos(), getRipeningTime()
        );
    }

    @OnlyIn(Dist.CLIENT)
    public ResourceLocation getLeaveSprite(boolean fancy) {
        return getLeafSpriteProvider().getSprite(isPollinatedState, fancy);
    }

    @OnlyIn(Dist.CLIENT)
    private ILeafSpriteProvider getLeafSpriteProvider() {
        if (species != null) {
            return species.getLeafSpriteProvider();
        }

        IAlleleTreeSpecies oakSpecies =
                TreeDefinition.Oak.getIndividual()
                        .getGenome().getPrimary();

        return oakSpecies.getLeafSpriteProvider();
    }

    @Nullable
    public ResourceLocation getFruitSprite() {
        return fruitSprite;
    }

    public int getRipeningTime() {
        return ripeningTime;
    }

    /* POLLINATABLE */

    @Override
    public String getPlantType() {
        ITree tree = getTree();

        if (tree == null) {
            return "plains";
        }

        return tree.getGenome().getPrimary().getPlantType();
    }

    @Override
    public boolean canMateWith(IIndividual individual) {
        if (individual instanceof ITree tree) {
            ITree ownTree = getTree();

            return ownTree != null
                    && ownTree.getMate() == null
                    && (ModuleApiculture.doSelfPollination
                    || !ownTree.isGeneticEqual(individual));
        }

        return false;
    }

    @Override
    public void mateWith(IIndividual individual) {
        if (individual instanceof ITree tree) {
            ITree ownTree = getTree();

            if (ownTree == null || level == null) {
                return;
            }

            ownTree.mate(tree);

            if (!level.isClientSide) {
                sendNetworkUpdate();
            }
        }
    }

    @Override
    @Nullable
    public ITree getPollen() {
        return getTree();
    }

    public String getUnlocalizedName() {
        ITree tree = getTree();

        if (tree == null) {
            return "for.leaves.corrupted";
        }

        return tree.getGenome().getPrimary().getUnlocalizedName();
    }

    /* NETWORK */

    private void sendNetworkUpdate() {
        if (level != null && !level.isClientSide) {
            NetworkUtil.sendNetworkPacket(
                    new PacketTileStream(this),
                    getBlockPos(),
                    level
            );
        }
    }

    private void sendNetworkUpdateRipening() {
        if (level == null || level.isClientSide) {
            return;
        }

        int newColourFruits = determineFruitColour();

        if (newColourFruits == colourFruits) {
            return;
        }

        colourFruits = newColourFruits;

        PacketRipeningUpdate ripeningUpdate =
                new PacketRipeningUpdate(this);

        NetworkUtil.sendNetworkPacket(
                ripeningUpdate,
                getBlockPos(),
                level
        );
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);

        byte leafState = 0;
        boolean hasFruit = hasFruit();

        if (isPollinated()) {
            leafState |= IS_POLLINATED_FLAG;
        }

        if (hasFruit) {
            leafState |= HAS_FRUIT_FLAG;
        }

        data.writeByte(leafState);

        if (hasFruit) {
            String fruitAlleleUID = getTree()
                    .getGenome()
                    .getActiveAllele(EnumTreeChromosome.FRUITS)
                    .getUID();

            data.writeUtf(fruitAlleleUID);
            data.writeInt(getFruitColour());
        }
    }

    @Override
    public void readData(PacketBufferForestry data) {
        // This intentionally replaces super.readData().
        // The base implementation would create a tree before the fruit
        // and pollination information has been read.
        String speciesUID = data.readUtf();

        byte leafState = data.readByte();

        isFruitLeaf = (leafState & HAS_FRUIT_FLAG) > 0;
        isPollinatedState = (leafState & IS_POLLINATED_FLAG) > 0;

        String fruitAlleleUID = null;

        if (isFruitLeaf) {
            fruitAlleleUID = data.readUtf();
            colourFruits = data.readInt();
        }

        IAllele[] treeTemplate =
                TreeManager.treeRoot.getTemplate(speciesUID);

        if (treeTemplate == null) {
            return;
        }

        if (fruitAlleleUID != null) {
            IAllele fruitAllele =
                    AlleleManager.alleleRegistry.getAllele(fruitAlleleUID);

            if (fruitAllele instanceof IAlleleFruit) {
                treeTemplate[EnumTreeChromosome.FRUITS.ordinal()] =
                        fruitAllele;
            }
        }

        ITree tree =
                TreeManager.treeRoot.templateAsIndividual(treeTemplate);

        if (isPollinatedState) {
            tree.mate(tree);
        }

        setTree(tree);
        refreshLeafModel();
    }

    @Override
    public void fromRipeningPacket(int newColourFruits) {
        if (newColourFruits == colourFruits) {
            return;
        }

        colourFruits = newColourFruits;

        if (level != null) {
            level.sendBlockUpdated(
                    getBlockPos(),
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }
    }

    /* FRUIT BEARER */

    @Override
    public NonNullList<ItemStack> pickFruit(ItemStack tool) {
        ITree tree = getTree();

        if (tree == null || !hasFruit() || level == null) {
            return NonNullList.create();
        }

        NonNullList<ItemStack> produceStacks =
                tree.produceStacks(level, getBlockPos(), getRipeningTime());

        ripeningTime = 0;
        sendNetworkUpdateRipening();

        setChanged();

        return produceStacks;
    }

    @Override
    public IFruitFamily getFruitFamily() {
        ITree tree = getTree();

        if (tree == null) {
            return EnumFruitFamily.NONE;
        }

        return tree.getGenome().getFruitProvider().getFamily();
    }

    @Override
    public float getRipeness() {
        if (ripeningPeriod == 0) {
            return 1.0F;
        }

        if (getTree() == null) {
            return 0.0F;
        }

        return (float) getRipeningTime() / ripeningPeriod;
    }

    @Override
    public boolean hasFruit() {
        return isFruitLeaf && !isDestroyed(getTree(), damage);
    }

    @Override
    public void addRipeness(float add) {
        if (getTree() == null || !isFruitLeaf
                || getRipeningTime() >= ripeningPeriod) {
            return;
        }

        ripeningTime += ripeningPeriod * add;

        sendNetworkUpdateRipening();
        setChanged();
    }

    @Nullable
    public String getSpeciesUID() {
        return species == null ? null : species.getUID();
    }

    /* BUTTERFLY NURSERY */

    private void matureCaterpillar() {
        if (caterpillar == null) {
            return;
        }

        maturationTime++;

        ITree tree = getTree();
        boolean wasDestroyed = isDestroyed(tree, damage);

        damage += caterpillar.getGenome().getMetabolism();

        IButterflyGenome caterpillarGenome = caterpillar.getGenome();

        int caterpillarMatureTime = Math.round(
                (float) caterpillarGenome.getLifespan()
                        / (caterpillarGenome.getFertility() * 2)
        );

        if (maturationTime >= caterpillarMatureTime) {
            ButterflyManager.butterflyRoot.plantCocoon(
                    level,
                    getBlockPos(),
                    getCaterpillar(),
                    getOwnerHandler().getOwner(),
                    0,
                    false
            );

            setCaterpillar(null);
        } else if (!wasDestroyed && isDestroyed(tree, damage)) {
            sendNetworkUpdate();
        }

        setChanged();
    }

    @Override
    public BlockPos getCoordinates() {
        return getBlockPos();
    }

    @Override
    @Nullable
    public IButterfly getCaterpillar() {
        return caterpillar;
    }

    @Override
    @Nullable
    public IIndividual getNanny() {
        return getTree();
    }

    @Override
    public void setCaterpillar(@Nullable IButterfly caterpillar) {
        maturationTime = 0;
        this.caterpillar = caterpillar;

        sendNetworkUpdate();
        setChanged();
    }

    @Override
    public boolean canNurse(IButterfly caterpillar) {
        ITree tree = getTree();

        return !isDestroyed(tree, damage) && this.caterpillar == null;
    }

    /* CLIMATE */

    @Override
    public Biome getBiome() {
        return level.getBiome(getBlockPos()).value();
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.getFromBiome(getBiome(), getBlockPos());
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(
                getBiome().getModifiedClimateSettings().downfall()
        );
    }

    @Override
    public Level getWorldObj() {
        return level;
    }
}

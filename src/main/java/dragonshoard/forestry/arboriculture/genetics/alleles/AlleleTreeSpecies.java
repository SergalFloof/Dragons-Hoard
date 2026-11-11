
package dragonshoard.forestry.arboriculture.genetics.alleles;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpeciesBuilder;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.IGermlingModelProvider;
import dragonshoard.forestry.api.arboriculture.IGrowthProvider;
import dragonshoard.forestry.api.arboriculture.ILeafProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenerator;
import dragonshoard.forestry.api.arboriculture.ITreeRoot;
import dragonshoard.forestry.api.arboriculture.IWoodProvider;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IClassification;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.arboriculture.genetics.ClimateGrowthProvider;
import dragonshoard.forestry.arboriculture.genetics.LeafProvider;
import dragonshoard.forestry.core.genetics.alleles.AlleleSpecies;

public class AlleleTreeSpecies extends AlleleSpecies
        implements IAlleleTreeSpeciesBuilder, IAlleleTreeSpecies {

    private final ITreeGenerator generator;
    private final IWoodProvider woodProvider;
    private final IGermlingModelProvider germlingModelProvider;
    private final ILeafSpriteProvider leafSpriteProvider;
    private final List<IFruitFamily> fruits = new ArrayList<>();

    private String nativeType = "plains";
    private final ILeafProvider leafProvider;
    private IGrowthProvider growthProvider = new ClimateGrowthProvider();
    private float rarity = 0.0F;

    public AlleleTreeSpecies(
            String uid,
            String unlocalizedName,
            String authority,
            String unlocalizedDescription,
            boolean isDominant,
            IClassification branch,
            String binomial,
            String modID,
            ILeafSpriteProvider leafIconProvider,
            IGermlingModelProvider germlingModelProvider,
            IWoodProvider woodProvider,
            ITreeGenerator generator,
            @Nullable ILeafProvider leafProvider) {

        super(modID, uid, unlocalizedName, authority, unlocalizedDescription,
                isDominant, branch, binomial);

        this.generator = generator;
        this.germlingModelProvider = germlingModelProvider;
        this.woodProvider = woodProvider;
        this.leafSpriteProvider = leafIconProvider;
        this.leafProvider = leafProvider == null
                ? new LeafProvider()
                : leafProvider;
    }

    @Override
    public IAlleleTreeSpecies build() {
        AlleleManager.alleleRegistry.registerAllele(
                this, EnumTreeChromosome.SPECIES);
        leafProvider.init(this);
        return this;
    }

    @Override
    public ITreeRoot getRoot() {
        return TreeManager.treeRoot;
    }

    @Override
    public AlleleTreeSpecies setPlantType(String type) {
        nativeType = type;
        return this;
    }

    @Override
    public AlleleTreeSpecies addFruitFamily(IFruitFamily family) {
        fruits.add(family);
        return this;
    }

    @Override
    public IAlleleTreeSpeciesBuilder setRarity(float rarity) {
        this.rarity = rarity;
        return this;
    }

    @Override
    public float getRarity() {
        return rarity;
    }

    @Override
    public IAlleleTreeSpeciesBuilder setGrowthProvider(
            IGrowthProvider growthProvider) {
        this.growthProvider = growthProvider;
        return this;
    }

    @Override
    public IGrowthProvider getGrowthProvider() {
        return growthProvider;
    }

    @Override
    public String getPlantType() {
        return nativeType;
    }

    @Override
    public List<IFruitFamily> getSuitableFruit() {
        return fruits;
    }

    @Override
    public ITreeGenerator getGenerator() {
        return generator;
    }

    @Override
    public ILeafSpriteProvider getLeafSpriteProvider() {
        return leafSpriteProvider;
    }

    @Override
    public int getSpriteColour(int renderPass) {
        return leafSpriteProvider.getColor(false);
    }

    @Override
    public ModelResourceLocation getGermlingModel(EnumGermlingType type) {
        return germlingModelProvider.getModel(type);
    }

    @Override
    public int getGermlingColour(EnumGermlingType type, int renderPass) {
        return germlingModelProvider.getSpriteColor(type, renderPass);
    }

    @Override
    public void registerModels(
            Item item,
            IModelManager manager,
            EnumGermlingType type) {
        germlingModelProvider.registerModels(item, manager, type);
    }

    @Override
    public IWoodProvider getWoodProvider() {
        return woodProvider;
    }

    @Override
    public ILeafProvider getLeafProvider() {
        return leafProvider;
    }

    @Override
    public float getResearchSuitability(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0.0F;
        }

        List<IFruitFamily> suitableFruit = getSuitableFruit();

        for (IFruitFamily fruitFamily : suitableFruit) {
            Collection<IFruitProvider> fruitProviders =
                    TreeManager.treeRoot.getFruitProvidersForFruitFamily(
                            fruitFamily);

            for (IFruitProvider fruitProvider : fruitProviders) {
                Map<ItemStack, Float> products = fruitProvider.getProducts();

                for (ItemStack stack : products.keySet()) {
                    if (ItemStack.isSameItem(stack, itemStack)) {
                        return 1.0F;
                    }
                }

                Map<ItemStack, Float> specialties =
                        fruitProvider.getSpecialty();

                for (ItemStack stack : specialties.keySet()) {
                    if (ItemStack.isSameItem(stack, itemStack)) {
                        return 1.0F;
                    }
                }
            }
        }

        return super.getResearchSuitability(itemStack);
    }

    @Override
    public int compareTo(IAlleleTreeSpecies other) {
        return 0;
    }
}

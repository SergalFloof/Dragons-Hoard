package dragonshoard.arboretum.botany.genetics.allele;


import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpeciesBuilder;
import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.core.genetics.alleles.AlleleSpecies;
import net.minecraft.world.item.Item;

public class AlleleFlowerSpecies extends AlleleSpecies
    implements IAlleleFlowerSpecies, IAlleleFlowerSpeciesBuilder {

    private final IFlowerType flowerType;
    private EnumAcidity acidity = EnumAcidity.NEUTRAL;
    private EnumMoisture moisture = EnumMoisture.NORMAL;

    public AlleleFlowerSpecies(
        String modId,
        String uid,
        String unlocalizedName,
        String authority,
        String unlocalizedDescription,
        boolean isDominant,
        IClassification branch,
        String binomial,
        IFlowerType flowerType
    ) {
        super(
            modId,
            uid,
            unlocalizedName,
            authority,
            unlocalizedDescription,
            isDominant,
            branch,
            binomial
        );
        this.flowerType = flowerType;
    }

    @Override
    public IAlleleFlowerSpeciesBuilder setPH(EnumAcidity acidity) {
        this.acidity = acidity;
        return this;
    }

    @Override
    public IAlleleFlowerSpeciesBuilder setMoisture(EnumMoisture moisture) {
        this.moisture = moisture;
        return this;
    }

    @Override
    public IAlleleFlowerSpecies build() {
        AlleleManager.alleleRegistry.registerAllele(this, EnumFlowerChromosome.SPECIES);
        return this;
    }

    @Override
    public ISpeciesRoot getRoot() {
        return BotanyCore.getFlowerRoot();
    }

    @Override
    public IFlowerType getType() {
        return flowerType;
    }

    @Override
    public EnumAcidity getPH() {
        return acidity;
    }

    @Override
    public EnumMoisture getMoisture() {
        return moisture;
    }

    @Override
    public int getSpriteColour(int renderPass) {
        return 0;
    }

    @Override
    public int getFlowerColor(EnumFlowerStage type, int renderPass) {
        return 0;
    }

    @Override
    public net.minecraft.client.resources.model.ModelResourceLocation getFlowerModel(
        EnumFlowerStage type,
        boolean flowered
    ) {
        return flowerType.getModel(type, flowered);
    }

    @Override
    public void registerModels(Item item, IModelManager manager, EnumFlowerStage type) {
        flowerType.registerModels(item, manager, type);
    }

    @Override
    public int compareTo(IAlleleFlowerSpecies other) {
        return 0;
    }
}
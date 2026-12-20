
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.HashMap;
import java.util.Map;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeChromosome;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpeciesBuilder;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeModelProvider;
import dragonshoard.arboretum.api.apiculture.IBeeRoot;
import dragonshoard.arboretum.api.apiculture.IBeeSpriteColourProvider;
import dragonshoard.arboretum.api.apiculture.IJubilanceProvider;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.apiculture.genetics.DefaultBeeModelProvider;
import dragonshoard.arboretum.apiculture.genetics.DefaultBeeSpriteColourProvider;
import dragonshoard.arboretum.apiculture.genetics.JubilanceDefault;
import dragonshoard.arboretum.apiculture.items.ItemHoneyComb;
import dragonshoard.arboretum.core.genetics.alleles.AlleleSpecies;
import dragonshoard.core.util.CoreItemStackUtil;

public class AlleleBeeSpecies extends AlleleSpecies
        implements IAlleleBeeSpecies, IAlleleBeeSpeciesBuilder {

    private final Map<ItemStack, Float> productChances = new HashMap<>();
    private final Map<ItemStack, Float> specialtyChances = new HashMap<>();

    private IBeeModelProvider beeModelProvider;
    private IBeeSpriteColourProvider beeSpriteColourProvider;
    private IJubilanceProvider jubilanceProvider;

    private boolean nocturnal = false;
    private boolean active = true;

    public AlleleBeeSpecies(
            String modId,
            String uid,
            String unlocalizedName,
            String authority,
            String unlocalizedDescription,
            boolean dominant,
            IClassification branch,
            String binomial,
            int primaryColor,
            int secondaryColor
    ) {
        super(
                modId,
                uid,
                unlocalizedName,
                authority,
                unlocalizedDescription,
                dominant,
                branch,
                binomial
        );

        beeModelProvider = DefaultBeeModelProvider.instance;
        beeSpriteColourProvider =
                new DefaultBeeSpriteColourProvider(primaryColor, secondaryColor);
        jubilanceProvider = JubilanceDefault.instance;
    }

    @Override
    public IAlleleBeeSpecies build() {
        if (!active) {
            AlleleManager.alleleRegistry.blacklistAllele(getUID());
        }

        AlleleManager.alleleRegistry.registerAllele(
                this,
                EnumBeeChromosome.SPECIES
        );

        return this;
    }

    @Override
    public IBeeRoot getRoot() {
        return BeeManager.beeRoot;
    }

    @Override
    public IAlleleBeeSpeciesBuilder addProduct(
            ItemStack product,
            Float chance
    ) {
    	if (product.isEmpty() || ItemHoneyComb.isInvalidComb(product)) {
    	    active = false;
    	    return this;
    	}
        if (product.isEmpty()) {
            throw new IllegalArgumentException("Tried to add empty product");
        }

        if (chance <= 0.0F || chance > 1.0F) {
            throw new IllegalArgumentException(
                    "chance must be in the range (0, 1]"
            );
        }

        productChances.put(product, chance);
        return this;
    }

    @Override
    public IAlleleBeeSpeciesBuilder addSpecialty(
            ItemStack specialty,
            Float chance
    ) {
    	if (specialty.isEmpty() || ItemHoneyComb.isInvalidComb(specialty)) {
    	    active = false;
    	    return this;
    	}
        if (specialty.isEmpty()) {
            throw new IllegalArgumentException("Tried to add empty specialty");
        }

        if (chance <= 0.0F || chance > 1.0F) {
            throw new IllegalArgumentException(
                    "chance must be in the range (0, 1]"
            );
        }

        specialtyChances.put(specialty, chance);
        return this;
    }

    @Override
    public IAlleleBeeSpeciesBuilder setJubilanceProvider(
            IJubilanceProvider provider
    ) {
        jubilanceProvider = provider;
        return this;
    }

    @Override
    public IAlleleBeeSpeciesBuilder setNocturnal() {
        nocturnal = true;
        return this;
    }

    @Override
    public IAlleleBeeSpeciesBuilder setCustomBeeModelProvider(
            IBeeModelProvider beeModelProvider
    ) {
        this.beeModelProvider = beeModelProvider;
        return this;
    }

    @Override
    public IAlleleBeeSpeciesBuilder setCustomBeeSpriteColourProvider(
            IBeeSpriteColourProvider beeSpriteColourProvider
    ) {
        this.beeSpriteColourProvider = beeSpriteColourProvider;
        return this;
    }

    /* RESEARCH */

    @Override
    public float getResearchSuitability(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0.0F;
        }

        for (ItemStack product : productChances.keySet()) {
            if (CoreItemStackUtil.isIdenticalItem(product, itemStack)) {
                return 1.0F;
            }
        }

        for (ItemStack specialty : specialtyChances.keySet()) {
            if (CoreItemStackUtil.isIdenticalItem(specialty, itemStack)) {
                return 1.0F;
            }
        }

        return super.getResearchSuitability(itemStack);
    }

    @Override
    public NonNullList<ItemStack> getResearchBounty(
            Level level,
            GameProfile researcher,
            IIndividual individual,
            int bountyLevel
    ) {
        NonNullList<ItemStack> bounty = NonNullList.create();

        bounty.addAll(
                super.getResearchBounty(
                        level,
                        researcher,
                        individual,
                        bountyLevel
                )
        );

        if (bountyLevel > 10) {
            for (ItemStack specialty : specialtyChances.keySet()) {
                bounty.add(copyWithRandomSize(
                        specialty,
                        bountyLevel / 2,
                        level.getRandom()
                ));
            }
        }

        for (ItemStack product : productChances.keySet()) {
            bounty.add(copyWithRandomSize(
                    product,
                    bountyLevel / 2,
                    level.getRandom()
            ));
        }

        return bounty;
    }

    private static ItemStack copyWithRandomSize(
            ItemStack template,
            int max,
            RandomSource random
    ) {
        int size = max <= 0 ? 1 : random.nextInt(max);

        return template.copyWithCount(
                Math.min(size, template.getMaxStackSize())
        );
    }

    /* OTHER */

    @Override
    public boolean isNocturnal() {
        return nocturnal;
    }

    @Override
    public Map<ItemStack, Float> getProductChances() {
        return productChances;
    }

    @Override
    public Map<ItemStack, Float> getSpecialtyChances() {
        return specialtyChances;
    }

    @Override
    public boolean isJubilant(IBeeGenome genome, IBeeHousing housing) {
        return jubilanceProvider.isJubilant(this, genome, housing);
    }

    @Override
    public void registerModels(Item item, IModelManager manager) {
        beeModelProvider.registerModels(item, manager);
    }

    @Override
    public ResourceLocation getModel(EnumBeeType type) {
        return beeModelProvider.getModel(type);
    }

    @Override
    public int getSpriteColour(int renderPass) {
        return beeSpriteColourProvider.getSpriteColour(renderPass);
    }
    
    public boolean isActive() {
        return active;
    }
}

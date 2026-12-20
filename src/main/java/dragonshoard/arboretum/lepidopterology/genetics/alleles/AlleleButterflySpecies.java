
package dragonshoard.arboretum.lepidopterology.genetics.alleles;

import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpeciesBuilder;
import dragonshoard.arboretum.api.lepidopterology.IButterflyRoot;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.alleles.AlleleSpecies;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public class AlleleButterflySpecies extends AlleleSpecies
        implements IAlleleButterflySpecies, IAlleleButterflySpeciesBuilder {

    private final String texture;
    private final Color serumColour;

    private float rarity = 0.1F;
    private float flightDistance = 5.0F;
    private boolean isActualNocturnal = false;

    private final Set<TagKey<Biome>> spawnBiomes = new HashSet<>();

    private final Map<ItemStack, Float> butterflyLoot = new HashMap<>();
    private final Map<ItemStack, Float> caterpillarLoot = new HashMap<>();

    public AlleleButterflySpecies(
            String uid,
            String unlocalizedName,
            String authority,
            String unlocalizedDescription,
            String modID,
            String texturePath,
            boolean isDominant,
            IClassification branch,
            String binomial,
            Color serumColour
    ) {
        super(
                modID,
                uid,
                unlocalizedName,
                authority,
                unlocalizedDescription,
                isDominant,
                branch,
                binomial
        );

        this.serumColour = serumColour;
        this.texture = texturePath;
    }

    @Override
    public IAlleleButterflySpecies build() {
        AlleleManager.alleleRegistry.registerAllele(this, EnumButterflyChromosome.SPECIES);
        return this;
    }

    @Override
    public IButterflyRoot getRoot() {
        return ButterflyManager.butterflyRoot;
    }

    @Override
    public AlleleButterflySpecies setRarity(float rarity) {
        this.rarity = rarity;
        return this;
    }

    @Override
    public AlleleButterflySpecies setFlightDistance(float flightDistance) {
        this.flightDistance = flightDistance;
        return this;
    }

    @Override
    public AlleleButterflySpecies setNocturnal() {
        this.isActualNocturnal = true;
        return this;
    }

    public AlleleButterflySpecies addSpawnBiomes(Set<TagKey<Biome>> biomeTags) {
        spawnBiomes.addAll(biomeTags);
        return this;
    }

    public AlleleButterflySpecies addSpawnBiome(TagKey<Biome> biomeTag) {
        spawnBiomes.add(biomeTag);
        return this;
    }

    @Override
    public String getEntityTexture() {
        return getModID() + ":" + Constants.TEXTURE_PATH_ENTITIES + "/" + texture + ".png";
    }

    @Override
    public String getItemTexture() {
        return getModID() + ":item/" + texture;
    }

    @Override
    public Set<TagKey<Biome>> getSpawnBiomes() {
        return spawnBiomes;
    }

    @Override
    public boolean strictSpawnMatch() {
        return false;
    }

    /* RESEARCH */

    @Override
    public int getComplexity() {
        return (int) (1.35F / rarity * 1.5);
    }

    @Override
    public float getResearchSuitability(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0.0F;
        }

        if (itemStack.is(Items.GLASS_BOTTLE)) {
            return 0.9F;
        }

        for (ItemStack stack : butterflyLoot.keySet()) {
            if (ItemStack.isSameItem(stack, itemStack)) {
                return 1.0F;
            }
        }

        for (ItemStack stack : caterpillarLoot.keySet()) {
            if (ItemStack.isSameItem(stack, itemStack)) {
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
        ItemStack serum = getRoot().getMemberStack(
                individual.copy(),
                EnumFlutterType.SERUM
        );

        NonNullList<ItemStack> bounty = NonNullList.create();
        bounty.add(serum);

        return bounty;
    }

    /* OTHER */

    @Override
    public boolean isSecret() {
        return rarity < 0.25F;
    }

    @Override
    public float getRarity() {
        return rarity;
    }

    @Override
    public float getFlightDistance() {
        return flightDistance;
    }

    @Override
    public boolean isNocturnal() {
        return isActualNocturnal;
    }

    @Override
    public Map<ItemStack, Float> getButterflyLoot() {
        return butterflyLoot;
    }

    @Override
    public Map<ItemStack, Float> getCaterpillarLoot() {
        return caterpillarLoot;
    }

    @Override
    public int getSpriteColour(int renderPass) {
        if (renderPass > 0) {
            return serumColour.getRGB() & 0xFFFFFF;
        }

        return 0xFFFFFF;
    }

    @Override
    public void registerSprites() {
        // Sprite registration is handled by the modern texture-atlas stitching event.
    }
}

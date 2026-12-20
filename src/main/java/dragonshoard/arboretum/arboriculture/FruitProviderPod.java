
package dragonshoard.arboretum.arboriculture;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.EnumTreeChromosome;
import dragonshoard.arboretum.api.arboriculture.IAlleleFruit;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.IFruitFamily;
import dragonshoard.arboretum.core.utils.BlockUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class FruitProviderPod extends FruitProviderNone {

	public enum EnumPodType {
	    COCOA,
	    DATES,
	    PAPAYA,
	    BANANA,
	    COCONUT,
	    PLANTAIN,
	    RED_BANANA,
	    PAPAYIMAR;

	    public String getModelName() {
	        return toString().toLowerCase(Locale.ENGLISH);
	    }
	}
	
    @Nullable
    private String modID;

    private final EnumPodType type;
    private final List<Supplier<ItemStack>> drops =
            new ArrayList<>();

    private boolean useSappinessForSpawn;

    public FruitProviderPod(
            String unlocalizedDescription,
            IFruitFamily family,
            EnumPodType type,
            ItemStack... dropOnMature) {

        super(unlocalizedDescription, family);

        this.type = type;

        for (ItemStack drop : dropOnMature) {
            drops.add(drop::copy);
        }
    }

    public FruitProviderPod(
            String unlocalizedDescription,
            IFruitFamily family,
            EnumPodType type,
            Supplier<ItemStack> dropOnMature) {

        super(unlocalizedDescription, family);

        this.type = type;
        drops.add(dropOnMature);
    }
    public FruitProviderPod setUseSappinessForSpawn(boolean enabled) {
        this.useSappinessForSpawn = enabled;
        return this;
    }
    @Override
    public boolean requiresFruitBlocks() {
        return true;
    }

    @Override
    public NonNullList<ItemStack> getFruits(
            @Nullable ITreeGenome genome,
            Level level,
            BlockPos pos,
            int ripeningTime) {

        if (drops.isEmpty() || ripeningTime < 2) {
            return NonNullList.create();
        }

        NonNullList<ItemStack> products = NonNullList.create();

        for (Supplier<ItemStack> supplier : drops) {
            ItemStack stack = supplier.get();

            if (stack.isEmpty()) {
                continue;
            }

            if (type == EnumPodType.BANANA
                    || type == EnumPodType.RED_BANANA
                    || type == EnumPodType.PLANTAIN) {

                ItemStack single = stack.copy();
                single.setCount(1);

                for (int i = 0; i < stack.getCount(); i++) {
                    products.add(single.copy());
                }
            } else {
                products.add(stack.copy());
            }
        }

        return products;
    }

    @Override
    public boolean trySpawnFruitBlock(
            ITreeGenome genome,
            Level level,
            Random random,
            BlockPos pos) {

    	float fruitChance = useSappinessForSpawn
    	        ? genome.getSappiness()
    	        : getFruitChance(genome, level, pos);

    	if (random.nextFloat() > fruitChance) {
    	    return false;
    	}

        if (type == EnumPodType.COCOA) {
            return BlockUtil.tryPlantCocoaPod(level, pos);
        }

        IAlleleFruit activeAllele =
                (IAlleleFruit) genome.getActiveAllele(
                        EnumTreeChromosome.FRUITS
                );

        return TreeManager.treeRoot.setFruitBlock(
                level,
                genome,
                activeAllele,
                genome.getYield(),
                pos
        );
    }

    @Nullable
    @Override
    public ResourceLocation getSprite(
            ITreeGenome genome,
            BlockGetter level,
            BlockPos pos,
            int ripeningTime) {
        return null;
    }

    @Nullable
    @Override
    public ResourceLocation getDecorativeSprite() {
        return null;
    }

    @Override
    public Map<ItemStack, Float> getProducts() {
        Map<ItemStack, Float> resolved = new HashMap<>();

        for (Supplier<ItemStack> supplier : drops) {
            ItemStack stack = supplier.get();

            if (!stack.isEmpty()) {
                resolved.put(stack, 1.0F);
            }
        }

        return Collections.unmodifiableMap(resolved);
    }

    @Override
    public void registerSprites() {
        // Pod providers do not use leaf overlay sprites.
    }

    @Override
    public String getModelName() {
        return type.getModelName();
    }
    
    public FruitProviderPod setModID(String modID) {
        this.modID = modID;
        return this;
    }
    
    @Override
    public String getModID() {
        return modID != null ? modID : super.getModID();
    }
}

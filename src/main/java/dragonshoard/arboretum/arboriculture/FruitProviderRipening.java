
package dragonshoard.arboretum.arboriculture;

import java.awt.Color;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.genetics.IFruitFamily;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class FruitProviderRipening extends FruitProviderNone {

    private final Map<Supplier<ItemStack>, Float> products =
            new HashMap<>();

    private int colourCallow = 0xffffff;
    private int diffR;
    private int diffG;
    private int diffB;
    
    @Nullable
    private ResourceLocation sprite;
    
    @Nullable
    private String modID;

    public FruitProviderRipening(
            String unlocalizedDescription,
            IFruitFamily family,
            ItemStack product,
            float modifier) {

        this(
                unlocalizedDescription,
                family,
                () -> product,
                modifier
        );
    }

    public FruitProviderRipening(
            String unlocalizedDescription,
            IFruitFamily family,
            Supplier<ItemStack> product,
            float modifier) {

        super(unlocalizedDescription, family);
        products.put(product, modifier);
    }

    public FruitProviderRipening setColours(Color ripe, Color callow) {
        colourCallow = callow.getRGB();
        int ripeRGB = ripe.getRGB();

        diffR = ((ripeRGB >> 16) & 255) - ((colourCallow >> 16) & 255);
        diffG = ((ripeRGB >> 8) & 255) - ((colourCallow >> 8) & 255);
        diffB = (ripeRGB & 255) - (colourCallow & 255);

        return this;
    }

    public FruitProviderRipening setRipeningPeriod(int period) {
        ripeningPeriod = period;
        return this;
    }
    
    public FruitProviderRipening setSprite(ResourceLocation sprite) {
        this.sprite = sprite;
        return this;
    }

    private float getRipeningStage(int ripeningTime) {
        if (ripeningPeriod <= 0 || ripeningTime >= ripeningPeriod) {
            return 1.0F;
        }

        return Math.max(0.0F, (float) ripeningTime / ripeningPeriod);
    }

    @Override
    public NonNullList<ItemStack> getFruits(
            ITreeGenome genome,
            Level level,
            BlockPos pos,
            int ripeningTime) {

        NonNullList<ItemStack> fruit = NonNullList.create();

        for (Map.Entry<Supplier<ItemStack>, Float> entry :
                products.entrySet()) {

            if (level.getRandom().nextFloat() <= entry.getValue()) {
                ItemStack stack = entry.getKey().get();

                if (!stack.isEmpty()) {
                    fruit.add(stack.copy());
                }
            }
        }

        return fruit;
    }

    @Override
    public Map<ItemStack, Float> getProducts() {
        Map<ItemStack, Float> resolved = new HashMap<>();

        for (Map.Entry<Supplier<ItemStack>, Float> entry :
                products.entrySet()) {

            ItemStack stack = entry.getKey().get();

            if (!stack.isEmpty()) {
                resolved.put(stack, entry.getValue());
            }
        }

        return Collections.unmodifiableMap(resolved);
    }

    @Override
    public boolean isFruitLeaf(
            ITreeGenome genome,
            Level level,
            BlockPos pos) {
        return true;
    }

    @Override
    public int getColour(
            ITreeGenome genome,
            BlockGetter level,
            BlockPos pos,
            int ripeningTime) {
        return getColour(getRipeningStage(ripeningTime));
    }

    private int getColour(float stage) {
        int r = ((colourCallow >> 16) & 255) + (int) (diffR * stage);
        int g = ((colourCallow >> 8) & 255) + (int) (diffG * stage);
        int b = (colourCallow & 255) + (int) (diffB * stage);

        return ((r & 255) << 16)
                | ((g & 255) << 8)
                | (b & 255);
    }

    @Override
    public int getDecorativeColor() {
        return getColour(1.0F);
    }
    
    @Nullable
    @Override
    public ResourceLocation getSprite(
            ITreeGenome genome,
            BlockGetter level,
            BlockPos pos,
            int ripeningTime) {

        return sprite != null
                ? sprite
                : super.getSprite(genome, level, pos, ripeningTime);
    }

    @Nullable
    @Override
    public ResourceLocation getDecorativeSprite() {
        return sprite != null
                ? sprite
                : super.getDecorativeSprite();
    }
    
    public FruitProviderRipening setModID(String modID) {
        this.modID = modID;
        return this;
    }
    
    @Override
    public String getModID() {
        return modID != null ? modID : super.getModID();
    }
}

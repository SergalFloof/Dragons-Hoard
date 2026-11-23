
package dragonshoard.binnie.extratrees.genetics.fruits;

import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import java.awt.Color;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class ETFruitProviderRipening extends ETFruitProviderNone {

    private int ripeningPeriod;
    private int colourCallow = 0xffffff;

    private int diffR;
    private int diffG;
    private int diffB;

    @Nullable
    private final FruitSprite sprite;

    public ETFruitProviderRipening(String name, IFruitFamily family, FruitSprite sprite) {
        super(name, family);
        this.sprite = sprite;
    }

    public ETFruitProviderRipening setColours(Color ripe, Color callow) {
        this.colourCallow = callow.getRGB();

        int ripeRGB = ripe.getRGB();

        this.diffR = (ripeRGB >> 16 & 255) - (this.colourCallow >> 16 & 255);
        this.diffG = (ripeRGB >> 8 & 255) - (this.colourCallow >> 8 & 255);
        this.diffB = (ripeRGB & 255) - (this.colourCallow & 255);

        return this;
    }

    public ETFruitProviderRipening setRipeningPeriod(int period) {
        this.ripeningPeriod = period;
        return this;
    }

    private float getRipeningStage(int ripeningTime) {
        if (ripeningTime >= this.ripeningPeriod) {
            return 1.0F;
        }

        return (float) ripeningTime / this.ripeningPeriod;
    }

    @Override
    public int getRipeningPeriod() {
        return this.ripeningPeriod;
    }

    @Override
    public int getColour(
            ITreeGenome genome,
            BlockGetter world,
            BlockPos pos,
            int ripeningTime) {

        float stage = getRipeningStage(ripeningTime);
        return getColour(stage);
    }

    @Override
    public NonNullList<ItemStack> getFruits(
            ITreeGenome genome,
            Level world,
            BlockPos pos,
            int ripeningTime) {

        NonNullList<ItemStack> product = NonNullList.create();

        for (Map.Entry<ItemStack, Float> entry : this.products.entrySet()) {
            if (world.getRandom().nextFloat() <= entry.getValue()) {
                product.add(entry.getKey().copy());
            }
        }

        return product;
    }

    private int getColour(float stage) {
        int r = (this.colourCallow >> 16 & 255) + (int) (this.diffR * stage);
        int g = (this.colourCallow >> 8 & 255) + (int) (this.diffG * stage);
        int b = (this.colourCallow & 255) + (int) (this.diffB * stage);

        return (r & 255) << 16 | (g & 255) << 8 | b & 255;
    }

    @Override
    public boolean isFruitLeaf(ITreeGenome genome, Level world, BlockPos pos) {
        return true;
    }

    @Override
    public void registerSprites() {
    }

    @Nullable
    @Override
    public ResourceLocation getSprite(
            ITreeGenome genome,
            BlockGetter world,
            BlockPos pos,
            int ripeningTime) {

        return this.sprite != null ? this.sprite.getLocation() : null;
    }

    @Nullable
    @Override
    public ResourceLocation getDecorativeSprite() {
        return this.sprite != null ? this.sprite.getLocation() : null;
    }

    @Override
    public int getDecorativeColor() {
        return getColour(1.0F);
    }
}

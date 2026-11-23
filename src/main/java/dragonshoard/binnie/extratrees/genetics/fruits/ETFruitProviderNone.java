
package dragonshoard.binnie.extratrees.genetics.fruits;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class ETFruitProviderNone implements IFruitProvider {

    protected final Map<ItemStack, Float> products;
    protected final IFruitFamily family;
    protected final String name;

    protected static final int RIPENING_PERIOD = 2;

    public ETFruitProviderNone(String name, IFruitFamily family) {
        this.name = name;
        this.family = family;
        this.products = new HashMap<>();
    }

    public void addDrop(ItemStack product, float chance) {
        this.products.put(product, chance);
    }

    @Override
    public Map<ItemStack, Float> getSpecialty() {
        return Collections.emptyMap();
    }

    @Override
    public int getDecorativeColor() {
        return 0xFFFFFF;
    }

    @Override
    public String getModID() {
        return Constants.EXTRA_TREES_MOD_ID;
    }

    @Override
    public int getColour(ITreeGenome genome, BlockGetter world, BlockPos pos, int ripeningTime) {
        return 0xFFFFFF;
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocal("extratrees.fruits." + name);
    }

    public String getName() {
        return name;
    }

    @Override
    public IFruitFamily getFamily() {
        return this.family;
    }

    @Override
    public int getRipeningPeriod() {
        return RIPENING_PERIOD;
    }

    @Override
    public Map<ItemStack, Float> getProducts() {
        return Collections.unmodifiableMap(products);
    }

    @Override
    public boolean isFruitLeaf(ITreeGenome genome, Level world, BlockPos pos) {
        return false;
    }

    @Override
    public NonNullList<ItemStack> getFruits(
            ITreeGenome genome,
            Level world,
            BlockPos pos,
            int ripeningTime) {

        return NonNullList.create();
    }

    @Nullable
    @Override
    public String getModelName() {
        return null;
    }

    @Nullable
    @Override
    public ResourceLocation getSprite(
            ITreeGenome genome,
            BlockGetter world,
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
    public boolean requiresFruitBlocks() {
        return false;
    }

    @Override
    public boolean trySpawnFruitBlock(
            ITreeGenome genome,
            Level world,
            Random random,
            BlockPos pos) {

        return false;
    }

    @Override
    public void registerSprites() {
    }
}

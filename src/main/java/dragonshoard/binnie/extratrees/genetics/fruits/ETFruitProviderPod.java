
package dragonshoard.binnie.extratrees.genetics.fruits;

import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import java.util.Map;
import java.util.Random;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ETFruitProviderPod extends ETFruitProviderNone {

    @Nullable
    private final FruitPod pod;

    public ETFruitProviderPod(String name, IFruitFamily family, FruitPod pod) {
        super(name, family);
        this.pod = pod;
    }

    @Override
    public boolean trySpawnFruitBlock(
            ITreeGenome genome,
            Level world,
            Random random,
            BlockPos pos) {

        if (random.nextFloat() > genome.getSappiness()) {
            return false;
        }

        IAlleleFruit activeAllele =
                (IAlleleFruit) genome.getActiveAllele(EnumTreeChromosome.FRUITS);

        return TreeManager.treeRoot.setFruitBlock(
                world,
                genome,
                activeAllele,
                genome.getYield(),
                pos
        );
    }

    @Override
    public NonNullList<ItemStack> getFruits(
            ITreeGenome genome,
            Level world,
            BlockPos pos,
            int ripeningTime) {

        NonNullList<ItemStack> products = NonNullList.create();

        if (this.pod != null && ripeningTime >= RIPENING_PERIOD) {
            for (Map.Entry<ItemStack, Float> product : this.products.entrySet()) {
                ItemStack single = product.getKey().copy();
                single.setCount(1);

                for (int i = 0; i < product.getKey().getCount(); ++i) {
                    if (world.getRandom().nextFloat() <= product.getValue()) {
                        products.add(single.copy());
                    }
                }
            }
        }

        return products;
    }

    @Override
    public boolean requiresFruitBlocks() {
        return true;
    }

    @Nullable
    @Override
    public String getModelName() {
        return this.pod != null ? this.pod.getModelName() : null;
    }
}

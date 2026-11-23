package dragonshoard.binnie.extrabees.utils;

import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IHiveDrop;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.apiculture.genetics.IBeeDefinition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;

public class HiveDrop implements IHiveDrop {

    private final IAllele[] template;
    private final NonNullList<ItemStack> extra;
    private final double chance;

    private double ignobleShare = 0.0;

    public HiveDrop(IBeeDefinition species, double chance) {
        this(species.getTemplate(), NonNullList.create(), chance);
    }

    public HiveDrop(IAlleleBeeSpecies species, double chance) {
        this(
                Utils.getBeeRoot().getTemplate(species),
                NonNullList.create(),
                chance
        );
    }

    public HiveDrop(
            IAllele[] template,
            NonNullList<ItemStack> extra,
            double chance
    ) {
        this.extra = extra;
        this.template = template;
        this.chance = chance;
    }

    public HiveDrop setIgnobleShare(double share) {
        this.ignobleShare = share;
        return this;
    }

    @Override
    public NonNullList<ItemStack> getExtraItems(
            BlockGetter world,
            BlockPos pos,
            int fortune
    ) {
        NonNullList<ItemStack> ret = NonNullList.create();

        for (ItemStack stack : this.extra) {
            ret.add(stack.copy());
        }

        return ret;
    }

    @Override
    public double getChance(
            BlockGetter world,
            BlockPos pos,
            int fortune
    ) {
        return this.chance;
    }

    @Override
    public double getIgnobleChance(
            BlockGetter world,
            BlockPos pos,
            int fortune
    ) {
        return this.ignobleShare;
    }

    @Override
    public IBee getBeeType(BlockGetter world, BlockPos pos) {
        return Utils.getBeeRoot().getBee(
                Utils.getBeeRoot().templateAsGenome(this.template)
        );
    }
}
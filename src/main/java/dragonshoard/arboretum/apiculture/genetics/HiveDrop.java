package dragonshoard.arboretum.apiculture.genetics;

import java.util.Collections;

import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IHiveDrop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;

public class HiveDrop implements IHiveDrop {

    private final IBeeDefinition beeTemplate;
    private final NonNullList<ItemStack> additional = NonNullList.create();
    private final double chance;
    private double ignobleShare = 0.0;

    public HiveDrop(double chance, IBeeDefinition beeTemplate, ItemStack... bonus) {
        this.beeTemplate = beeTemplate;
        this.chance = chance;

        Collections.addAll(this.additional, bonus);
    }

    public HiveDrop setIgnobleShare(double share) {
        this.ignobleShare = share;
        return this;
    }

    @Override
    public IBee getBeeType(BlockGetter world, BlockPos pos) {
        return beeTemplate.getIndividual();
    }

    @Override
    public NonNullList<ItemStack> getExtraItems(BlockGetter world, BlockPos pos, int fortune) {
        NonNullList<ItemStack> drops = NonNullList.create();

        for (ItemStack stack : additional) {
            drops.add(stack.copy());
        }

        return drops;
    }

    @Override
    public double getChance(BlockGetter world, BlockPos pos, int fortune) {
        return chance;
    }

    @Override
    public double getIgnobleChance(BlockGetter world, BlockPos pos, int fortune) {
        return ignobleShare;
    }
}
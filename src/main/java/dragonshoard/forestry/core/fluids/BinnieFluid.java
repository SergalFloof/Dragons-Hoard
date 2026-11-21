package dragonshoard.forestry.core.fluids;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.registries.RegistryObject;

public final class BinnieFluid {

    private final FluidType type;

    private final RegistryObject<net.minecraftforge.fluids.FluidType> fluidType;
    private final RegistryObject<FlowingFluid> source;
    private final RegistryObject<FlowingFluid> flowing;
    private final RegistryObject<LiquidBlock> block;
    private final RegistryObject<Item> bucket;

    public BinnieFluid(
            FluidType type,
            RegistryObject<net.minecraftforge.fluids.FluidType> fluidType,
            RegistryObject<FlowingFluid> source,
            RegistryObject<FlowingFluid> flowing,
            RegistryObject<LiquidBlock> block,
            RegistryObject<Item> bucket) {

        this.type = type;
        this.fluidType = fluidType;
        this.source = source;
        this.flowing = flowing;
        this.block = block;
        this.bucket = bucket;
    }

    public FluidType getType() {
        return type;
    }

    public net.minecraftforge.fluids.FluidType getFluidType() {
        return fluidType.get();
    }

    public FlowingFluid getFluid() {
        return source.get();
    }

    public FlowingFluid getSource() {
        return source.get();
    }

    public FlowingFluid getFlowing() {
        return flowing.get();
    }

    public LiquidBlock getBlock() {
        return block.get();
    }

    public Item getBucket() {
        return bucket.get();
    }

    public RegistryObject<FlowingFluid> getSourceRegistryObject() {
        return source;
    }

    public RegistryObject<FlowingFluid> getFlowingRegistryObject() {
        return flowing;
    }

    public RegistryObject<LiquidBlock> getBlockRegistryObject() {
        return block;
    }

    public RegistryObject<Item> getBucketRegistryObject() {
        return bucket;
    }
}
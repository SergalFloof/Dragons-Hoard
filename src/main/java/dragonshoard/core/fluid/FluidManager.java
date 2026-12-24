
package dragonshoard.core.fluid;

import java.util.LinkedHashMap;
import java.util.Map;

import dragonshoard.DragonsHoard;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class FluidManager {

    private static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(
                    ForgeRegistries.Keys.FLUID_TYPES,
                    DragonsHoard.MOD_ID
            );

    private static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS =
            DeferredRegister.create(
                    ForgeRegistries.FLUIDS,
                    DragonsHoard.MOD_ID
            );

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    DragonsHoard.MOD_ID
            );

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    DragonsHoard.MOD_ID
            );

    private static final Map<BCFluid, FluidEntry> FLUID_ENTRIES =
            new LinkedHashMap<>();

    private FluidManager() {
    }

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    /**
     * Registers a BuildCraft fluid and its associated block and bucket.
     *
     * Call before the DeferredRegisters are attached to the mod event bus.
     */
    public static <F extends BCFluid> F register(F fluid) {

        if (fluid == null) {
            throw new IllegalArgumentException("Fluid cannot be null!");
        }

        if (FLUID_ENTRIES.containsKey(fluid)) {
            return fluid;
        }

        String fluidName = fluid.getFluidName();
        String blockName = fluid.getBlockName();

        if (fluidName == null || fluidName.isBlank()) {
            throw new IllegalArgumentException("Fluid name cannot be empty!");
        }

        if (blockName == null || blockName.isBlank()) {
            throw new IllegalArgumentException("Fluid block name cannot be empty!");
        }

        String blockPath = "fluid_block_" + sanitize(blockName);
        String bucketPath = sanitize(fluidName) + "_bucket";

        FluidEntry entry = new FluidEntry(
                fluid,
                sanitize(fluidName),
                blockPath,
                bucketPath
        );

        FLUID_ENTRIES.put(fluid, entry);

        return fluid;
    }

    private static String sanitize(String name) {
        return name.toLowerCase()
                .replace(' ', '_')
                .replace('.', '_')
                .replace('/', '_');
    }

    public static FluidEntry getEntry(BCFluid fluid) {
        return FLUID_ENTRIES.get(fluid);
    }

    public static FlowingFluid getFluid(BCFluid fluid) {
        FluidEntry entry = FLUID_ENTRIES.get(fluid);
        return entry == null ? null : entry.source.get();
    }

    public static FlowingFluid getFlowingFluid(BCFluid fluid) {
        FluidEntry entry = FLUID_ENTRIES.get(fluid);
        return entry == null ? null : entry.flowing.get();
    }

    public static BCFluidBlock getBlock(BCFluid fluid) {
        FluidEntry entry = FLUID_ENTRIES.get(fluid);
        return entry == null ? null : entry.block.get();
    }

    public static Item getBucket(BCFluid fluid) {
        FluidEntry entry = FLUID_ENTRIES.get(fluid);
        return entry == null ? null : entry.bucket.get();
    }

    public static Map<BCFluid, FluidEntry> getRegisteredFluids() {
        return Map.copyOf(FLUID_ENTRIES);
    }

    public static final class FluidEntry {

        private final BCFluid fluidType;

        private final RegistryObject<FluidType> type;
        private final RegistryObject<FlowingFluid> source;
        private final RegistryObject<FlowingFluid> flowing;
        private final RegistryObject<BCFluidBlock> block;
        private final RegistryObject<Item> bucket;

        private FluidEntry(
                BCFluid fluidType,
                String fluidPath,
                String blockPath,
                String bucketPath
        ) {
            this.fluidType = fluidType;

            this.type = FLUID_TYPES.register(
                    fluidPath,
                    () -> fluidType
            );

            this.source = FLUIDS.register(
                    fluidPath,
                    () -> new ForgeFlowingFluid.Source(
                            createProperties()
                    )
            );

            this.flowing = FLUIDS.register(
                    "flowing_" + fluidPath,
                    () -> new ForgeFlowingFluid.Flowing(
                            createProperties()
                    )
            );

            this.block = BLOCKS.register(
                    blockPath,
                    () -> new BCFluidBlock(
                            this.source,
                            this.fluidType
                    )
            );

            this.bucket = ITEMS.register(
                    bucketPath,
                    () -> new BucketItem(
                            this.source,
                            new Item.Properties()
                                    .craftRemainder(Items.BUCKET)
                                    .stacksTo(1)
                    )
            );
        }

        private ForgeFlowingFluid.Properties createProperties() {
            return new ForgeFlowingFluid.Properties(
                    this.type,
                    this.source,
                    this.flowing
            )
                    .block(this.block)
                    .bucket(this.bucket);
        }

        public BCFluid getFluidType() {
            return fluidType;
        }

        public RegistryObject<FluidType> getType() {
            return type;
        }

        public RegistryObject<FlowingFluid> getSource() {
            return source;
        }

        public RegistryObject<FlowingFluid> getFlowing() {
            return flowing;
        }

        public RegistryObject<BCFluidBlock> getBlock() {
            return block;
        }

        public RegistryObject<Item> getBucket() {
            return bucket;
        }
    }
}

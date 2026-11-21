package dragonshoard.binnie.core.liquid;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import dragonshoard.binnie.core.Constants;
import dragonshoard.forestry.core.fluids.BinnieFluid;
import dragonshoard.forestry.core.fluids.FluidType;
import dragonshoard.forestry.core.fluids.IFluidDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;

import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ManagerLiquid {

    public static final String WATER = "water";
    public static final String CREOSOTE = "fluid.creosote";

    private final DeferredRegister<net.minecraftforge.fluids.FluidType> fluidTypes =
            DeferredRegister.create(
                    ForgeRegistries.Keys.FLUID_TYPES,
                    Constants.CORE_MOD_ID
            );

    private final DeferredRegister<net.minecraft.world.level.material.Fluid> fluids =
            DeferredRegister.create(
                    ForgeRegistries.FLUIDS,
                    Constants.CORE_MOD_ID
            );

    private final DeferredRegister<Block> blocks =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    Constants.CORE_MOD_ID
            );

    private final DeferredRegister<Item> items =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    Constants.CORE_MOD_ID
            );

    private final Map<String, FluidType> fluidDefinitions =
            new LinkedHashMap<>();

    private final Map<String, BinnieFluid> registeredFluids =
            new LinkedHashMap<>();

    private boolean registriesAttached;

    /*
     * Creates all Binnie fluid definitions.
     *
     * This must be called before register(IEventBus), because DeferredRegister
     * entries must be created before their registries are attached.
     */
    public void createLiquids(IFluidDefinition[] definitions) {

        if (registriesAttached) {
            throw new IllegalStateException(
                    "Binnie fluids must be defined before registry attachment."
            );
        }

        for (IFluidDefinition definition : definitions) {

            if (definition == null) {
                continue;
            }

            FluidType type = definition.getType();

            if (type == null) {
                continue;
            }

            String identifier = type.getIdentifier().toLowerCase(Locale.ROOT);

            if (fluidDefinitions.containsKey(identifier)) {
                continue;
            }

            fluidDefinitions.put(identifier, type);

            BinnieFluid fluid = createLiquid(type);

            registeredFluids.put(identifier, fluid);
        }
    }

    /*
     * Registers one Binnie fluid and all of its associated objects.
     */
    private BinnieFluid createLiquid(FluidType type) {

        ResourceLocation id = ResourceLocation.tryParse(type.getIdentifier());

        if (id == null) {
            throw new IllegalArgumentException(
                    "Invalid Binnie fluid identifier: " + type.getIdentifier()
            );
        }

        String path = id.getPath();
        String registryName = path.replace('.', '_');

        /*
         * These references are assigned immediately below.
         * Forge evaluates the registration suppliers later, after all
         * references have been populated.
         */
        FluidReferences references = new FluidReferences();

        RegistryObject<net.minecraftforge.fluids.FluidType> fluidType =
                fluidTypes.register(
                        path,
                        () -> createForgeFluidType(type)
                );

        references.source = fluids.register(
                path,
                () -> new ForgeFlowingFluid.Source(
                        createFluidProperties(fluidType, references)
                )
        );

        references.flowing = fluids.register(
                "flowing_" + registryName,
                () -> new ForgeFlowingFluid.Flowing(
                        createFluidProperties(fluidType, references)
                )
        );

        references.block = blocks.register(
                registryName,
                () -> new BlockBinnieFluid(
                        references.source,
                        BlockBehaviour.Properties.of()
                                .noCollission()
                                .strength(100.0F)
                                .replaceable()
                                .randomTicks(),
                        type
                )
        );

        references.bucket = items.register(
                registryName + "_bucket",
                () -> new BucketItem(
                        references.source,
                        new Item.Properties()
                                .craftRemainder(Items.BUCKET)
                                .stacksTo(1)
                )
        );

        BinnieFluid entry = new BinnieFluid(
                type,
                fluidType,
                references.source,
                references.flowing,
                references.block,
                references.bucket
        );

        type.setRegisteredFluid(entry);

        return entry;
    }

    /*
     * Creates the Forge fluid type associated with a Binnie fluid.
     */
    private net.minecraftforge.fluids.FluidType createForgeFluidType(
            FluidType type) {

        return new net.minecraftforge.fluids.FluidType(
                net.minecraftforge.fluids.FluidType.Properties.create()
                        .density(1000)
                        .viscosity(1000)
                        .temperature(300)
        ) {

            @Override
            public void initializeClient(
                    Consumer<IClientFluidTypeExtensions> consumer) {

                consumer.accept(new IClientFluidTypeExtensions() {

                    @Override
                    public ResourceLocation getStillTexture() {
                        return type.getStill();
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return type.getFlowing();
                    }

                    @Override
                    public int getTintColor() {
                        return type.getColor() | 0xFF000000;
                    }
                });
            }
        };
    }

    /*
     * Creates the Forge fluid properties.
     *
     * The RegistryObjects are passed as suppliers. They are not resolved
     * until Forge constructs the registered fluid objects.
     */
    private ForgeFlowingFluid.Properties createFluidProperties(
            RegistryObject<net.minecraftforge.fluids.FluidType> fluidType,
            FluidReferences references) {

        return new ForgeFlowingFluid.Properties(
                fluidType,
                references.source,
                references.flowing
        )
                .block(references.block)
                .bucket(references.bucket);
    }

    /*
     * Attaches all four deferred registries to the mod event bus.
     *
     * Call this only after createLiquids().
     */
    public void register(IEventBus modEventBus) {

        if (registriesAttached) {
            return;
        }

        registriesAttached = true;

        fluidTypes.register(modEventBus);
        fluids.register(modEventBus);
        blocks.register(modEventBus);
        items.register(modEventBus);
    }

    /*
     * Gets a registered Binnie fluid by identifier.
     */
    @Nullable
    public BinnieFluid getBinnieFluid(String name) {

        if (name == null) {
            return null;
        }

        return registeredFluids.get(name.toLowerCase(Locale.ROOT));
    }

    /*
     * Gets a FluidStack with the requested amount.
     */
    @Nullable
    public FluidStack getFluidStack(String name, int amount) {

        BinnieFluid fluid = getBinnieFluid(name);

        if (fluid == null) {
            return null;
        }

        return new FluidStack(fluid.getFluid(), amount);
    }

    /*
     * Gets a bucket-sized FluidStack.
     */
    @Nullable
    public FluidStack getFluidStack(String name) {

        return getFluidStack(name, IFluidDefinition.BUCKET_VOLUME);
    }

    /*
     * Returns the registered Binnie fluid definitions.
     */
    public Map<String, FluidType> getFluids() {

        return Map.copyOf(fluidDefinitions);
    }

    public void init() {
    }

    public void postInit() {
        // Binnie container conversion recipes still need to be migrated here.
    }

    /*
     * Holds the deferred references needed by ForgeFlowingFluid.Properties.
     */
    private static class FluidReferences {

        private RegistryObject<FlowingFluid> source;
        private RegistryObject<FlowingFluid> flowing;
        private RegistryObject<LiquidBlock> block;
        private RegistryObject<Item> bucket;
    }
}
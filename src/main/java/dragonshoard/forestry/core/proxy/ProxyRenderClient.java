package dragonshoard.forestry.core.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Function;

import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.apiculture.blocks.BlockHoneyComb;
import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.EnumContainerType;
import dragonshoard.forestry.core.items.FluidHandlerItemForestry;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.BlockEntityRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.api.apiculture.hives.IHiveRegistry.HiveType;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.arboriculture.genetics.TreeGenome;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.models.ModelManager;
import dragonshoard.forestry.core.render.RenderAnalyzer;
import dragonshoard.forestry.core.render.RenderEscritoire;
import dragonshoard.forestry.core.render.RenderMachine;
import dragonshoard.forestry.core.render.RenderMill;
import dragonshoard.forestry.core.render.RenderNaturalistChest;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.tiles.TileAnalyzer;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.core.tiles.TileEscritoire;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.core.tiles.TileMill;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;
import dragonshoard.forestry.core.utils.FactoryDiagnostics;

@SuppressWarnings("unused")
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ProxyRenderClient extends ProxyRender {

    @Override
    public boolean fancyGraphicsEnabled() {
        return Minecraft.getInstance().options.graphicsMode().get().getId() > 0;
    }

    @Override
    public void initRendering() {
        /*
         * The old standalone Forestry GUI texture atlas is no longer
         * loaded manually. GUI sprites are handled through Minecraft's
         * texture atlas lifecycle.
         */
        TextureManagerForestry.initDefaultSprites();
        TextureManagerForestry.getInstance().registerSprites();

        // Forestry saplings use crossed planes with transparent pixels.
        // Render them in the cutout layer so transparent texels do not appear black.
        ItemBlockRenderTypes.setRenderLayer(
                BlockRegistration.SAPLING_GE.get(),
                RenderType.cutout()
        );
    }

    @Override
    public void setRenderDefaultMachine(
            MachinePropertiesTesr<? extends TileBase> machineProperties,
            String gfxBase) {

        setRenderer(machineProperties,
                context -> new RenderMachine(context, gfxBase));
    }

    @Override
    public void setRenderMill(
            MachinePropertiesTesr<? extends TileMill> machineProperties,
            String gfxBase) {

        setRenderer(machineProperties,
                context -> new RenderMill(context, gfxBase));
    }

    @Override
    public void setRenderMill(
            MachinePropertiesTesr<? extends TileMill> machineProperties,
            String gfxBase,
            byte charges) {

        setRenderer(machineProperties,
                context -> new RenderMill(context, gfxBase, charges));
    }

    @Override
    public void setRenderEscritoire(
            MachinePropertiesTesr<? extends TileEscritoire> machineProperties) {

        setRenderer(machineProperties, RenderEscritoire::new);
    }

    @Override
    public void setRendererAnalyzer(
            MachinePropertiesTesr<? extends TileAnalyzer> machineProperties) {

        setRenderer(machineProperties,
                context -> new RenderAnalyzer(
                        context,
                        "textures/block/analyzer_"));
    }

    @Override
    public void setRenderChest(
            MachinePropertiesTesr<? extends TileNaturalistChest> machineProperties,
            String textureName) {

        setRenderer(machineProperties,
                context -> new RenderNaturalistChest(context, textureName));
    }

    @Override
    public void registerModels() {
        ModelManager.getInstance().registerModels();

        // These deferred-registered block items implement IItemModelRegister,
        // but they are not added to ModelManager's legacy registration set.
        // Register their existing inventory models explicitly.
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.RESOURCES_COPPER.get().asItem(),
                0,
                "resources_copper"
        );
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.RESOURCES_APATITE.get().asItem(),
                0,
                "resources_apatite"
        );
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.RESOURCES_TIN.get().asItem(),
                0,
                "resources_tin"
        );
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.BOG_EARTH.get().asItem(),
                0,
                "bog_earth"
        );
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.HUMUS.get().asItem(),
                0,
                "humus"
        );

        ModelManager.getInstance().registerItemModel(
                BlockRegistration.RESOURCE_STORAGE_APATITE.get().asItem(),
                0,
                "resource_storage_apatite"
        );
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.RESOURCE_STORAGE_COPPER.get().asItem(),
                0,
                "resource_storage_copper"
        );
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.RESOURCE_STORAGE_TIN.get().asItem(),
                0,
                "resource_storage_tin"
        );
        ModelManager.getInstance().registerItemModel(
                BlockRegistration.RESOURCE_STORAGE_BRONZE.get().asItem(),
                0,
                "resource_storage_bronze"
        );

        // Food items and core machine block items are deferred-registered.
        // Register their inventory models explicitly because they are not
        // collected by ProxyClient.registerItem/registerBlock.
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.HONEYED_SLICE.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.AMBROSIA.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.HONEY_POT.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.PORTABLE_ALYZER.get(), 0);

        ModelManager.getInstance().registerItemModel(
                BlockRegistration.ANALYZER.get().asItem(), 0);
       /* ModelManager.getInstance().registerItemModel(
                BlockRegistration.ESCRITOIRE.get().asItem(), 0);*/

        // Bee genetics items are deferred-registered and are not included in
        // the legacy model registration list. Register their normal inventory
        // models by registry name. The corresponding bee_*_ge.json files
        // inherit the layered models in item/bees/default/.
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.BEE_QUEEN_GE.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.BEE_DRONE_GE.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.BEE_PRINCESS_GE.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.BEE_LARVAE_GE.get(), 0);

        // Butterfly genetics items use separate inventory models for their
        // butterfly, serum, caterpillar, and cocoon forms.
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.BUTTERFLY_GE.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.SERUM_GE.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.CATERPILLAR_GE.get(), 0);
        ModelManager.getInstance().registerItemModel(
                ItemRegistration.COCOON_GE.get(), 0);

        // Fluid containers use separate empty and filled inventory models.
        // Read the actual fluid contents for the model predicate. These items
        // are not damageable, so their damage value is not a reliable state flag.
        Item fluidCan = ItemRegistration.CAN.get();
        Item waxCapsule = ItemRegistration.CAPSULE.get();
        Item refractoryCapsule = ItemRegistration.REFRACTORY.get();

        ModelManager.getInstance().registerItemModel(
                fluidCan, 0, "liquids/can_empty");
        ModelManager.getInstance().registerItemModel(
                waxCapsule, 0, "liquids/capsule_empty");
        ModelManager.getInstance().registerItemModel(
                refractoryCapsule, 0, "liquids/refractory_empty");

        ItemProperties.register(
                fluidCan,
                new ResourceLocation(Constants.MOD_ID, "filled"),
                (stack, level, entity, seed) ->
                        new FluidHandlerItemForestry(stack, EnumContainerType.CAN).getFluidInTank(0).isEmpty() ? 0.0F : 1.0F
        );
        ItemProperties.register(
                waxCapsule,
                new ResourceLocation(Constants.MOD_ID, "filled"),
                (stack, level, entity, seed) ->
                        new FluidHandlerItemForestry(stack, EnumContainerType.CAPSULE).getFluidInTank(0).isEmpty() ? 0.0F : 1.0F
        );
        ItemProperties.register(
                refractoryCapsule,
                new ResourceLocation(Constants.MOD_ID, "filled"),
                (stack, level, entity, seed) ->
                        new FluidHandlerItemForestry(stack, EnumContainerType.REFRACTORY).getFluidInTank(0).isEmpty() ? 0.0F : 1.0F
        );

        // Cocoon age selects its three inventory growth-stage models.
        ItemProperties.register(
                ItemRegistration.COCOON_GE.get(),
                new ResourceLocation(Constants.MOD_ID, "cocoon"),
                (stack, level, entity, seed) ->
                dragonshoard.forestry.lepidopterology.items.ItemButterflyGE.getAge(stack) / 3.0F
        );

        // Tree germlings are deferred-registered too. Register their inventory
        // models explicitly, then use a species predicate to select each sapling
        // model from its genetic NBT. Pollen shares one layered, tinted model.
        Item saplingItem = ItemRegistration.SAPLING.get();
        Item pollenItem = ItemRegistration.POLLEN_FERTILE.get();
        ModelManager.getInstance().registerItemModel(saplingItem, 0);
        ModelManager.getInstance().registerItemModel(pollenItem, 0, "pollen");
        ItemProperties.register(
                saplingItem,
                new ResourceLocation(Constants.MOD_ID, "tree"),
                (stack, level, entity, seed) -> {
                    if (!TreeManager.treeRoot.isMember(stack)) {
                        return 1.0F / TreeDefinition.VALUES.length;
                    }

                    IAlleleTreeSpecies species = TreeGenome.getSpecies(stack);
                    for (int i = 0; i < TreeDefinition.VALUES.length; i++) {
                        if (TreeDefinition.VALUES[i].getUID().equals(species.getUID())) {
                            return (i + 1.0F) / TreeDefinition.VALUES.length;
                        }
                    }

                    return 1.0F / TreeDefinition.VALUES.length;
                }
        );

        // Deferred item registration does not populate ModelManager's legacy
        // item-model list, so register the honeycomb damage predicate here.
        ItemProperties.register(
                ItemRegistration.BEE_COMBS.get(),
                new ResourceLocation(Constants.MOD_ID, "comb"),
                (stack, level, entity, seed) -> stack.getDamageValue()
        );

        // Hive variants share one block item. Select their individual inventory
        // models using the legacy metadata value stored on each ItemStack.
        var hiveItem = BlockRegistration.BEEHIVES.get().asItem();
        ModelManager.getInstance().registerItemModel(hiveItem, 0);
        ItemProperties.register(
                hiveItem,
                new ResourceLocation(Constants.MOD_ID, "hive"),
                (stack, level, entity, seed) -> {
                    CompoundTag stateTag = stack.getTagElement("BlockStateTag");
                    if (stateTag == null) {
                        return 0.0F;
                    }

                    String hiveName = stateTag.getString("hive");
                    for (HiveType hive : HiveType.VALUES) {
                        if (hive.getSerializedName().equals(hiveName)) {
                            return (float) hive.ordinal();
                        }
                    }

                    return 0.0F;
                }
        );
    }

    @Override
    public void registerItemAndBlockColors() {
        /*
         * Color handlers are registered through the Forge mod event bus.
         * See the event handlers below.
         */
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        // These alternate inventory models are selected at runtime through
        // ItemModelShaper, so they must be explicitly added to ModelBakery.
        // The normal item models (can, capsule, refractory) are loaded from
        // their registry names automatically.
        event.register(new ModelResourceLocation(
                new ResourceLocation(Constants.MOD_ID, "liquids/can_empty"),
                "inventory"
        ));
        event.register(new ModelResourceLocation(
                new ResourceLocation(Constants.MOD_ID, "liquids/capsule_empty"),
                "inventory"
        ));
        event.register(new ModelResourceLocation(
                new ResourceLocation(Constants.MOD_ID, "liquids/refractory_empty"),
                "inventory"
        ));

        // These are referenced by the filled-container overrides as item models.
        event.register(new ResourceLocation(Constants.MOD_ID, "item/can"));
        event.register(new ResourceLocation(Constants.MOD_ID, "item/capsule"));
        event.register(new ResourceLocation(Constants.MOD_ID, "item/refractory"));
    }

    @SubscribeEvent
    public static void registerNaturalistChestLayer(
            EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(
                RenderNaturalistChest.LAYER_LOCATION,
                RenderNaturalistChest::createLayer
        );
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(
            EntityRenderersEvent.RegisterRenderers event) {
        // These blocks use RenderShape.ENTITYBLOCK_ANIMATED, so their
        // block-entity renderers must be registered with Minecraft's
        // renderer dispatcher. Setting the renderer provider on the machine
        // properties alone does not register it in 1.20.1.
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.ANALYZER.get(),
                context -> new RenderAnalyzer(
                        context,
                        "textures/block/analyzer_"
                )
        );
        /*event.registerBlockEntityRenderer(
                BlockEntityRegistration.ESCRITOIRE.get(),
                RenderEscritoire::new
        );*/
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.APIARIST_CHEST.get(),
                context -> new RenderNaturalistChest(context, "apiaristchest")
        );
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.ARBORIST_CHEST.get(),
                context -> new RenderNaturalistChest(context, "arbchest")
        );
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.LEPIDOPTERIST_CHEST.get(),
                context -> new RenderNaturalistChest(context, "lepichest")
        );

        // Factory machines use animated block-entity models. Their renderer
        // providers are configured by BlockTypeFactoryTesr, but must also be
        // registered with Minecraft's renderer dispatcher.
        FactoryDiagnostics.log("Registering factory renderer: bottler");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.BOTTLER.get(),
                context -> new RenderMachine(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/bottler_"
                )
        );
        FactoryDiagnostics.log("Registering factory renderer: carpenter");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.CARPENTER.get(),
                context -> new RenderMachine(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/carpenter_"
                )
        );
        FactoryDiagnostics.log("Registering factory renderer: centrifuge");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.CENTRIFUGE.get(),
                context -> new RenderMachine(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/centrifuge_"
                )
        );
        FactoryDiagnostics.log("Registering factory renderer: fermenter");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.FERMENTER.get(),
                context -> new RenderMachine(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/fermenter_"
                )
        );
        FactoryDiagnostics.log("Registering factory renderer: moistener");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.MOISTENER.get(),
                context -> new RenderMachine(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/moistener_"
                )
        );
        FactoryDiagnostics.log("Registering factory renderer: squeezer");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.SQUEEZER.get(),
                context -> new RenderMachine(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/squeezer_"
                )
        );
        FactoryDiagnostics.log("Registering factory renderer: still");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.STILL.get(),
                context -> new RenderMachine(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/still_"
                )
        );
        FactoryDiagnostics.log("Registering factory renderer: rainmaker");
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.RAINMAKER.get(),
                context -> new RenderMill(
                        context, Constants.TEXTURE_PATH_BLOCKS + "/rainmaker_"
                )
        );
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        ModelManager.getInstance().registerBlockColors(event);

        /*
         * Forestry's current deferred block registration does not pass
         * blocks through ProxyClient.registerBlock(), which is where the
         * general ModelManager color list is populated. Register leaf colors
         * directly so their grayscale masks receive the species tint.
         */
        registerLeafBlockColor(event, BlockRegistration.LEAVES.get());

        BlockRegistration.LEAVES_DEFAULT.forEach(block ->
                registerLeafBlockColor(event, block.get()));
        BlockRegistration.LEAVES_DEFAULT_FRUIT.forEach(block ->
                registerLeafBlockColor(event, block.get()));
        BlockRegistration.LEAVES_DECORATIVE.forEach(block ->
                registerLeafBlockColor(event, block.get()));

        registerHoneyCombBlockColor(event, BlockRegistration.BEE_COMBS_0.get());
        registerHoneyCombBlockColor(event, BlockRegistration.BEE_COMBS_1.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        ModelManager.getInstance().registerItemColors(event);

        // Bee genetics items are deferred-registered and are not included
        // in ModelManager's legacy item color list. Their layered textures
        // use the species color provider implemented by ItemBeeGE.
        registerBeeItemColor(event, ItemRegistration.BEE_QUEEN_GE.get());
        registerBeeItemColor(event, ItemRegistration.BEE_DRONE_GE.get());
        registerBeeItemColor(event, ItemRegistration.BEE_PRINCESS_GE.get());
        registerBeeItemColor(event, ItemRegistration.BEE_LARVAE_GE.get());

        // Butterfly genetics items are deferred-registered and use the
        // species tint supplied by ItemButterflyGE.
        registerBeeItemColor(event, ItemRegistration.BUTTERFLY_GE.get());
        registerBeeItemColor(event, ItemRegistration.SERUM_GE.get());
        registerBeeItemColor(event, ItemRegistration.CATERPILLAR_GE.get());
        registerBeeItemColor(event, ItemRegistration.COCOON_GE.get());

        // Circuit boards and electron tubes are deferred-registered colored items.
        // Their two generated model layers use the primary and secondary tint colors.
        registerBeeItemColor(event, ItemRegistration.CIRCUIT_BOARDS.get());
        registerBeeItemColor(event, ItemRegistration.THERMIONIC_TUBES.get());

        // Fluid container contents use the tint index on their own model layer.
        registerFluidContainerColor(event, ItemRegistration.CAN.get(), EnumContainerType.CAN);
        registerFluidContainerColor(event, ItemRegistration.CAPSULE.get(), EnumContainerType.CAPSULE);
        registerFluidContainerColor(event, ItemRegistration.REFRACTORY.get(), EnumContainerType.REFRACTORY);

        // Honeycomb items are deferred-registered and are not in the legacy
        // color list. Their two generated model layers use separate tint IDs.
        event.register(
                (stack, tintIndex) ->
                        ItemRegistration.BEE_COMBS.get()
                                .getColorFromItemstack(stack, tintIndex),
                ItemRegistration.BEE_COMBS.get()
        );

        // Honeycomb block items use BlockStateTag to select their comb variant.
        registerHoneyCombItemColor(event, BlockRegistration.BEE_COMBS_0.get());
        registerHoneyCombItemColor(event, BlockRegistration.BEE_COMBS_1.get());

        // Tree germling items are deferred-registered and need their own
        // species-aware color handlers, just like the bee genetics items.
        registerBeeItemColor(event, ItemRegistration.SAPLING.get());
        registerBeeItemColor(event, ItemRegistration.POLLEN_FERTILE.get());

        // Overlay items use NBT to select their color variant. These deferred
        // registrations are not included in ModelManager's legacy color list.
        event.register(
                (stack, tintIndex) ->
                        ItemRegistration.POLLEN.get()
                                .getColorFromItemstack(stack, tintIndex),
                ItemRegistration.POLLEN.get()
        );
        event.register(
                (stack, tintIndex) ->
                        ((IColoredItem) ItemRegistration.PROPOLIS.get())
                                .getColorFromItemstack(stack, tintIndex),
                ItemRegistration.PROPOLIS.get()
        );
        event.register(
                (stack, tintIndex) ->
                        ((IColoredItem) ItemRegistration.HONEY_DROP.get())
                                .getColorFromItemstack(stack, tintIndex),
                ItemRegistration.HONEY_DROP.get()
        );

        // Leaf item models use the same tinted quads as their world models.
        registerLeafItemColor(event, BlockRegistration.LEAVES.get());
        BlockRegistration.LEAVES_DEFAULT.forEach(block ->
                registerLeafItemColor(event, block.get()));
        BlockRegistration.LEAVES_DEFAULT_FRUIT.forEach(block ->
                registerLeafItemColor(event, block.get()));
        BlockRegistration.LEAVES_DECORATIVE.forEach(block ->
                registerLeafItemColor(event, block.get()));
    }

    private static void registerFluidContainerColor(
            RegisterColorHandlersEvent.Item event,
            Item item,
            EnumContainerType containerType) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 1) {
                return 0xFFFFFF;
            }

            var fluidStack = new FluidHandlerItemForestry(stack, containerType)
                    .getFluidInTank(0);
            Fluids fluid = Fluids.getFluidDefinition(fluidStack);
            if (fluid != null) {
                return fluid.getParticleColor().getRGB();
            }

            // Vanilla fluids are not part of Forestry's Fluids enum, but
            // their filled containers still need the correct inventory tint.
            ResourceLocation fluidId =
                    net.minecraftforge.registries.ForgeRegistries.FLUIDS
                            .getKey(fluidStack.getFluid());

            if (fluidId == null) {
                return 0xFFFFFF;
            }

            return switch (fluidId.toString()) {
                case "minecraft:water" -> 0x3F76E4;
                case "minecraft:lava" -> 0xFF6A00;
                default -> 0xFFFFFF;
            };
        }, item);
    }

    private static void registerBeeItemColor(
            RegisterColorHandlersEvent.Item event,
            Item item) {
        if (item instanceof IColoredItem coloredItem) {
            event.register(coloredItem::getColorFromItemstack, item);
        }
    }

    private static void registerHoneyCombBlockColor(
            RegisterColorHandlersEvent.Block event,
            BlockHoneyComb block) {
        event.register(
                (state, level, pos, tintIndex) ->
                        block.colorMultiplier(state, level, pos, tintIndex),
                block
        );
    }

    private static void registerHoneyCombItemColor(
            RegisterColorHandlersEvent.Item event,
            BlockHoneyComb block) {
        event.register(
                block::getColorFromItemstack,
                block.asItem()
        );
    }

    private static void registerLeafBlockColor(
            RegisterColorHandlersEvent.Block event,
            Block block) {
        if (block instanceof IColoredBlock coloredBlock) {
            event.register(
                    (state, level, pos, tintIndex) ->
                            coloredBlock.colorMultiplier(
                                    state, level, pos, tintIndex),
                    block
            );
        }
    }

    private static void registerLeafItemColor(
            RegisterColorHandlersEvent.Item event,
            Block block) {
        if (block.asItem() instanceof IColoredItem coloredItem) {
            event.register(coloredItem::getColorFromItemstack, block.asItem());
        }
    }

    @Override
    public void registerFluidStateMapper(Block block, Fluids fluid) {
        /*
         * The old StateMapperBase, ItemMeshDefinition and ModelBakery
         * registration APIs were removed.
         *
         * Fluid block and item models must now be defined through
         * blockstate and item model JSON resources.
         *
         * Kept as a compatibility hook for ModuleFluids.
         */
    }
    
    @SuppressWarnings("unchecked")
    private static <T extends TileForestry> void setRenderer(
            MachinePropertiesTesr<T> machineProperties,
            Function<BlockEntityRendererProvider.Context,
                    ? extends BlockEntityRenderer<? super T>> rendererFactory) {

        machineProperties.setRenderer(context ->
                (BlockEntityRenderer<T>) rendererFactory.apply(context));
    }
}
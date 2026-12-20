package dragonshoard.arboretum.registration;

import net.minecraft.world.InteractionHand;
import dragonshoard.arboretum.api.storage.EnumBackpackType;
import dragonshoard.arboretum.apiculture.genetics.gui.database.WindowApiaristDatabase;
import dragonshoard.arboretum.apiculture.gui.ContainerAlveary;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyFrame;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyHatchery;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyMutator;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyStimulator;
import dragonshoard.arboretum.apiculture.gui.ContainerBeeHousing;
import dragonshoard.arboretum.apiculture.items.ItemBeeDictionary;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyFrame;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyHatchery;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyMutator;
import dragonshoard.arboretum.apiculture.multiblock.TileAlvearyStimulator;
import dragonshoard.arboretum.arboriculture.gui.database.WindowArboristDatabase;
import dragonshoard.arboretum.arboriculture.items.ItemArboristDatabase;
import dragonshoard.arboretum.botany.gui.BotanyGUI;
import dragonshoard.arboretum.botany.gui.database.WindowBotanistDatabase;
import dragonshoard.arboretum.botany.items.ItemDatabaseBotany;
import dragonshoard.arboretum.core.circuits.ContainerSolderingIron;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.ContainerAlyzer;
import dragonshoard.arboretum.core.gui.ContainerAnalyzer;
import dragonshoard.arboretum.core.gui.ContainerEscritoire;
import dragonshoard.arboretum.core.gui.ContainerNaturalistInventory;
import dragonshoard.arboretum.core.gui.fieldkit.WindowFieldKit;
import dragonshoard.arboretum.core.gui.genesis.WindowGenesis;
import dragonshoard.arboretum.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.inventory.ItemInventoryAlyzer;
import dragonshoard.arboretum.core.inventory.ItemInventorySolderingIron;
import dragonshoard.arboretum.core.items.ItemFieldKit;
import dragonshoard.arboretum.core.items.ItemGenesis;
import dragonshoard.arboretum.core.machines.TileEntityMachine;
import dragonshoard.arboretum.core.machines.storage.ContainerCompartment;
import dragonshoard.arboretum.core.tiles.TileEscritoire;
import dragonshoard.arboretum.core.tiles.TileNaturalistChest;
import dragonshoard.arboretum.core.utils.FactoryDiagnostics;
import dragonshoard.arboretum.database.gui.ContainerDatabase;
import dragonshoard.arboretum.database.tiles.TileDatabase;
import dragonshoard.arboretum.energy.gui.ContainerEngineBiogas;
import dragonshoard.arboretum.energy.gui.ContainerEnginePeat;
import dragonshoard.arboretum.factory.gui.ContainerBottler;
import dragonshoard.arboretum.factory.gui.ContainerCarpenter;
import dragonshoard.arboretum.factory.gui.ContainerCentrifuge;
import dragonshoard.arboretum.factory.gui.ContainerFabricator;
import dragonshoard.arboretum.factory.gui.ContainerFermenter;
import dragonshoard.arboretum.factory.gui.ContainerMoistener;
import dragonshoard.arboretum.factory.gui.ContainerRaintank;
import dragonshoard.arboretum.factory.gui.ContainerSqueezer;
import dragonshoard.arboretum.factory.gui.ContainerStill;
import dragonshoard.arboretum.factory.gui.FactoryGUI;
import dragonshoard.arboretum.factory.tiles.TileBottler;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import dragonshoard.arboretum.factory.tiles.TileCentrifuge;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import dragonshoard.arboretum.factory.tiles.TileFermenter;
import dragonshoard.arboretum.factory.tiles.TileMoistener;
import dragonshoard.arboretum.factory.tiles.TileRaintank;
import dragonshoard.arboretum.factory.tiles.TileSqueezer;
import dragonshoard.arboretum.factory.tiles.TileStill;
import dragonshoard.arboretum.farming.gui.ContainerFarm;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.item.ItemDatabase;
import dragonshoard.arboretum.genetics.machine.craftgui.WindowGeneBank;
import dragonshoard.arboretum.genetics.machine.craftgui.WindowGeneBankMaster;
import dragonshoard.arboretum.lepidopterology.genetics.gui.database.WindowLepidopteristDatabase;
import dragonshoard.arboretum.lepidopterology.items.ItemMothDatabase;
import dragonshoard.arboretum.sorting.gui.ContainerGeneticFilter;
import dragonshoard.arboretum.storage.gui.ContainerBackpack;
import dragonshoard.arboretum.storage.gui.ContainerNaturalistBackpack;
import dragonshoard.arboretum.storage.gui.ContainerBackpack.Size;
import dragonshoard.arboretum.storage.items.ItemBackpack;
import dragonshoard.arboretum.worktable.gui.ContainerWorktable;
import dragonshoard.arboretum.worktable.tiles.TileWorktable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MenuRegistry {

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(
                    ForgeRegistries.MENU_TYPES,
                    Constants.MOD_ID
            );

    public static final RegistryObject<MenuType<ContainerAlveary>> ALVEARY =
            register("alveary", ContainerAlveary::new);
    
    public static final RegistryObject<MenuType<ContainerAlvearyStimulator>> ALVEARY_STIMULATOR =
            register("alveary_stimulator", MenuRegistry::createAlvearyStimulator);
    
    public static final RegistryObject<MenuType<ContainerAlvearyFrame>> ALVEARY_FRAME =
            register("alveary_frame", MenuRegistry::createAlvearyFrame);

    public static final RegistryObject<MenuType<ContainerAlvearyHatchery>> ALVEARY_HATCHERY =
            register("alveary_hatchery", MenuRegistry::createAlvearyHatchery);

    public static final RegistryObject<MenuType<ContainerAlvearyMutator>> ALVEARY_MUTATOR =
            register("alveary_mutator", MenuRegistry::createAlvearyMutator);

    public static final RegistryObject<MenuType<ContainerBeeHousing>> APIARY =
            register("apiary", MenuRegistry::createApiary);

    public static final RegistryObject<MenuType<ContainerBeeHousing>> BEE_HOUSE =
            register("bee_house", MenuRegistry::createBeeHouse);

    public static final RegistryObject<MenuType<ContainerFarm>> FARM =
            register("farm", ContainerFarm::new);

    public static final RegistryObject<MenuType<ContainerEnginePeat>> PEAT_ENGINE =
            register("peat_engine", ContainerEnginePeat::new);

    public static final RegistryObject<MenuType<ContainerEngineBiogas>> BIOGAS_ENGINE =
            register("biogas_engine", ContainerEngineBiogas::new);

    public static final RegistryObject<MenuType<ContainerAnalyzer>> ANALYZER =
            register("analyzer", ContainerAnalyzer::new);

    public static final RegistryObject<MenuType<ContainerDatabase>> DATABASE =
            register("database", MenuRegistry::createDatabase);

    public static final RegistryObject<MenuType<ContainerAlyzer>> PORTABLE_ANALYZER =
            register("portable_analyzer", MenuRegistry::createPortableAnalyzer);

    public static final RegistryObject<MenuType<ContainerSolderingIron>> SOLDERING_IRON =
            register("soldering_iron", MenuRegistry::createSolderingIron);
    
    public static final RegistryObject<MenuType<ContainerCompartment>> COMPARTMENT =
            register("compartment", ContainerCompartment::new);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> FIELD_KIT =
            register("field_kit", MenuRegistry::createFieldKit);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> GENESIS =
            register("genesis", MenuRegistry::createGenesis);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> ARBORIST_DATABASE =
            register("arborist_database", MenuRegistry::createArboristDatabase);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> GENETICS_DATABASE =
            register("genetics_database", MenuRegistry::createGeneticsDatabase);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> BOTANY_DATABASE =
            register("botany_database", MenuRegistry::createBotanyDatabase);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> LEPIDOPTERIST_DATABASE =
            register("lepidopterist_database", MenuRegistry::createLepidopteristDatabase);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> APIARIST_DATABASE =
            register("apiarist_database", MenuRegistry::createApiaristDatabase);

   

    public static final RegistryObject<MenuType<ContainerGeneticFilter>> GENETIC_FILTER =
            register("genetic_filter", ContainerGeneticFilter::new);

    public static final RegistryObject<MenuType<ContainerBackpack>> BACKPACK =
            register("backpack", MenuRegistry::createBackpack);

    public static final RegistryObject<MenuType<ContainerNaturalistBackpack>> NATURALIST_BACKPACK =
            register("naturalist_backpack", ContainerNaturalistBackpack::new);

    public static final RegistryObject<MenuType<ContainerNaturalistInventory>> NATURALIST_CHEST =
            register("naturalist_chest", MenuRegistry::createNaturalistChest);

   

    public static final RegistryObject<MenuType<ContainerEscritoire>> ESCRITOIRE =
            register("escritoire", MenuRegistry::createEscritoire);

    public static final RegistryObject<MenuType<ContainerWorktable>> WORKTABLE =
            register("worktable", MenuRegistry::createWorktable);

    public static final RegistryObject<MenuType<ContainerBottler>> BOTTLER = register("bottler", MenuRegistry::createBottler);
    public static final RegistryObject<MenuType<ContainerCarpenter>> CARPENTER = register("carpenter", MenuRegistry::createCarpenter);
    public static final RegistryObject<MenuType<ContainerCentrifuge>> CENTRIFUGE = register("centrifuge", MenuRegistry::createCentrifuge);
    public static final RegistryObject<MenuType<ContainerFabricator>> FABRICATOR = register("fabricator", MenuRegistry::createFabricator);
    public static final RegistryObject<MenuType<ContainerFermenter>> FERMENTER = register("fermenter", MenuRegistry::createFermenter);
    public static final RegistryObject<MenuType<ContainerMoistener>> MOISTENER = register("moistener", MenuRegistry::createMoistener);
    public static final RegistryObject<MenuType<ContainerRaintank>> RAINTANK = register("raintank", MenuRegistry::createRaintank);
    public static final RegistryObject<MenuType<ContainerSqueezer>> SQUEEZER = register("squeezer", MenuRegistry::createSqueezer);
    public static final RegistryObject<MenuType<ContainerStill>> STILL = register("still", MenuRegistry::createStill);
    public static final RegistryObject<MenuType<ContainerCraftGUI>> FACTORY_MACHINE =
            register("factory_machine", MenuRegistry::createFactoryMachine);

    public static final RegistryObject<MenuType<ContainerCraftGUI>> BOTANY_MACHINE =
            register("botany_machine", MenuRegistry::createBotanyMachine);

    public static final RegistryObject<MenuType<ContainerCraftGUI>> GENETICS_MACHINE =
            register("genetics_machine", MenuRegistry::createGeneticsMachine);

    private static <T extends BlockEntity> T getTile(Inventory inv, FriendlyByteBuf buf, Class<T> type) {
        BlockPos pos = buf.readBlockPos();
        buf.readVarInt();
        BlockEntity tile = inv.player.level().getBlockEntity(pos);
        if (!type.isInstance(tile)) {
            throw new IllegalStateException("Expected " + type.getSimpleName() + " at " + pos + " when opening Forestry machine menu");
        }
        return type.cast(tile);
    }
    
    private static ContainerDatabase createDatabase(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        BlockPos pos = buffer.readBlockPos();
        buffer.readVarInt();

        BlockEntity blockEntity =
                playerInventory.player.level().getBlockEntity(pos);

        if (!(blockEntity instanceof TileDatabase tile)) {
            throw new IllegalStateException(
                    "Expected a Forestry database at " + pos
            );
        }

        return new ContainerDatabase(containerId, playerInventory, tile);
    }

    private static ContainerBeeHousing createApiary(
            int containerId,
            net.minecraft.world.entity.player.Inventory playerInventory,
            net.minecraft.network.FriendlyByteBuf buffer
    ) {
        return new ContainerBeeHousing(
                APIARY.get(),
                containerId,
                playerInventory,
                buffer,
                true
        );
    }

    private static ContainerBeeHousing createBeeHouse(
            int containerId,
            net.minecraft.world.entity.player.Inventory playerInventory,
            net.minecraft.network.FriendlyByteBuf buffer
    ) {
        return new ContainerBeeHousing(
                BEE_HOUSE.get(),
                containerId,
                playerInventory,
                buffer,
                false
        );
    }
    
    private static ContainerAlvearyStimulator createAlvearyStimulator(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer) {

        BlockPos pos = buffer.readBlockPos();

        BlockEntity blockEntity =
                playerInventory.player.level().getBlockEntity(pos);

        if (!(blockEntity instanceof TileAlvearyStimulator tile)) {
            throw new IllegalStateException(
                    "Expected an Alveary Stimulator at " + pos
            );
        }

        return new ContainerAlvearyStimulator(
                ALVEARY_STIMULATOR.get(),
                containerId,
                playerInventory,
                tile
        );
    }
    
    private static ContainerAlvearyFrame createAlvearyFrame(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer) {

        TileAlvearyFrame tile =
                getTile(playerInventory, buffer, TileAlvearyFrame.class);

        return new ContainerAlvearyFrame(
                ALVEARY_FRAME.get(),
                containerId,
                playerInventory,
                tile
        );
    }

    private static ContainerAlvearyHatchery createAlvearyHatchery(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer) {

        TileAlvearyHatchery tile =
                getTile(playerInventory, buffer, TileAlvearyHatchery.class);

        return new ContainerAlvearyHatchery(
                ALVEARY_HATCHERY.get(),
                containerId,
                playerInventory,
                tile
        );
    }

    private static ContainerAlvearyMutator createAlvearyMutator(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer) {

        TileAlvearyMutator tile =
                getTile(playerInventory, buffer, TileAlvearyMutator.class);

        return new ContainerAlvearyMutator(
                ALVEARY_MUTATOR.get(),
                containerId,
                playerInventory,
                tile
        );
    }

    private static ContainerAlyzer createPortableAnalyzer(
            int containerId,
            net.minecraft.world.entity.player.Inventory playerInventory,
            net.minecraft.network.FriendlyByteBuf buffer
    ) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        buffer.readVarInt();

        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);

        return new ContainerAlyzer(
                PORTABLE_ANALYZER.get(),
                containerId,
                new ItemInventoryAlyzer(player, heldItem),
                player
        );
    }

    private static ContainerSolderingIron createSolderingIron(
            int containerId,
            net.minecraft.world.entity.player.Inventory playerInventory,
            net.minecraft.network.FriendlyByteBuf buffer
    ) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        buffer.readVarInt();

        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);

        return new ContainerSolderingIron(
                SOLDERING_IRON.get(),
                containerId,
                player,
                new ItemInventorySolderingIron(player, heldItem)
        );
    }

    private static ContainerBottler createBottler(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerBottler(id, inv, getTile(inv, buf, TileBottler.class)); }
    private static ContainerCarpenter createCarpenter(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerCarpenter(id, inv, getTile(inv, buf, TileCarpenter.class)); }
    private static ContainerCentrifuge createCentrifuge(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerCentrifuge(id, inv, getTile(inv, buf, TileCentrifuge.class)); }
    private static ContainerFabricator createFabricator(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerFabricator(id, inv, getTile(inv, buf, TileFabricator.class)); }
    private static ContainerFermenter createFermenter(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerFermenter(id, inv, getTile(inv, buf, TileFermenter.class)); }
    private static ContainerMoistener createMoistener(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerMoistener(id, inv, getTile(inv, buf, TileMoistener.class)); }
    private static ContainerRaintank createRaintank(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerRaintank(id, inv, getTile(inv, buf, TileRaintank.class)); }
    private static ContainerSqueezer createSqueezer(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerSqueezer(id, inv, getTile(inv, buf, TileSqueezer.class)); }
    private static ContainerStill createStill(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerStill(id, inv, getTile(inv, buf, TileStill.class)); }
    private static ContainerEscritoire createEscritoire(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerEscritoire(id, inv.player, getTile(inv, buf, TileEscritoire.class)); }
    private static ContainerWorktable createWorktable(int id, Inventory inv, FriendlyByteBuf buf) { return new ContainerWorktable(WORKTABLE.get(), id, inv.player, getTile(inv, buf, TileWorktable.class)); }
    private static ContainerBackpack createBackpack(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        int data = buffer.readVarInt();

        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);

        if (!(heldItem.getItem() instanceof ItemBackpack backpack)
                || data < 0
                || data >= EnumBackpackType.values().length) {
            throw new IllegalStateException(
                    "Backpack menu opened without a valid backpack."
            );
        }

        Size size = switch (EnumBackpackType.values()[data]) {
            case NORMAL -> Size.DEFAULT;
            case WOVEN -> Size.T2;
            case NATURALIST -> throw new IllegalStateException(
                    "Naturalist backpacks use their own menu."
            );
        };

        return new ContainerBackpack(
                containerId,
                player,
                size,
                heldItem
        );
    }

    private static ContainerNaturalistInventory createNaturalistChest(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        BlockPos pos = buffer.readBlockPos();
        int page = buffer.readVarInt();
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(pos);

        if (!(blockEntity instanceof TileNaturalistChest chest)) {
            FactoryDiagnostics.log(
                    "Naturalist chest menu factory failed: side="
                            + (playerInventory.player.level().isClientSide ? "client" : "server")
                            + ", pos=" + pos
                            + ", blockEntity=" + (blockEntity == null
                                    ? "null"
                                    : blockEntity.getClass().getName())
            );
            throw new IllegalStateException(
                    "Expected a Forestry naturalist chest at " + pos
            );
        }

        FactoryDiagnostics.log(
                "Naturalist chest menu factory: side="
                        + (playerInventory.player.level().isClientSide ? "client" : "server")
                        + ", pos=" + pos
                        + ", tile=" + chest.getClass().getName()
                        + ", speciesRoot=" + (chest.getSpeciesRoot() == null
                                ? "null"
                                : chest.getSpeciesRoot().getClass().getName())
                        + ", page=" + page
        );

        ContainerNaturalistInventory menu = new ContainerNaturalistInventory(
                NATURALIST_CHEST.get(),
                containerId,
                playerInventory,
                playerInventory.player,
                chest,
                page
        );
        FactoryDiagnostics.log(
                "Naturalist chest menu created: side="
                        + (playerInventory.player.level().isClientSide ? "client" : "server")
                        + ", containerId=" + containerId
                        + ", slots=" + menu.slots.size()
        );
        return menu;
    }

    public static MenuType<?> getFactoryMenuType(BlockEntity tile) {
        if (tile instanceof TileBottler) return BOTTLER.get();
        if (tile instanceof TileCarpenter) return CARPENTER.get();
        if (tile instanceof TileCentrifuge) return CENTRIFUGE.get();
        if (tile instanceof TileFabricator) return FABRICATOR.get();
        if (tile instanceof TileFermenter) return FERMENTER.get();
        if (tile instanceof TileMoistener) return MOISTENER.get();
        if (tile instanceof TileRaintank) return RAINTANK.get();
        if (tile instanceof TileSqueezer) return SQUEEZER.get();
        if (tile instanceof TileStill) return STILL.get();
        if (tile instanceof TileEscritoire) return ESCRITOIRE.get();
        if (tile instanceof TileWorktable) return WORKTABLE.get();
        return null;
    }

    private MenuRegistry() {
    }
    
    private static ContainerCraftGUI createBotanyMachine(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        BlockPos pos = buffer.readBlockPos();
        int guiId = buffer.readVarInt();

        BotanyGUI[] guiTypes = BotanyGUI.values();

        if (guiId < 0 || guiId >= guiTypes.length) {
            throw new IllegalStateException(
                    "Invalid Botany GUI ID: " + guiId
            );
        }

        Player player = playerInventory.player;
        Level world = player.level();
        BlockEntity blockEntity = world.getBlockEntity(pos);

        if (!(blockEntity instanceof TileEntityMachine)) {
            throw new IllegalStateException(
                    "Expected a Forestry Botany machine at " + pos
            );
        }

        Dist side = world.isClientSide
                ? Dist.CLIENT
                : Dist.DEDICATED_SERVER;

        Window window = Window.createWithMenu(
                BOTANY_MACHINE.get(),
                containerId,
                () -> guiTypes[guiId].getWindow(
                        player,
                        world,
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        side
                )
        );

        if (window == null) {
            throw new IllegalStateException(
                    "Could not create Botany GUI: " + guiTypes[guiId]
            );
        }

        return window.getContainer();
    }

    private static ContainerCraftGUI createGeneticsMachine(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        BlockPos pos = buffer.readBlockPos();
        int guiId = buffer.readVarInt();

        GeneticsGUI[] guiTypes = GeneticsGUI.values();

        if (guiId < 0 || guiId >= guiTypes.length) {
            throw new IllegalStateException(
                    "Invalid Genetics GUI ID: " + guiId
            );
        }

        Player player = playerInventory.player;
        Level world = player.level();
        BlockEntity blockEntity = world.getBlockEntity(pos);

        if (!(blockEntity instanceof TileEntityMachine)) {
            throw new IllegalStateException(
                    "Expected a Forestry Genetics machine at " + pos
            );
        }

        Window window = Window.createWithMenu(
                GENETICS_MACHINE.get(),
                containerId,
                () -> guiTypes[guiId].getWindow(
                        player,
                        world,
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        world.isClientSide ? Dist.CLIENT : Dist.DEDICATED_SERVER
                )
        );

        if (window == null) {
            throw new IllegalStateException(
                    "Could not create Genetics GUI: " + guiTypes[guiId]
            );
        }

        return window.getContainer();
    }

    private static ContainerCraftGUI createFactoryMachine(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        BlockPos pos = buffer.readBlockPos();
        int guiId = buffer.readVarInt();

        FactoryGUI[] guiTypes = FactoryGUI.values();

        if (guiId < 0 || guiId >= guiTypes.length) {
            throw new IllegalStateException(
                    "Invalid Factory GUI ID: " + guiId
            );
        }

        Player player = playerInventory.player;
        Level world = player.level();

        BlockEntity blockEntity = world.getBlockEntity(pos);

        if (!(blockEntity instanceof TileEntityMachine)) {
            throw new IllegalStateException(
                    "Expected a Forestry Factory machine at " + pos
            );
        }

        Dist side = world.isClientSide
                ? Dist.CLIENT
                : Dist.DEDICATED_SERVER;

        Window window = Window.createWithMenu(
                FACTORY_MACHINE.get(),
                containerId,
                () -> guiTypes[guiId].getWindow(
                        player,
                        world,
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        side
                )
        );

        if (window == null) {
            throw new IllegalStateException(
                    "Could not create Factory GUI: " + guiTypes[guiId]
            );
        }

        return window.getContainer();
    }

    public static <T extends AbstractContainerMenu>
    RegistryObject<MenuType<T>> register(
            String name,
            IContainerFactory<T> factory
    ) {
        return MENUS.register(
                name,
                () -> IForgeMenuType.create(factory)
        );
    }
    
    private static ContainerCraftGUI createFieldKit(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        buffer.readVarInt();

        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);

        if (hand != InteractionHand.MAIN_HAND
                || !(heldItem.getItem() instanceof ItemFieldKit)) {
            throw new IllegalStateException(
                    "Field Kit menu opened without a valid Field Kit."
            );
        }

        Window window = Window.createWithMenu(
                FIELD_KIT.get(),
                containerId,
                () -> new WindowFieldKit(
                        player,
                        null,
                        Dist.CLIENT
                )
        );

        return window.getContainer();
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
    
    private static ContainerCraftGUI createGenesis(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        buffer.readVarInt();

        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);

        if (!(heldItem.getItem() instanceof ItemGenesis)) {
            throw new IllegalStateException(
                    "Genesis menu opened without a valid Genesis item."
            );
        }

        Window window = Window.createWithMenu(
                GENESIS.get(),
                containerId,
                () -> new WindowGenesis(
                        player,
                        null,
                        Dist.CLIENT
                )
        );

        return window.getContainer();
    }
    
    private static ContainerCraftGUI createArboristDatabase(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        int data = buffer.readVarInt();

        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);

        if (!(heldItem.getItem() instanceof ItemArboristDatabase)) {
            throw new IllegalStateException(
                    "Arborist Database menu opened without a valid database item."
            );
        }

        Window window = Window.createWithMenu(
                ARBORIST_DATABASE.get(),
                containerId,
                () -> new WindowArboristDatabase(
                        player,
                        Dist.CLIENT,
                        data > 0
                )
        );

        return window.getContainer();
    }

    private static ContainerCraftGUI createGeneticsDatabase(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        int data = buffer.readVarInt();
        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);
        if (!(heldItem.getItem() instanceof ItemDatabase)) {
            throw new IllegalStateException("Genetics Database menu opened without a valid database item.");
        }
        Window window = Window.createWithMenu(GENETICS_DATABASE.get(), containerId,
                () -> data > 0
                        ? new WindowGeneBankMaster(player, null, Dist.CLIENT)
                        : new WindowGeneBank(player, null, Dist.CLIENT));
        return window.getContainer();
    }

    private static ContainerCraftGUI createBotanyDatabase(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        int data = buffer.readVarInt();
        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);
        if (!(heldItem.getItem() instanceof ItemDatabaseBotany)) {
            throw new IllegalStateException("Botany Database menu opened without a valid database item.");
        }
        Window window = Window.createWithMenu(BOTANY_DATABASE.get(), containerId,
                () -> new WindowBotanistDatabase(player, Dist.CLIENT, data > 0));
        return window.getContainer();
    }

    private static ContainerCraftGUI createApiaristDatabase(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        int data = buffer.readVarInt();
        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);

        if (!(heldItem.getItem() instanceof ItemBeeDictionary)) {
            throw new IllegalStateException(
                    "Apiarist Database menu opened without a valid bee database item."
            );
        }

        Window window = Window.createWithMenu(
                APIARIST_DATABASE.get(),
                containerId,
                () -> new WindowApiaristDatabase(player, Dist.CLIENT, data > 0)
        );
        return window.getContainer();
    }

    private static ContainerCraftGUI createLepidopteristDatabase(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        int data = buffer.readVarInt();
        Player player = playerInventory.player;
        ItemStack heldItem = player.getItemInHand(hand);
        if (!(heldItem.getItem() instanceof ItemMothDatabase)) {
            throw new IllegalStateException("Lepidopterist Database menu opened without a valid database item.");
        }
        Window window = Window.createWithMenu(LEPIDOPTERIST_DATABASE.get(), containerId,
                () -> new WindowLepidopteristDatabase(player, Dist.CLIENT, data > 0));
        return window.getContainer();
    }

}


package dragonshoard.pistons.init;
/*
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, "morepistons");

    // Utility blocks

    public static final RegistryObject<Item> EXTENSION =
            ITEMS.register("piston_extension",
                    () -> new BlockItem(ModBlocks.EXTENSION.get(), new Item.Properties()));

    public static final RegistryObject<Item> ROD =
            ITEMS.register("piston_rod",
                    () -> new BlockItem(ModBlocks.ROD.get(), new Item.Properties()));

    // Ordinary pistons

    public static final RegistryObject<Item> DOUBLE_PISTON_BASE =
            ITEMS.register("double_piston_base",
                    () -> new BlockItem(ModBlocks.DOUBLE_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOUBLE_STICKY_PISTON_BASE =
            ITEMS.register("double_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.DOUBLE_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> TRIPLE_PISTON_BASE =
            ITEMS.register("triple_piston_base",
                    () -> new BlockItem(ModBlocks.TRIPLE_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> TRIPLE_STICKY_PISTON_BASE =
            ITEMS.register("triple_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.TRIPLE_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUADRUPLE_PISTON_BASE =
            ITEMS.register("quadruple_piston_base",
                    () -> new BlockItem(ModBlocks.QUADRUPLE_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUADRUPLE_STICKY_PISTON_BASE =
            ITEMS.register("quadruple_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.QUADRUPLE_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUINTUPLE_PISTON_BASE =
            ITEMS.register("quintuple_piston_base",
                    () -> new BlockItem(ModBlocks.QUINTUPLE_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUINTUPLE_STICKY_PISTON_BASE =
            ITEMS.register("quintuple_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.QUINTUPLE_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEXTUPLE_PISTON_BASE =
            ITEMS.register("sextuple_piston_base",
                    () -> new BlockItem(ModBlocks.SEXTUPLE_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEXTUPLE_STICKY_PISTON_BASE =
            ITEMS.register("sextuple_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.SEXTUPLE_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEPTUPLE_PISTON_BASE =
            ITEMS.register("septuple_piston_base",
                    () -> new BlockItem(ModBlocks.SEPTUPLE_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEPTUPLE_STICKY_PISTON_BASE =
            ITEMS.register("septuple_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.SEPTUPLE_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> OCTUPLE_PISTON_BASE =
            ITEMS.register("octuple_piston_base",
                    () -> new BlockItem(ModBlocks.OCTUPLE_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> OCTUPLE_STICKY_PISTON_BASE =
            ITEMS.register("octuple_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.OCTUPLE_STICKY_PISTON_BASE.get(), new Item.Properties()));

    // Gravitational pistons

    public static final RegistryObject<Item> GRAVITATIONAL_PISTON_BASE =
            ITEMS.register("gravitational_piston_base",
                    () -> new BlockItem(ModBlocks.GRAVITATIONAL_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> GRAVITATIONAL_STICKY_PISTON_BASE =
            ITEMS.register("gravitational_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.GRAVITATIONAL_STICKY_PISTON_BASE.get(), new Item.Properties()));

    // Super pistons

    public static final RegistryObject<Item> SUPER_PISTON_BASE =
            ITEMS.register("super_piston_base",
                    () -> new BlockItem(ModBlocks.SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SUPER_STICKY_PISTON_BASE =
            ITEMS.register("super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.SUPER_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOUBLE_SUPER_PISTON_BASE =
            ITEMS.register("double_super_piston_base",
                    () -> new BlockItem(ModBlocks.DOUBLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOUBLE_SUPER_STICKY_PISTON_BASE =
            ITEMS.register("double_super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.DOUBLE_SUPER_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> TRIPLE_SUPER_PISTON_BASE =
            ITEMS.register("triple_super_piston_base",
                    () -> new BlockItem(ModBlocks.TRIPLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> TRIPLE_SUPER_STICKY_PISTON_BASE =
            ITEMS.register("triple_super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.TRIPLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUADRUPLE_SUPER_PISTON_BASE =
            ITEMS.register("quadruple_super_piston_base",
                    () -> new BlockItem(ModBlocks.QUADRUPLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUADRUPLE_SUPER_STICKY_PISTON_BASE =
            ITEMS.register("quadruple_super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.QUADRUPLE_SUPER_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUINTUPLE_SUPER_PISTON_BASE =
            ITEMS.register("quintuple_super_piston_base",
                    () -> new BlockItem(ModBlocks.QUINTUPLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> QUINTUPLE_SUPER_STICKY_PISTON_BASE =
            ITEMS.register("quintuple_super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.QUINTUPLE_SUPER_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEXTUPLE_SUPER_PISTON_BASE =
            ITEMS.register("sextuple_super_piston_base",
                    () -> new BlockItem(ModBlocks.SEXTUPLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEXTUPLE_SUPER_STICKY_PISTON_BASE =
            ITEMS.register("sextuple_super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.SEXTUPLE_SUPER_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEPTUPLE_SUPER_PISTON_BASE =
            ITEMS.register("septuple_super_piston_base",
                    () -> new BlockItem(ModBlocks.SEPTUPLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SEPTUPLE_SUPER_STICKY_PISTON_BASE =
            ITEMS.register("septuple_super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.SEPTUPLE_SUPER_STICKY_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> OCTUPLE_SUPER_PISTON_BASE =
            ITEMS.register("octuple_super_piston_base",
                    () -> new BlockItem(ModBlocks.OCTUPLE_SUPER_PISTON_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> OCTUPLE_SUPER_STICKY_PISTON_BASE =
            ITEMS.register("octuple_super_sticky_piston_base",
                    () -> new BlockItem(ModBlocks.OCTUPLE_SUPER_STICKY_PISTON_BASE.get(), new Item.Properties()));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}*/
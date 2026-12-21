package dragonshoard.registry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import dragonshoard.DragonsHoard;
import dragonshoard.music.cmd.ItemCustomRecord;
import dragonshoard.music.datagen.DiscManager.DiscDefinition;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ItemReg {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    DragonsHoard.MOD_ID
            );

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(
                    ForgeRegistries.SOUND_EVENTS,
                    DragonsHoard.MOD_ID
            );

    private static final Map<String, RegistryObject<Item>> DISCS =
            new LinkedHashMap<>();

    private ItemReg() {
    }

    // =========================================================
    // Custom Music Discs
    // =========================================================

    public static void registerDiscs(List<DiscDefinition> definitions) {
        for (DiscDefinition definition : definitions) {

            String name = definition.getName();
            String encodedName = ItemCustomRecord.encodeName(name);

            ResourceLocation soundId =
                    new ResourceLocation(
                            DragonsHoard.MOD_ID,
                            encodedName
                    );

            RegistryObject<SoundEvent> sound = SOUND_EVENTS.register(
                    encodedName,
                    () -> SoundEvent.createVariableRangeEvent(soundId)
            );

            RegistryObject<Item> disc = ITEMS.register(
                    encodedName,
                    () -> new ItemCustomRecord(
                            name,
                            sound,
                            songLengthInTicks(definition)
                    )
            );

            DISCS.put(name, disc);
        }
    }

    private static int songLengthInTicks(DiscDefinition definition) {
        return 20 * 60 * 3;
    }

    public static RegistryObject<Item> getDisc(String name) {
        return DISCS.get(name);
    }

    public static List<RegistryObject<Item>> getDiscs() {
        return List.copyOf(DISCS.values());
    }

    // =========================================================
    // Block Item Registration Helper
    // =========================================================

    private static RegistryObject<Item> registerBlockItem(
            String name,
            Supplier<? extends Block> block) {

        return ITEMS.register(
                name,
                () -> new BlockItem(
                        block.get(),
                        new Item.Properties()
                )
        );
    }

    // =========================================================
    // Piston Utility Items
    // =========================================================

    public static final RegistryObject<Item> PISTON_EXTENSION =
            registerBlockItem(
                    "piston_extension",
                    BlockReg.PISTON_EXTENSION
            );

    public static final RegistryObject<Item> PISTON_ROD =
            registerBlockItem(
                    "piston_rod",
                    BlockReg.PISTON_ROD
            );

    // =========================================================
    // Ordinary Pistons
    // =========================================================

    public static final RegistryObject<Item> DOUBLE_PISTON_BASE =
            registerBlockItem("double_piston_base",
                    BlockReg.DOUBLE_PISTON_BASE);

    public static final RegistryObject<Item> DOUBLE_STICKY_PISTON_BASE =
            registerBlockItem("double_sticky_piston_base",
                    BlockReg.DOUBLE_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> TRIPLE_PISTON_BASE =
            registerBlockItem("triple_piston_base",
                    BlockReg.TRIPLE_PISTON_BASE);

    public static final RegistryObject<Item> TRIPLE_STICKY_PISTON_BASE =
            registerBlockItem("triple_sticky_piston_base",
                    BlockReg.TRIPLE_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> QUADRUPLE_PISTON_BASE =
            registerBlockItem("quadruple_piston_base",
                    BlockReg.QUADRUPLE_PISTON_BASE);

    public static final RegistryObject<Item> QUADRUPLE_STICKY_PISTON_BASE =
            registerBlockItem("quadruple_sticky_piston_base",
                    BlockReg.QUADRUPLE_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> QUINTUPLE_PISTON_BASE =
            registerBlockItem("quintuple_piston_base",
                    BlockReg.QUINTUPLE_PISTON_BASE);

    public static final RegistryObject<Item> QUINTUPLE_STICKY_PISTON_BASE =
            registerBlockItem("quintuple_sticky_piston_base",
                    BlockReg.QUINTUPLE_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> SEXTUPLE_PISTON_BASE =
            registerBlockItem("sextuple_piston_base",
                    BlockReg.SEXTUPLE_PISTON_BASE);

    public static final RegistryObject<Item> SEXTUPLE_STICKY_PISTON_BASE =
            registerBlockItem("sextuple_sticky_piston_base",
                    BlockReg.SEXTUPLE_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> SEPTUPLE_PISTON_BASE =
            registerBlockItem("septuple_piston_base",
                    BlockReg.SEPTUPLE_PISTON_BASE);

    public static final RegistryObject<Item> SEPTUPLE_STICKY_PISTON_BASE =
            registerBlockItem("septuple_sticky_piston_base",
                    BlockReg.SEPTUPLE_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> OCTUPLE_PISTON_BASE =
            registerBlockItem("octuple_piston_base",
                    BlockReg.OCTUPLE_PISTON_BASE);

    public static final RegistryObject<Item> OCTUPLE_STICKY_PISTON_BASE =
            registerBlockItem("octuple_sticky_piston_base",
                    BlockReg.OCTUPLE_STICKY_PISTON_BASE);

    // =========================================================
    // Gravitational Pistons
    // =========================================================

    public static final RegistryObject<Item> GRAVITATIONAL_PISTON_BASE =
            registerBlockItem("gravitational_piston_base",
                    BlockReg.GRAVITATIONAL_PISTON_BASE);

    public static final RegistryObject<Item> GRAVITATIONAL_STICKY_PISTON_BASE =
            registerBlockItem("gravitational_sticky_piston_base",
                    BlockReg.GRAVITATIONAL_STICKY_PISTON_BASE);

    // =========================================================
    // Super Pistons
    // =========================================================

    public static final RegistryObject<Item> SUPER_PISTON_BASE =
            registerBlockItem("super_piston_base",
                    BlockReg.SUPER_PISTON_BASE);

    public static final RegistryObject<Item> SUPER_STICKY_PISTON_BASE =
            registerBlockItem("super_sticky_piston_base",
                    BlockReg.SUPER_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> DOUBLE_SUPER_PISTON_BASE =
            registerBlockItem("double_super_piston_base",
                    BlockReg.DOUBLE_SUPER_PISTON_BASE);

    public static final RegistryObject<Item> DOUBLE_SUPER_STICKY_PISTON_BASE =
            registerBlockItem("double_super_sticky_piston_base",
                    BlockReg.DOUBLE_SUPER_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> TRIPLE_SUPER_PISTON_BASE =
            registerBlockItem("triple_super_piston_base",
                    BlockReg.TRIPLE_SUPER_PISTON_BASE);

    public static final RegistryObject<Item> TRIPLE_SUPER_STICKY_PISTON_BASE =
            registerBlockItem("triple_super_sticky_piston_base",
                    BlockReg.TRIPLE_SUPER_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> QUADRUPLE_SUPER_PISTON_BASE =
            registerBlockItem("quadruple_super_piston_base",
                    BlockReg.QUADRUPLE_SUPER_PISTON_BASE);

    public static final RegistryObject<Item> QUADRUPLE_SUPER_STICKY_PISTON_BASE =
            registerBlockItem("quadruple_super_sticky_piston_base",
                    BlockReg.QUADRUPLE_SUPER_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> QUINTUPLE_SUPER_PISTON_BASE =
            registerBlockItem("quintuple_super_piston_base",
                    BlockReg.QUINTUPLE_SUPER_PISTON_BASE);

    public static final RegistryObject<Item> QUINTUPLE_SUPER_STICKY_PISTON_BASE =
            registerBlockItem("quintuple_super_sticky_piston_base",
                    BlockReg.QUINTUPLE_SUPER_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> SEXTUPLE_SUPER_PISTON_BASE =
            registerBlockItem("sextuple_super_piston_base",
                    BlockReg.SEXTUPLE_SUPER_PISTON_BASE);

    public static final RegistryObject<Item> SEXTUPLE_SUPER_STICKY_PISTON_BASE =
            registerBlockItem("sextuple_super_sticky_piston_base",
            		BlockReg.SEXTUPLE_SUPER_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> SEPTUPLE_SUPER_PISTON_BASE =
            registerBlockItem("septuple_super_piston_base",
                    BlockReg.SEPTUPLE_SUPER_PISTON_BASE);

    public static final RegistryObject<Item> SEPTUPLE_SUPER_STICKY_PISTON_BASE =
            registerBlockItem("septuple_super_sticky_piston_base",
                    BlockReg.SEPTUPLE_SUPER_STICKY_PISTON_BASE);

    public static final RegistryObject<Item> OCTUPLE_SUPER_PISTON_BASE =
            registerBlockItem("octuple_super_piston_base",
                    BlockReg.OCTUPLE_SUPER_PISTON_BASE);

    public static final RegistryObject<Item> OCTUPLE_SUPER_STICKY_PISTON_BASE =
            registerBlockItem("octuple_super_sticky_piston_base",
                    BlockReg.OCTUPLE_SUPER_STICKY_PISTON_BASE);

    // =========================================================
    // Registration
    // =========================================================

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
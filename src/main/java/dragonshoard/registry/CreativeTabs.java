package dragonshoard.registry;

import dragonshoard.DragonsHoard;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(
                    Registries.CREATIVE_MODE_TAB,
                    DragonsHoard.MOD_ID
            );

    // =========================================================
    // Miscellaneous
    // =========================================================

    public static final RegistryObject<CreativeModeTab> MISC =
            CREATIVE_TABS.register(
                    "misc",
                    () -> CreativeModeTab.builder()
                            .title(Component.literal("Miscellaneous"))
                            .icon(() -> new ItemStack(ItemReg.CHUNK_LOADER.get()))
                            .displayItems((parameters, output) -> {
                            	output.accept(ItemReg.CHUNK_LOADER.get());

                                for (RegistryObject<Item> disc
                                        : ItemReg.getDiscs()) {
                                    output.accept(disc.get());
                                }
                            })
                            .build()
            );

    // =========================================================
    // Pistons
    // =========================================================

    public static final RegistryObject<CreativeModeTab> PISTONS =
            CREATIVE_TABS.register(
                    "pistons",
                    () -> CreativeModeTab.builder()
                            .title(Component.literal("Pistons"))
                            .icon(() -> new ItemStack(
                                    ItemReg.DOUBLE_PISTON_BASE.get()
                            ))
                            .displayItems((parameters, output) -> {

                                output.accept(ItemReg.DOUBLE_PISTON_BASE.get());
                                output.accept(ItemReg.DOUBLE_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.TRIPLE_PISTON_BASE.get());
                                output.accept(ItemReg.TRIPLE_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.QUADRUPLE_PISTON_BASE.get());
                                output.accept(ItemReg.QUADRUPLE_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.QUINTUPLE_PISTON_BASE.get());
                                output.accept(ItemReg.QUINTUPLE_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.SEXTUPLE_PISTON_BASE.get());
                                output.accept(ItemReg.SEXTUPLE_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.SEPTUPLE_PISTON_BASE.get());
                                output.accept(ItemReg.SEPTUPLE_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.OCTUPLE_PISTON_BASE.get());
                                output.accept(ItemReg.OCTUPLE_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.GRAVITATIONAL_PISTON_BASE.get());
                                output.accept(ItemReg.GRAVITATIONAL_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.SUPER_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.DOUBLE_SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.DOUBLE_SUPER_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.TRIPLE_SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.TRIPLE_SUPER_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.QUADRUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.QUADRUPLE_SUPER_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.QUINTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.QUINTUPLE_SUPER_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.SEXTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.SEXTUPLE_SUPER_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.SEPTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.SEPTUPLE_SUPER_STICKY_PISTON_BASE.get());

                                output.accept(ItemReg.OCTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ItemReg.OCTUPLE_SUPER_STICKY_PISTON_BASE.get());
                            })
                            .build()
            );

    private CreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}
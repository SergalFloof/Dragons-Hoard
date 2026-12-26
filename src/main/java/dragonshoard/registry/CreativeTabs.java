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

                                // Dimensional Anchor
                                output.accept(ItemReg.CHUNK_LOADER.get());

                                // BuildCraft Markers
                                output.accept(ItemReg.MARKER_VOLUME.get());
                                output.accept(ItemReg.MARKER_PATH.get());

                                // Quarry, Pump and Tank
                                output.accept(ItemReg.QUARRY.get());
                                output.accept(ItemReg.QUARRY_FRAME.get());
                                output.accept(ItemReg.PUMP.get());
                                output.accept(ItemReg.TANK.get());

                                // Item Pipes
                                output.accept(ItemReg.PIPE_WOOD_ITEM.get());
                                output.accept(ItemReg.PIPE_STONE_ITEM.get());
                                output.accept(ItemReg.PIPE_COBBLESTONE_ITEM.get());
                                output.accept(ItemReg.PIPE_QUARTZ_ITEM.get());
                                output.accept(ItemReg.PIPE_GOLD_ITEM.get());
                                output.accept(ItemReg.PIPE_SANDSTONE_ITEM.get());
                                output.accept(ItemReg.PIPE_IRON_ITEM.get());
                                output.accept(ItemReg.PIPE_DIAMOND_ITEM.get());
                                output.accept(ItemReg.PIPE_DIAMOND_WOOD_ITEM.get());
                                output.accept(ItemReg.PIPE_CLAY_ITEM.get());
                                output.accept(ItemReg.PIPE_OBSIDIAN_ITEM.get());
                                output.accept(ItemReg.PIPE_LAPIS_ITEM.get());
                                output.accept(ItemReg.PIPE_DAIZULI_ITEM.get());
                                output.accept(ItemReg.PIPE_EMZULI_ITEM.get());
                                output.accept(ItemReg.PIPE_STRIPES_ITEM.get());
                                output.accept(ItemReg.PIPE_STRUCTURE.get());

                                // Fluid Pipes
                                output.accept(ItemReg.PIPE_WOOD_FLUID.get());
                                output.accept(ItemReg.PIPE_STONE_FLUID.get());
                                output.accept(ItemReg.PIPE_COBBLESTONE_FLUID.get());
                                output.accept(ItemReg.PIPE_QUARTZ_FLUID.get());
                                output.accept(ItemReg.PIPE_GOLD_FLUID.get());
                                output.accept(ItemReg.PIPE_SANDSTONE_FLUID.get());
                                output.accept(ItemReg.PIPE_IRON_FLUID.get());
                                output.accept(ItemReg.PIPE_DIAMOND_FLUID.get());
                                output.accept(ItemReg.PIPE_DIAMOND_WOOD_FLUID.get());
                                output.accept(ItemReg.PIPE_CLAY_FLUID.get());

                                // Power Pipes
                                output.accept(ItemReg.PIPE_WOOD_RF.get());
                                output.accept(ItemReg.PIPE_STONE_RF.get());
                                output.accept(ItemReg.PIPE_COBBLESTONE_RF.get());
                                output.accept(ItemReg.PIPE_QUARTZ_RF.get());
                                output.accept(ItemReg.PIPE_GOLD_RF.get());
                                output.accept(ItemReg.PIPE_SANDSTONE_RF.get());
                                output.accept(ItemReg.PIPE_IRON_RF.get());
                                output.accept(ItemReg.PIPE_DIAMOND_RF.get());
                                output.accept(ItemReg.PIPE_DIAMOND_WOOD_RF.get());

                                // Void Pipes
                                output.accept(ItemReg.PIPE_VOID_ITEM.get());
                                output.accept(ItemReg.PIPE_VOID_FLUID.get());

                                // Pipe Plug
                                output.accept(ItemReg.PIPE_PLUG_BLOCKER.get());

                                // Music Discs
                                for (RegistryObject<Item> disc : ItemReg.getDiscs()) {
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
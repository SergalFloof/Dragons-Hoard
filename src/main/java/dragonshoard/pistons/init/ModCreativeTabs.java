package dragonshoard.pistons.init;

import dragonshoard.DragonsHoard;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DragonsHoard.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MORE_PISTONS =
            CREATIVE_TABS.register("more_pistons", () ->
                    CreativeModeTab.builder()
                            .title(Component.literal("More Pistons"))
                            .icon(() -> new ItemStack(ModItems.DOUBLE_PISTON_BASE.get()))
                            .displayItems((parameters, output) -> {
                                output.accept(ModItems.DOUBLE_PISTON_BASE.get());
                                output.accept(ModItems.DOUBLE_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.TRIPLE_PISTON_BASE.get());
                                output.accept(ModItems.TRIPLE_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.QUADRUPLE_PISTON_BASE.get());
                                output.accept(ModItems.QUADRUPLE_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.QUINTUPLE_PISTON_BASE.get());
                                output.accept(ModItems.QUINTUPLE_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.SEXTUPLE_PISTON_BASE.get());
                                output.accept(ModItems.SEXTUPLE_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.SEPTUPLE_PISTON_BASE.get());
                                output.accept(ModItems.SEPTUPLE_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.OCTUPLE_PISTON_BASE.get());
                                output.accept(ModItems.OCTUPLE_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.GRAVITATIONAL_PISTON_BASE.get());
                                output.accept(ModItems.GRAVITATIONAL_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.SUPER_PISTON_BASE.get());
                                output.accept(ModItems.SUPER_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.DOUBLE_SUPER_PISTON_BASE.get());
                                output.accept(ModItems.DOUBLE_SUPER_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.TRIPLE_SUPER_PISTON_BASE.get());
                                output.accept(ModItems.TRIPLE_SUPER_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.QUADRUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ModItems.QUADRUPLE_SUPER_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.QUINTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ModItems.QUINTUPLE_SUPER_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.SEXTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ModItems.SEXTUPLE_SUPER_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.SEPTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ModItems.SEPTUPLE_SUPER_STICKY_PISTON_BASE.get());
                                output.accept(ModItems.OCTUPLE_SUPER_PISTON_BASE.get());
                                output.accept(ModItems.OCTUPLE_SUPER_STICKY_PISTON_BASE.get());
                            })
                            .build()
            );

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}

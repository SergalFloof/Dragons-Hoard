package dragonshoard.binnie.extrabees.registration;

import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.blocks.BlockEctoplasm;
import dragonshoard.binnie.extrabees.blocks.BlockExtraBeeHives;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.Block;

public final class ExtraBeesBlockRegistration {

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    ExtraBees.MODID
            );

    public static final BlockExtraBeeHives HIVE_BLOCK =
            new BlockExtraBeeHives();

    public static final BlockEctoplasm ECTOPLASM_BLOCK =
            new BlockEctoplasm();

    public static final RegistryObject<BlockExtraBeeHives> HIVE =
            BLOCKS.register("hive", () -> HIVE_BLOCK);

    public static final RegistryObject<BlockEctoplasm> ECTOPLASM =
            BLOCKS.register("ectoplasm", () -> ECTOPLASM_BLOCK);

    private ExtraBeesBlockRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
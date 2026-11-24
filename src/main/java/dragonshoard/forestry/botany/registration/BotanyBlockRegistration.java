
package dragonshoard.forestry.botany.registration;

import java.util.function.Function;
import java.util.function.Supplier;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.botany.blocks.BlockCeramic;
import dragonshoard.forestry.botany.blocks.BlockCeramicBrick;
import dragonshoard.forestry.botany.blocks.BlockCeramicPatterned;
import dragonshoard.forestry.botany.blocks.BlockFlower;
import dragonshoard.forestry.botany.blocks.BlockStainedGlass;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BotanyBlockRegistration {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    Constants.BOTANY_MOD_ID
            );

    public static final RegistryObject<BlockCeramic> CERAMIC =
            BLOCKS.register("ceramic", BlockCeramic::new);

    public static final RegistryObject<BlockCeramicPatterned> CERAMIC_PATTERN =
            BLOCKS.register("ceramic_pattern", BlockCeramicPatterned::new);

    public static final RegistryObject<BlockStainedGlass> STAINED_GLASS =
            BLOCKS.register("stained", BlockStainedGlass::new);

    public static final RegistryObject<BlockCeramicBrick> CERAMIC_BRICK =
            BLOCKS.register("ceramic_brick", BlockCeramicBrick::new);

    public static final RegistryObject<BlockFlower> FLOWER =
            BLOCKS.register("flower", BlockFlower::new);

    private BotanyBlockRegistration() {
    }

    /**
     * Registers a Botany block and its corresponding block item.
     */
    public static <B extends Block> RegistryObject<B> registerBlock(
            String name,
            Supplier<? extends B> blockFactory,
            Function<B, ? extends Item> itemFactory
    ) {
        RegistryObject<B> block = BLOCKS.register(name, blockFactory);

        BotanyItemRegistration.registerFactory(
                name,
                () -> itemFactory.apply(block.get())
        );

        return block;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
    
    /**
     * Registers an existing Botany block and its corresponding block item.
     */
    public static <B extends Block> B registerBlock(
            String name,
            B block,
            Function<B, ? extends Item> itemFactory
    ) {
        BLOCKS.register(name, () -> block);

        BotanyItemRegistration.registerFactory(
                name,
                () -> itemFactory.apply(block)
        );

        return block;
    }
}

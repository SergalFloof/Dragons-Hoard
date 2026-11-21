
package dragonshoard.forestry.botany.registration;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.botany.blocks.BlockCeramic;
import dragonshoard.forestry.botany.blocks.BlockCeramicBrick;
import dragonshoard.forestry.botany.blocks.BlockCeramicPatterned;
import dragonshoard.forestry.botany.blocks.BlockFlower;
import dragonshoard.forestry.botany.blocks.BlockStainedGlass;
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

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}

package com.jiraiyah.morePistons.init;

import com.jiraiyah.morePistons.tileEntities.TileEntityMorePistons;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.BLOCK_ENTITY_TYPES,
                    "morepistons"
            );

    public static final RegistryObject<BlockEntityType<TileEntityMorePistons>>
            MORE_PISTONS = BLOCK_ENTITIES.register(
                    "more_pistons",
                    () -> BlockEntityType.Builder.of(
                            TileEntityMorePistons::new,
                            ModBlocks.MOVING_BLOCK.get()
                    ).build(null)
            );

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
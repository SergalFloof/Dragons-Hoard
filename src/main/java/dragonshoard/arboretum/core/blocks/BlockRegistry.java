package dragonshoard.arboretum.core.blocks;

import java.util.Locale;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.registries.ForgeRegistries;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.utils.MigrationHelper;
import dragonshoard.arboretum.modules.InternalModuleHandler;
import dragonshoard.arboretum.modules.ModuleManager;
import dragonshoard.core.util.Log;

public abstract class BlockRegistry {

    protected <T extends Block> void registerBlock(
            T block,
            @Nullable BlockItem itemBlock,
            String name
    ) {
        if (ModuleManager.getInternalHandler().getStage()
                != InternalModuleHandler.Stage.REGISTER) {
            throw new RuntimeException(
                    "Tried to register Block outside of REGISTER"
            );
        }

        if (!name.equals(name.toLowerCase(Locale.ENGLISH))) {
            Log.error("Name must be lowercase");
        }

        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);

        MigrationHelper.addBlockName(name);

        ForgeRegistries.BLOCKS.register(id, block);
        Proxies.common.registerBlock(block);

        if (itemBlock != null) {
            ForgeRegistries.ITEMS.register(id, itemBlock);
            Proxies.common.registerItem(itemBlock);
            MigrationHelper.addItemName(name);
        }
    }

    protected <T extends Block> void registerBlock(T block, String name) {
        registerBlock(block, (BlockItem) null, name);
    }
}
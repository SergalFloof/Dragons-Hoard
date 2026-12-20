
package dragonshoard.arboretum.core.blocks;

import dragonshoard.arboretum.registration.BlockRegistration;
import net.minecraft.world.item.ItemStack;

public class BlockRegistryCore {

    public final BlockCore analyzer;
    public final BlockBogEarth bogEarth;
    public final BlockHumus humus;

    public final BlockResourceOre resourcesApatite;
    public final BlockResourceOre resourcesCopper;
    public final BlockResourceOre resourcesTin;

    public final BlockResourceStorage resourceStorageApatiteBlock;
    public final BlockResourceStorage resourceStorageCopperBlock;
    public final BlockResourceStorage resourceStorageTinBlock;
    public final BlockResourceStorage resourceStorageBronzeBlock;

    public final BlockAshBrick ashBrick;
    public final BlockAshStairs ashStairs;

    public final ItemStack resourceStorageApatite;
    public final ItemStack resourceStorageTin;
    public final ItemStack resourceStorageCopper;
    public final ItemStack resourceStorageBronze;

    public BlockRegistryCore() {
        analyzer = BlockRegistration.ANALYZER.get();
        bogEarth = BlockRegistration.BOG_EARTH.get();
        humus = BlockRegistration.HUMUS.get();

        resourcesApatite = BlockRegistration.RESOURCES_APATITE.get();
        resourcesCopper = BlockRegistration.RESOURCES_COPPER.get();
        resourcesTin = BlockRegistration.RESOURCES_TIN.get();

        resourceStorageApatiteBlock =
                BlockRegistration.RESOURCE_STORAGE_APATITE.get();
        resourceStorageCopperBlock =
                BlockRegistration.RESOURCE_STORAGE_COPPER.get();
        resourceStorageTinBlock =
                BlockRegistration.RESOURCE_STORAGE_TIN.get();
        resourceStorageBronzeBlock =
                BlockRegistration.RESOURCE_STORAGE_BRONZE.get();

        ashBrick = BlockRegistration.ASH_BRICK.get();
        ashStairs = BlockRegistration.ASH_STAIRS.get();

        resourceStorageApatite =
                new ItemStack(resourceStorageApatiteBlock);
        resourceStorageCopper =
                new ItemStack(resourceStorageCopperBlock);
        resourceStorageTin =
                new ItemStack(resourceStorageTinBlock);
        resourceStorageBronze =
                new ItemStack(resourceStorageBronzeBlock);
    }
}


package dragonshoard.binnie.extratrees.registration;

import java.util.IdentityHashMap;
import java.util.Map;

import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.config.Constants;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ExtraTreesBlockRegistration {

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(
                    ForgeRegistries.BLOCKS,
                    Constants.EXTRA_TREES_MOD_ID
            );

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    Constants.EXTRA_TREES_MOD_ID
            );

    private static final Map<Block, Item> BLOCK_ITEMS =
            new IdentityHashMap<>();

    private ExtraTreesBlockRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
    
    public static <I extends Item> I registerItem(
            String name,
            I item
    ) {
        ITEMS.register(name, () -> item);
        return item;
    }

    public static <B extends Block, I extends Item> I register(
            String name,
            B block,
            I item
    ) {
        BLOCKS.register(name, () -> block);
        ITEMS.register(name, () -> item);

        BLOCK_ITEMS.put(block, item);

        return item;
    }

    public static ItemStack getStack(Block block, int metadata) {
        Item item = BLOCK_ITEMS.get(block);

        if (item == null) {
            throw new IllegalStateException(
                    "No registered Extra Trees item for block: "
                            + block.getClass().getName()
            );
        }

        ItemStack stack = new ItemStack(item);

        stack.setDamageValue(metadata);
        TileEntityMetadata.setItemDamage(stack, metadata);

        return stack;
    }
}

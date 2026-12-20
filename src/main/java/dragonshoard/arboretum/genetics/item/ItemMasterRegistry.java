
package dragonshoard.arboretum.genetics.item;

import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.core.gui.IGuiItem;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemMasterRegistry extends Item implements IGuiItem, IItemModelRegister {

    public ItemMasterRegistry() {
        super(new Item.Properties().stacksTo(1));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.ASSETS,
    	        BuiltInRegistries.ITEM.getKey(item).getPath()
    	);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        openGuiOnRightClick(stack, level, player);

        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void openGuiOnRightClick(
            ItemStack itemStack,
            Level world,
            Player player
    ) {
        if (world.isClientSide) {
            return;
        }

        if (!ForestryManagerBase.getManager(ManagerGenetics.class)
                .getActiveSystems().isEmpty()) {
            Genetics.proxy.openGui(
                    GeneticsGUI.MASTER_REGISTRY,
                    player,
                    player.blockPosition()
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Master Registry");
    }
}

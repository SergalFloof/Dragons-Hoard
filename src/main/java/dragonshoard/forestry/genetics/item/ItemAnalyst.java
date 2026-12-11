
package dragonshoard.forestry.genetics.item;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.gui.IGuiItem;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;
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

public class ItemAnalyst extends Item implements IGuiItem, IItemModelRegister {

    public ItemAnalyst() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            Genetics.proxy.openGui(
                    GeneticsGUI.ANALYST,
                    player,
                    player.blockPosition()
            );
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void openGuiOnRightClick(
            ItemStack itemStack,
            Level world,
            Player player
    ) {
        if (!world.isClientSide) {
            Genetics.proxy.openGui(
                    GeneticsGUI.ANALYST,
                    player,
                    player.blockPosition()
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("genetics.item.analyst.name");
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.GENETICS_MOD_ID,
    	        BuiltInRegistries.ITEM.getKey(item).getPath()
    	);
    }
}


package dragonshoard.forestry.lepidopterology.items;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.gui.GuiHandler;
import dragonshoard.forestry.core.gui.IGuiHandlerItem;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.lepidopterology.genetics.gui.database.WindowLepidopteristDatabase;
import dragonshoard.forestry.registration.MenuRegistry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class ItemMothDatabase extends Item implements IItemModelRegister, IGuiHandlerItem {

    public ItemMothDatabase() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "lepi_database");
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        if (isMaster(stack)) {
            tooltip.add(
                    Component.literal(
                            Translator.translateToLocal(
                            		"forestry.item.database.lepi.master.tooltip"
                            )
                    ).withStyle(ChatFormatting.DARK_PURPLE)
            );
        }
    }

    public void addCreativeVariants(List<ItemStack> items) {
        ItemStack masterDatabase = new ItemStack(this);
        TileEntityMetadata.setItemDamage(masterDatabase, 1);
        items.add(masterDatabase);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            GuiHandler.openGui(player, this, isMaster(itemStack) ? 1 : 0);
        }
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    @Nullable
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        return null;
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(Player player, ItemStack heldItem, int data) {
        return getContainer(0, player, heldItem, data);
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(int containerId, Player player, ItemStack heldItem, int data) {
        if (heldItem.getItem() != this) return null;
        Window window = Window.createWithMenu(
                MenuRegistry.LEPIDOPTERIST_DATABASE.get(),
                containerId,
                () -> new WindowLepidopteristDatabase(player, Dist.DEDICATED_SERVER, data > 0)
        );
        window.initialiseServer();
        return window.getContainer();
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.translatable(
                "forestry.item.database.lepi."
                        + (isMaster(itemStack) ? "master.name" : "name")
        );
    }

    protected boolean isMaster(ItemStack itemStack) {
        return TileEntityMetadata.getItemDamage(itemStack) > 0;
    }
}

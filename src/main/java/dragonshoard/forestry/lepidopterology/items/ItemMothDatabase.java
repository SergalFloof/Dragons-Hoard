
package dragonshoard.forestry.lepidopterology.items;

import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.gui.IGuiItem;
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

public class ItemMothDatabase extends Item implements IItemModelRegister, IGuiItem {

    public ItemMothDatabase() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "lepi_database");
        manager.registerItemModel(item, 1, "master_lepi_database");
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
                                    "extratrees.item.database.lepi.master.tooltip"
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

        openGuiOnRightClick(itemStack, level, player);

        return InteractionResultHolder.pass(itemStack);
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

        GeneticsGUI id = isMaster(itemStack)
                ? GeneticsGUI.LEPIDOPTERIST_DATABASE_MASTER
                : GeneticsGUI.LEPIDOPTERIST_DATABASE;

        Genetics.proxy.openGui(
                id,
                player,
                player.blockPosition()
        );
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.translatable(
                "extratrees.item.database.lepi."
                        + (isMaster(itemStack) ? "master.name" : "name")
        );
    }

    protected boolean isMaster(ItemStack itemStack) {
        return TileEntityMetadata.getItemDamage(itemStack) > 0;
    }
}

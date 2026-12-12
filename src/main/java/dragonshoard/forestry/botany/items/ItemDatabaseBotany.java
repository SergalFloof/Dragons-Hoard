package dragonshoard.forestry.botany.items;


import dragonshoard.forestry.api.core.gui.IGuiItem;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.gui.BotanyGUI;
import dragonshoard.forestry.botany.modules.ModuleDatabase;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemDatabaseBotany extends ItemBotany implements IGuiItem {

    private static final String MASTER_TAG = "Master";

    public ItemDatabaseBotany() {
        super("botany_database");
    }

    public static ItemStack createStack(boolean master) {
        ItemStack stack = new ItemStack(
                ModuleDatabase.database
        );

        if (master) {
            stack.getOrCreateTag().putBoolean(MASTER_TAG, true);
        }

        return stack;
    }

    public static boolean isMaster(ItemStack stack) {
        return stack.hasTag()
                && stack.getTag().getBoolean(MASTER_TAG);
    }


    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            openGuiOnRightClick(stack, level, player);
        }

        return InteractionResultHolder.sidedSuccess(
                stack,
                level.isClientSide
        );
    }

    @Override
    public void openGuiOnRightClick(
            ItemStack itemStack,
            Level world,
            Player player
    ) {
        BlockPos pos = player.blockPosition();

        if (isMaster(itemStack)) {
            Botany.proxy.openGui(
                    BotanyGUI.DATABASE_MASTER,
                    player,
                    pos
            );
        } else {
            Botany.proxy.openGui(
                    BotanyGUI.DATABASE,
                    player,
                    pos
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                isMaster(stack)
                        ? "item.botany.database.master.name"
                        : "item.botany.database.name"
        );
    }
}
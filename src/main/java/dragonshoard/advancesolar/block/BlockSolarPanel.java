package dragonshoard.advancesolar.block;



import appeng.block.AEBaseEntityBlock;
import dragonshoard.advancesolar.entity.TileEntitySolarPanel;
import dragonshoard.advancesolar.gui.SolarPanelMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.network.NetworkHooks;

public class BlockSolarPanel extends AEBaseEntityBlock<TileEntitySolarPanel> {

    public BlockSolarPanel(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onActivated(
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack heldItem,
            BlockHitResult hit) {

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (!(blockEntity instanceof TileEntitySolarPanel panel)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(
                    serverPlayer,
                    new net.minecraft.world.SimpleMenuProvider(
                            (containerId, inventory, menuPlayer) ->
                                    new SolarPanelMenu(
                                            containerId,
                                            inventory,
                                            panel),
                            Component.translatable(
                            		level.getBlockState(pos).getBlock().getDescriptionId())),
                    buffer -> buffer.writeBlockPos(pos));
        }

        return InteractionResult.CONSUME;
    }
}
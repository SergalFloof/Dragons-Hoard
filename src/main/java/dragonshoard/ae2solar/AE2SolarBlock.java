package dragonshoard.ae2solar;

import appeng.block.AEBaseEntityBlock;
import dragonshoard.ae2solar.gui.SolarPanelMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class AE2SolarBlock extends AEBaseEntityBlock<AE2SolarBlockEntity> {

    public AE2SolarBlock(Properties properties) {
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

        if (!(level.getBlockEntity(pos) instanceof AE2SolarBlockEntity solar)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(
                    serverPlayer,
                    new SimpleMenuProvider(
                            (containerId, inventory, menuPlayer) ->
                                    new SolarPanelMenu(containerId, inventory, solar),
                            Component.translatable(level.getBlockState(pos).getBlock().getDescriptionId())),
                    buffer -> buffer.writeBlockPos(pos));
        }

        return InteractionResult.CONSUME;
    }
}


package dragonshoard.arboretum.core.blocks;

import com.mojang.authlib.GameProfile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fml.loading.FMLPaths;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockController;
import dragonshoard.arboretum.core.circuits.ISocketable;
import dragonshoard.arboretum.core.multiblock.MultiblockTileEntityForestry;
import dragonshoard.arboretum.core.multiblock.MultiblockUtil;
import dragonshoard.arboretum.core.utils.InventoryUtil;
import dragonshoard.core.util.CoreInventoryUtil;
import dragonshoard.core.world.CoreBlockEntityUtil;

public abstract class BlockStructure extends BlockForestry {

    protected long previousMessageTick = 0;

    protected BlockStructure(Properties properties) {
        super(properties.strength(1.0F));
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        MultiblockTileEntityForestry<?> part =
        		CoreBlockEntityUtil.getTile(level, pos, MultiblockTileEntityForestry.class);

        if (part == null) {
            return InteractionResult.PASS;
        }

        IMultiblockController controller =
                part.getMultiblockLogic().getController();

        ItemStack heldItem = player.getItemInHand(hand);

        // An empty-handed player can inspect an unassembled multiblock.
        if (heldItem.isEmpty()) {
            if (controller != null && !controller.isAssembled()) {
                String validationError = controller.getLastValidationError();

                if (validationError != null && level.isClientSide) {
                    if (controller.getClass().getName().equals(
                            "dragonshoard.arboretum.apiculture.multiblock.AlvearyController")) {
                        logAlvearyValidationClick(
                                level,
                                pos,
                                controller,
                                validationError
                        );
                    }

                    long tick = level.getGameTime();

                    if (tick > previousMessageTick + 20) {
                        player.displayClientMessage(
                                Component.literal(validationError),
                                false);
                        previousMessageTick = tick;
                    }

                    return InteractionResult.SUCCESS;
                }
            } else if (controller == null) {
                player.displayClientMessage(
                        Component.translatable("for.multiblock.error.notConnected"),
                        false);
                return InteractionResult.SUCCESS;
            }
        }

        // A multiblock must be assembled before its GUI can be opened.
        if (controller == null || !controller.isAssembled()) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            part.openGui(player);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void logAlvearyValidationClick(
            Level level,
            BlockPos clickedPos,
            IMultiblockController controller,
            String validationError) {
        BlockPos errorPos = controller.getLastValidationErrorPosition();
        String message = String.format(
                "%s | event=validation_message_shown | thread=%s | dimension=%s | clicked_pos=%s | controller=%d | controller_class=%s | assembled=%s | parts=%d | error=%s | error_pos=%s%n",
                Instant.now(),
                Thread.currentThread().getName(),
                level.dimension().location(),
                clickedPos,
                controller.hashCode(),
                controller.getClass().getName(),
                controller.isAssembled(),
                controller.getComponents().size(),
                validationError,
                errorPos
        );

        Path logFile = FMLPaths.GAMEDIR.get()
                .resolve("logs")
                .resolve("arboretum-alveary-debug.log");

        try {
            Files.createDirectories(logFile.getParent());
            Files.writeString(
                    logFile,
                    message,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
        	dragonshoard.core.util.Log.error(
                    "Could not write Alveary click diagnostics to " + logFile);
        }
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            LivingEntity placer,
            ItemStack stack) {

        super.setPlacedBy(level, pos, state, placer, stack);

        if (level.isClientSide || !(placer instanceof Player player)) {
            return;
        }

        CoreBlockEntityUtil.actOnTile(
                level,
                pos,
                MultiblockTileEntityForestry.class,
                tile -> {
                    GameProfile gameProfile = player.getGameProfile();
                    tile.setOwner(gameProfile);
                });
    }

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving) {

        if (state.getBlock() != newState.getBlock() && !level.isClientSide) {
        	CoreBlockEntityUtil.actOnTile(
                    level,
                    pos,
                    IMultiblockComponent.class,
                    tile -> {
                        // Drop inventories if this is the last remaining part.
                        if (MultiblockUtil.getNeighboringParts(level, tile).isEmpty()) {
                            if (tile instanceof net.minecraft.world.Container inventory) {
                            	CoreInventoryUtil.dropInventory(inventory, level, pos);
                            }

                            if (tile instanceof ISocketable socketable) {
                                InventoryUtil.dropSockets(socketable, level, pos);
                            }
                        }

                        if (tile instanceof IMultiblockComponent.HasInventory hasInventory) {
                        	CoreInventoryUtil.dropInventory(
                                    hasInventory.getInternalInventory(),
                                    level,
                                    pos);
                        }
                    });
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }
}

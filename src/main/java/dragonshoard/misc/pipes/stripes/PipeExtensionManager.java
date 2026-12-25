
package dragonshoard.misc.pipes.stripes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.authlib.GameProfile;

import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.BuildCraftAPI;
import dragonshoard.api.pipes.IStripesActivator;
import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.IPipeExtensionManager;
import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeDefinition;

import dragonshoard.core.util.BlockUtil;
import dragonshoard.core.util.CapUtil;
import dragonshoard.core.util.InventoryUtil;

import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourStripes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public enum PipeExtensionManager implements IPipeExtensionManager {
    INSTANCE;

    private final Map<ResourceKey<Level>, List<PipeExtensionRequest>> requests =
            new HashMap<>();

    private final Set<PipeDefinition> retractionPipeDefs =
            new HashSet<>();

    @Override
    public boolean requestPipeExtension(
            Level level,
            BlockPos pos,
            Direction direction,
            IStripesActivator stripes,
            ItemStack stack
    ) {
        if (level.isClientSide
                || stack.isEmpty()
                || !(stack.getItem() instanceof IItemPipe pipeItem)) {
            return false;
        }

        List<PipeExtensionRequest> list = requests.computeIfAbsent(
                level.dimension(),
                key -> new ArrayList<>()
        );

        return list.add(
                new PipeExtensionRequest(
                        pos,
                        direction,
                        stripes,
                        pipeItem.getDefinition(),
                        stack.copy()
                )
        );
    }

    @Override
    public void registerRetractionPipe(PipeDefinition pipeDefinition) {
        if (pipeDefinition != null) {
            retractionPipeDefs.add(pipeDefinition);
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != Phase.END
                || event.side.isClient()) {
            return;
        }

        Level level = event.level;
        List<PipeExtensionRequest> list =
                requests.get(level.dimension());

        if (list == null || list.isEmpty()) {
            return;
        }

        for (PipeExtensionRequest request : List.copyOf(list)) {
            if (!(level instanceof ServerLevel serverLevel)) {
                continue;
            }

            if (retractionPipeDefs.contains(request.pipeDef)) {
                retract(serverLevel, request);
            } else {
                extend(serverLevel, request);
            }
        }

        list.clear();
    }

    private void retract(
            ServerLevel level,
            PipeExtensionRequest request
    ) {
        Direction retractDirection = request.direction.getOpposite();

        if (!isValidRetractionPath(level, request, retractDirection)) {
            List<Direction> possible = new ArrayList<>();

            for (Direction direction : Direction.values()) {
                if (direction.getAxis() != request.direction.getAxis()
                        && isValidRetractionPath(level, request, direction)) {
                    possible.add(direction);
                }
            }

            if (possible.isEmpty()) {
                request.stripes.sendItem(
                        request.stack.copy(),
                        request.direction
                );
                return;
            }

            retractDirection = possible.get(
                    level.random.nextInt(possible.size())
            );
        }

        BlockPos targetPos = request.pos.relative(retractDirection);

        NonNullList<ItemStack> stacksToSendBack =
                NonNullList.create();

        stacksToSendBack.add(request.stack.copy());

        BlockSnapshot stripesSnapshot = BlockSnapshot.create(
                level.dimension(),
                level,
                request.pos
        );

        BlockSnapshot targetSnapshot = BlockSnapshot.create(
                level.dimension(),
                level,
                targetPos
        );

        BlockEntity stripesTile = level.getBlockEntity(request.pos);

        IPipeHolder holder = CapUtil.getCapability(
                stripesTile,
                PipeApi.CAP_PIPE_HOLDER,
                null
        );

        if (holder == null || holder.getPipe() == null) {
            BCLog.logger.warn(
                    "Invalid stripes retraction request at {}. Tile: {}",
                    request.pos,
                    stripesTile
            );
            return;
        }

        GameProfile owner = holder.getOwner();

        PipeBehaviour behaviour = holder.getPipe().getBehaviour();

        if (behaviour instanceof PipeBehaviourStripes stripesBehaviour) {
            stripesBehaviour.setDirection(retractDirection.getOpposite());
        }

        NonNullList<ItemStack> targetDrops =
                NonNullList.create();

        boolean canceled = !BlockUtil.breakBlock(
                level,
                targetPos,
                targetDrops,
                request.pos,
                owner
        );

        if (canceled) {
            targetSnapshot.restore(true, true);
            onBlockEntityRestored(level, targetPos);
        }

        if (!canceled) {
            FakePlayer player = BuildCraftAPI.fakePlayerProvider
                    .getFakePlayer(level, owner, targetPos);

            player.getInventory().clearContent();

            if (!stripesSnapshot.restoreToLocation(
                    level,
                    targetPos,
                    true,
                    true
            )) {
                canceled = true;
                targetSnapshot.restore(true, true);
                stripesSnapshot.restore(true, true);
            } else {
                BlockSnapshot placementSnapshot = targetSnapshot;

                canceled = ForgeEventFactory.onBlockPlace(
                        player,
                        placementSnapshot,
                        request.direction
                );

                if (canceled) {
                    targetSnapshot.restore(true, true);
                    stripesSnapshot.restore(true, true);
                } else {
                    playBreakSound(level, targetPos, targetSnapshot);

                    canceled = !BlockUtil.breakBlock(
                            level,
                            request.pos,
                            NonNullList.create(),
                            request.pos,
                            owner
                    );

                    if (canceled) {
                        stripesSnapshot.restore(true, true);
                        targetSnapshot.restore(true, true);
                    } else {
                        stacksToSendBack.addAll(targetDrops);
                        collectPlayerItems(player, stacksToSendBack);
                    }
                }
            }
        }

        cleanup(
                level,
                request,
                targetPos,
                stacksToSendBack,
                canceled
        );
    }

    private void extend(
            ServerLevel level,
            PipeExtensionRequest request
    ) {
        BlockPos targetPos = request.pos.relative(request.direction);

        if (!level.getBlockState(targetPos).isAir()
                && !level.getBlockState(targetPos).canBeReplaced()) {
            request.stripes.sendItem(
                    request.stack.copy(),
                    request.direction
            );
            return;
        }

        NonNullList<ItemStack> stacksToSendBack =
                NonNullList.create();

        BlockSnapshot stripesSnapshot = BlockSnapshot.create(
                level.dimension(),
                level,
                request.pos
        );

        BlockEntity stripesTile = level.getBlockEntity(request.pos);

        IPipeHolder holder = CapUtil.getCapability(
                stripesTile,
                PipeApi.CAP_PIPE_HOLDER,
                null
        );

        if (holder == null || holder.getPipe() == null) {
            BCLog.logger.warn(
                    "Invalid stripes extension request at {}. Tile: {}",
                    request.pos,
                    stripesTile
            );
            return;
        }

        GameProfile owner = holder.getOwner();

        boolean canceled = !BlockUtil.breakBlock(
                level,
                request.pos,
                NonNullList.create(),
                request.pos,
                owner
        );

        if (canceled) {
            stacksToSendBack.add(request.stack.copy());
            stripesSnapshot.restore(true, true);
            onBlockEntityRestored(level, request.pos);
        }

        NonNullList<ItemStack> placedPipeRemainders =
                NonNullList.create();

        if (!canceled) {
            FakePlayer player = BuildCraftAPI.fakePlayerProvider
                    .getFakePlayer(level, owner, request.pos);

            Inventory inventory = player.getInventory();
            inventory.clearContent();
            inventory.setItem(inventory.selected, request.stack.copy());

            BlockHitResult hit = new BlockHitResult(
                    Vec3.atCenterOf(request.pos),
                    request.direction.getOpposite(),
                    request.pos,
                    false
            );

            InteractionResult result = ForgeHooks.onPlaceItemIntoWorld(
                    new UseOnContext(
                            player,
                            InteractionHand.MAIN_HAND,
                            hit
                    )
            );

            collectPlayerItems(player, placedPipeRemainders);

            if (!result.consumesAction()) {
                canceled = true;
                stripesSnapshot.restore(true, true);
                onBlockEntityRestored(level, request.pos);
            }
        }

        if (!canceled) {
            BlockSnapshot targetSnapshot = BlockSnapshot.create(
                    level.dimension(),
                    level,
                    targetPos
            );

            FakePlayer player = BuildCraftAPI.fakePlayerProvider
                    .getFakePlayer(level, owner, targetPos);

            player.getInventory().clearContent();

            if (!stripesSnapshot.restoreToLocation(
                    level,
                    targetPos,
                    true,
                    true
            )) {
                canceled = true;
                stripesSnapshot.restore(true, true);
            } else {
                canceled = ForgeEventFactory.onBlockPlace(
                        player,
                        targetSnapshot,
                        request.direction.getOpposite()
                );

                if (canceled) {
                    targetSnapshot.restore(true, true);
                    stripesSnapshot.restore(true, true);
                } else {
                    stacksToSendBack.addAll(placedPipeRemainders);
                }
            }
        } else {
            stacksToSendBack.addAll(placedPipeRemainders);
        }

        cleanup(
                level,
                request,
                targetPos,
                stacksToSendBack,
                canceled
        );
    }

    private void cleanup(
            ServerLevel level,
            PipeExtensionRequest request,
            BlockPos targetPos,
            NonNullList<ItemStack> stacksToSendBack,
            boolean canceled
    ) {
        BlockPos stripesPos = canceled ? request.pos : targetPos;

        BlockEntity stripesTile = level.getBlockEntity(stripesPos);

        if (stripesTile == null) {
            InventoryUtil.dropAll(
                    level,
                    targetPos,
                    stacksToSendBack
            );
            return;
        }

        if (!canceled) {
            stripesTile.setChanged();
        }

        IPipeHolder holder = CapUtil.getCapability(
                stripesTile,
                PipeApi.CAP_PIPE_HOLDER,
                null
        );

        if (holder == null || holder.getPipe() == null) {
            InventoryUtil.dropAll(
                    level,
                    targetPos,
                    stacksToSendBack
            );
            return;
        }

        PipeBehaviour behaviour = holder.getPipe().getBehaviour();

        if (behaviour instanceof IStripesActivator stripes) {
            for (ItemStack stack : stacksToSendBack) {
                if (stack.isEmpty()) {
                    continue;
                }

                ItemStack copy = stack.copy();

                if (!stripes.sendItem(copy, request.direction)) {
                    stripes.dropItem(copy, request.direction);
                }
            }
        } else {
            InventoryUtil.dropAll(
                    level,
                    targetPos,
                    stacksToSendBack
            );
        }
    }

    private boolean isValidRetractionPath(
            ServerLevel level,
            PipeExtensionRequest request,
            Direction retractDirection
    ) {
        BlockEntity tile = level.getBlockEntity(
                request.pos.relative(retractDirection)
        );

        IPipe pipe = CapUtil.getCapability(
                tile,
                PipeApi.CAP_PIPE,
                null
        );

        if (pipe == null) {
            return false;
        }

        boolean connected = false;

        for (Direction direction : Direction.values()) {
            IPipe.ConnectedType type = pipe.getConnectedType(direction);

            if (type == IPipe.ConnectedType.TILE) {
                return false;
            }

            if (direction == retractDirection.getOpposite()
                    && type != IPipe.ConnectedType.PIPE) {
                return false;
            }

            if (direction != retractDirection.getOpposite()
                    && connected
                    && type != null) {
                return false;
            }

            if (direction != retractDirection.getOpposite()
                    && !connected
                    && type != null) {
                connected = true;
            }
        }

        return true;
    }

    private void collectPlayerItems(
            FakePlayer player,
            NonNullList<ItemStack> destination
    ) {
        Inventory inventory = player.getInventory();

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.removeItemNoUpdate(i);

            if (!stack.isEmpty()) {
                destination.add(stack);
            }
        }
    }

    private void onBlockEntityRestored(
            ServerLevel level,
            BlockPos pos
    ) {
        BlockEntity tile = level.getBlockEntity(pos);

        if (tile != null) {
            tile.setChanged();
            tile.onLoad();
        }
    }

    private void playBreakSound(
            ServerLevel level,
            BlockPos pos,
            BlockSnapshot snapshot
    ) {
        level.playSound(
                null,
                pos,
                snapshot.getReplacedBlock()
                        .getSoundType()
                        .getBreakSound(),
                SoundSource.BLOCKS,
                1.0F,
                1.0F
        );
    }

    private static class PipeExtensionRequest {
        private final BlockPos pos;
        private final Direction direction;
        private final IStripesActivator stripes;
        private final PipeDefinition pipeDef;
        private final ItemStack stack;

        private PipeExtensionRequest(
                BlockPos pos,
                Direction direction,
                IStripesActivator stripes,
                PipeDefinition pipeDef,
                ItemStack stack
        ) {
            this.pos = pos;
            this.direction = direction;
            this.stripes = stripes;
            this.pipeDef = pipeDef;
            this.stack = stack;
        }
    }
}

package dragonshoard.core.item;

import java.util.Iterator;
import java.util.stream.Collectors;

import com.google.common.collect.ImmutableList;

import org.apache.commons.lang3.tuple.Pair;

import dragonshoard.core.marker.MarkerCache;
import dragonshoard.core.marker.MarkerSubCache;
import dragonshoard.core.marker.PathSubCache;
import dragonshoard.core.marker.VolumeSubCache;
import dragonshoard.core.marker.volume.Addon;
import dragonshoard.core.marker.volume.EnumAddonSlot;
import dragonshoard.core.marker.volume.Lock;
import dragonshoard.core.marker.volume.VolumeBox;
import dragonshoard.core.marker.volume.WorldSavedDataVolumeBoxes;
import dragonshoard.core.util.AdvancementUtil;
import dragonshoard.core.util.PositionUtil;
import dragonshoard.core.util.PositionUtil.Line;
import dragonshoard.core.util.PositionUtil.LineSkewResult;
import dragonshoard.core.util.VecUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.minecraft.world.InteractionResultHolder;

public class ItemMarkerConnector extends ItemBC_Neptune {

    private static final ResourceLocation ADVANCEMENT_VOLUME_MARKER =
        new ResourceLocation("buildcraftcore", "markers");

    private static final ResourceLocation ADVANCEMENT_PATH_MARKER =
        new ResourceLocation("buildcraftcore", "path_markers");

    public ItemMarkerConnector(String id) {
        super(id);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
        Level level,
        Player player,
        InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.pass(stack);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            for (MarkerCache<?> cache : MarkerCache.CACHES) {
                if (interactCache(cache.getSubCache(level), serverPlayer)) {
                    player.swing(hand);
                    break;
                }
            }
        }

        InteractionResult result = onItemRightClickVolumeBoxes(level, player);

        return new InteractionResultHolder<>(result, stack);
    }

    private static <S extends MarkerSubCache<?>> boolean interactCache(
        S cache,
        ServerPlayer player
    ) {
        MarkerLineInteraction best = null;

        Vec3 playerPos = player.getEyePosition();
        Vec3 playerLook = player.getLookAngle();

        for (BlockPos marker : cache.getAllMarkers()) {
            ImmutableList<BlockPos> possibles =
                cache.getValidConnections(marker);

            for (BlockPos possible : possibles) {
                MarkerLineInteraction interaction =
                    new MarkerLineInteraction(
                        marker,
                        possible,
                        playerPos,
                        playerLook
                    );

                if (interaction.didInteract()) {
                    best = interaction.getBetter(best);
                }
            }
        }

        if (best == null) {
            return false;
        }

        if (cache.tryConnect(best.marker1, best.marker2)
            || cache.tryConnect(best.marker2, best.marker1)) {

            if (cache instanceof VolumeSubCache) {
                AdvancementUtil.unlockAdvancement(
                    player,
                    ADVANCEMENT_VOLUME_MARKER
                );
            } else if (cache instanceof PathSubCache) {
                AdvancementUtil.unlockAdvancement(
                    player,
                    ADVANCEMENT_PATH_MARKER
                );
            }

            return true;
        }

        return false;
    }

    public static boolean doesInteract(
        BlockPos a,
        BlockPos b,
        Player player
    ) {
        return new MarkerLineInteraction(
            a,
            b,
            player.getEyePosition(),
            player.getLookAngle()
        ).didInteract();
    }

    private InteractionResult onItemRightClickVolumeBoxes(
        Level level,
        Player player
    ) {
        WorldSavedDataVolumeBoxes volumeBoxes =
            WorldSavedDataVolumeBoxes.get(level);

        VolumeBox currentEditing =
            volumeBoxes.getCurrentEditing(player);

        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(
            player.getLookAngle().scale(4.0D)
        );

        Pair<VolumeBox, EnumAddonSlot> selectingVolumeBoxAndSlot =
            EnumAddonSlot.getSelectingVolumeBoxAndSlot(
                player,
                volumeBoxes.volumeBoxes
            );

        VolumeBox addonVolumeBox = selectingVolumeBoxAndSlot.getLeft();
        EnumAddonSlot addonSlot = selectingVolumeBoxAndSlot.getRight();

        if (addonVolumeBox != null && addonSlot != null) {
            if (addonVolumeBox.addons.containsKey(addonSlot)
                && addonVolumeBox.getLockTargetsStream().noneMatch(target ->
                    target instanceof Lock.Target.TargetAddon
                        && ((Lock.Target.TargetAddon) target).slot == addonSlot
                )) {

                if (player.isShiftKeyDown()) {
                    addonVolumeBox.addons.get(addonSlot).onRemoved();
                    addonVolumeBox.addons.remove(addonSlot);
                    volumeBoxes.setDirty();
                } else {
                    addonVolumeBox.addons.get(addonSlot)
                        .onPlayerRightClick(player);
                    volumeBoxes.setDirty();
                }
            }
        } else if (player.isShiftKeyDown()) {

            if (currentEditing == null) {
                for (Iterator<VolumeBox> iterator =
                    volumeBoxes.volumeBoxes.iterator(); iterator.hasNext();) {

                    VolumeBox volumeBox = iterator.next();

                    if (volumeBox.box.getBoundingBox()
                        .clip(start, end).isPresent()) {

                        if (volumeBox.getLockTargetsStream().noneMatch(
                            Lock.Target.TargetResize.class::isInstance
                        )) {
                            volumeBox.addons.values()
                                .forEach(Addon::onRemoved);

                            iterator.remove();
                            volumeBoxes.setDirty();

                            return InteractionResult.SUCCESS;
                        } else {
                            return InteractionResult.FAIL;
                        }
                    }
                }
            } else {
                currentEditing.cancelEditing();
                volumeBoxes.setDirty();

                return InteractionResult.SUCCESS;
            }

        } else {

            if (currentEditing == null) {
                VolumeBox bestVolumeBox = null;
                double bestDist = Double.MAX_VALUE;
                BlockPos editing = null;

                for (VolumeBox volumeBox :
                    volumeBoxes.volumeBoxes.stream()
                        .filter(box ->
                            box.getLockTargetsStream().noneMatch(
                                Lock.Target.TargetResize.class::isInstance
                            )
                        )
                        .collect(Collectors.toList())
                ) {
                    for (BlockPos pos : PositionUtil.getCorners(
                        volumeBox.box.min(),
                        volumeBox.box.max()
                    )) {
                        AABB cornerBox = new AABB(pos);

                        var hit = cornerBox.clip(start, end);

                        if (hit.isPresent()) {
                            double dist = hit.get().distanceTo(start);

                            if (bestDist > dist) {
                                bestDist = dist;
                                bestVolumeBox = volumeBox;
                                editing = pos;
                            }
                        }
                    }
                }

                if (bestVolumeBox != null) {
                    bestVolumeBox.setPlayer(player);

                    BlockPos min = bestVolumeBox.box.min();
                    BlockPos max = bestVolumeBox.box.max();

                    BlockPos held = min;

                    if (editing.getX() == min.getX()) {
                        held = VecUtil.replaceValue(
                            held,
                            Direction.Axis.X,
                            max.getX()
                        );
                    }

                    if (editing.getY() == min.getY()) {
                        held = VecUtil.replaceValue(
                            held,
                            Direction.Axis.Y,
                            max.getY()
                        );
                    }

                    if (editing.getZ() == min.getZ()) {
                        held = VecUtil.replaceValue(
                            held,
                            Direction.Axis.Z,
                            max.getZ()
                        );
                    }

                    bestVolumeBox.setHeldDistOldMinOldMax(
                        held,
                        Math.max(1.5D, bestDist + 0.5D),
                        bestVolumeBox.box.min(),
                        bestVolumeBox.box.max()
                    );

                    volumeBoxes.setDirty();

                    return InteractionResult.SUCCESS;
                }

            } else {
                currentEditing.confirmEditing();
                volumeBoxes.setDirty();

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.FAIL;
    }

    private static class MarkerLineInteraction {

        public final BlockPos marker1;
        public final BlockPos marker2;

        public final double distToPoint;
        public final double distToLine;

        public MarkerLineInteraction(
            BlockPos marker1,
            BlockPos marker2,
            Vec3 playerPos,
            Vec3 playerEndPos
        ) {
            this.marker1 = marker1;
            this.marker2 = marker2;

            LineSkewResult interactionPoint =
                PositionUtil.findLineSkewPoint(
                    new Line(
                        VecUtil.convertCenter(marker1),
                        VecUtil.convertCenter(marker2)
                    ),
                    playerPos,
                    playerEndPos
                );

            distToPoint =
                interactionPoint.closestPos.distanceTo(playerPos);

            distToLine = interactionPoint.distFromLine;
        }

        public boolean didInteract() {
            return distToPoint <= 3.0D && distToLine < 0.3D;
        }

        public MarkerLineInteraction getBetter(
            MarkerLineInteraction other
        ) {
            if (other == null) {
                return this;
            }

            if (other.marker1.equals(marker2)
                && other.marker2.equals(marker1)) {
                return other;
            }

            if (other.distToLine < distToLine) {
                return other;
            }

            if (other.distToLine > distToLine) {
                return this;
            }

            if (other.distToPoint < distToPoint) {
                return other;
            }

            return this;
        }
    }
}
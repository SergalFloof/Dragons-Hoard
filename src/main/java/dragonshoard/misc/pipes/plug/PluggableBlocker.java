package dragonshoard.misc.pipes.plug;

import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.api.pipes.pluggable.PluggableDefinition;
import dragonshoard.api.pipes.pluggable.PluggableModelKey;
import dragonshoard.core.util.AdvancementUtil;
import dragonshoard.misc.pipes.client.model.key.KeyPlugBlocker;
import dragonshoard.registry.ItemReg;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class PluggableBlocker extends PipePluggable {

    private static final AABB[] BOXES = new AABB[6];

    private static final ResourceLocation ADVANCEMENT_PLACE_PLUG =
            new ResourceLocation("buildcrafttransport", "plugging_the_gap");

    static {
        double ll = 2 / 16.0;
        double lu = 4 / 16.0;
        double ul = 12 / 16.0;
        double uu = 14 / 16.0;

        double min = 4 / 16.0;
        double max = 12 / 16.0;

        BOXES[Direction.DOWN.ordinal()] =
                new AABB(min, ll, min, max, lu, max);
        BOXES[Direction.UP.ordinal()] =
                new AABB(min, ul, min, max, uu, max);
        BOXES[Direction.NORTH.ordinal()] =
                new AABB(min, min, ll, max, max, lu);
        BOXES[Direction.SOUTH.ordinal()] =
                new AABB(min, min, ul, max, max, uu);
        BOXES[Direction.WEST.ordinal()] =
                new AABB(ll, min, min, lu, max, max);
        BOXES[Direction.EAST.ordinal()] =
                new AABB(ul, min, min, uu, max, max);
    }

    public PluggableBlocker(
            PluggableDefinition definition,
            IPipeHolder holder,
            Direction side
    ) {
        super(definition, holder, side);
    }

    @Override
    public AABB getBoundingBox() {
        return BOXES[side.ordinal()];
    }

    @Override
    public boolean isBlocking() {
        return true;
    }

    @Override
    public ItemStack getPickStack() {
        return new ItemStack(ItemReg.PIPE_PLUG_BLOCKER.get());
    }

    @Override
    public void onPlacedBy(Player player) {
        super.onPlacedBy(player);

        if (player instanceof ServerPlayer serverPlayer
                && holder.getPipe() != null
                && holder.getPipe().isConnected(side)) {
            AdvancementUtil.unlockAdvancement(
                    serverPlayer,
                    ADVANCEMENT_PLACE_PLUG
            );
        }
    }

    @Override
    public PluggableModelKey getModelRenderKey(RenderType layer) {
        if (layer == RenderType.cutout()) {
            return new KeyPlugBlocker(side);
        }

        return null;
    }
}
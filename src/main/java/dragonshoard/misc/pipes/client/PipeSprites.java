package dragonshoard.misc.pipes.client;

import java.util.EnumMap;
import java.util.Locale;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.core.client.sprite.SpriteHolderRegistry;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourEmzuli.SlotIndex;

@OnlyIn(Dist.CLIENT)
public final class PipeSprites {

    public static final SpriteHolder PIPE_COLOUR;
    public static final SpriteHolder PIPE_COLOUR_BORDER_OUTER;
    public static final SpriteHolder PIPE_COLOUR_BORDER_INNER;

    public static final SpriteHolder[] ACTION_PIPE_COLOUR;

    public static final EnumMap<SlotIndex, SpriteHolder> ACTION_EXTRACTION_PRESET;

    private static final EnumMap<Direction, SpriteHolder> ACTION_PIPE_DIRECTION;

    public static final SpriteHolder TRIGGER_POWER_REQUESTED;
    public static final SpriteHolder TRIGGER_ITEMS_TRAVERSING;
    public static final SpriteHolder TRIGGER_FLUIDS_TRAVERSING;

    static {
        PIPE_COLOUR = getTransportHolder("pipes/overlay_stained");
        PIPE_COLOUR_BORDER_OUTER = getTransportHolder("pipes/colour_border_outer");
        PIPE_COLOUR_BORDER_INNER = getTransportHolder("pipes/colour_border_inner");

        ACTION_PIPE_COLOUR = new SpriteHolder[DyeColor.values().length];

        for (DyeColor colour : DyeColor.values()) {
            ACTION_PIPE_COLOUR[colour.getId()] =
                    getCoreHolder("items/paintbrush/" + colour.getName());
        }

        ACTION_EXTRACTION_PRESET = new EnumMap<>(SlotIndex.class);

        for (SlotIndex index : SlotIndex.VALUES) {
            ACTION_EXTRACTION_PRESET.put(
                    index,
                    getTransportHolder(
                            "triggers/extraction_preset_"
                                    + index.colour.getName()
                    )
            );
        }

        ACTION_PIPE_DIRECTION = new EnumMap<>(Direction.class);

        for (Direction direction : Direction.values()) {
            ACTION_PIPE_DIRECTION.put(
                    direction,
                    getCoreHolder(
                            "triggers/trigger_dir_"
                                    + direction.getName().toLowerCase(Locale.ROOT)
                    )
            );
        }

        TRIGGER_POWER_REQUESTED =
                getTransportHolder("triggers/trigger_pipecontents_requestsenergy");

        TRIGGER_ITEMS_TRAVERSING =
                getTransportHolder("triggers/trigger_pipecontents_containsitems");

        TRIGGER_FLUIDS_TRAVERSING =
                getTransportHolder("triggers/trigger_pipecontents_containsfluids");
    }

    private PipeSprites() {
    }

    private static SpriteHolder getTransportHolder(String path) {
        return SpriteHolderRegistry.getHolder(
                new ResourceLocation("buildcrafttransport", path)
        );
    }

    private static SpriteHolder getCoreHolder(String path) {
        return SpriteHolderRegistry.getHolder(
                new ResourceLocation("buildcraftcore", path)
        );
    }

    public static SpriteHolder getPipeDirection(Direction direction) {
        return ACTION_PIPE_DIRECTION.get(direction);
    }
}
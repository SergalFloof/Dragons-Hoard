
package dragonshoard.misc.pipes.statements;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;

import dragonshoard.api.statements.StatementManager;

import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourEmzuli.SlotIndex;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourLimiter;

public final class PipeStatements {

    public static final TriggerPowerRequested TRIGGER_POWER_REQUESTED;
    public static final TriggerItemsTraversing TRIGGER_ITEMS_TRAVERSING;
    public static final TriggerFluidsTraversing TRIGGER_FLUIDS_TRAVERSING;

    public static final ActionPipeColor[] ACTION_PIPE_COLOUR;
    public static final ActionExtractionPreset[] ACTION_EXTRACTION_PRESET;
    public static final ActionPipeDirection[] ACTION_PIPE_DIRECTION;

    public static final ActionPowerLimit.ActionIronRfLimit[] ACTION_IRON_RF_LIMIT;
    public static final ActionPowerLimit.ActionDiamondRfLimit[] ACTION_DIAMOND_RF_LIMIT;

    static {
        ACTION_PIPE_COLOUR = new ActionPipeColor[DyeColor.values().length];

        for (DyeColor colour : DyeColor.values()) {
            ACTION_PIPE_COLOUR[colour.getId()] = new ActionPipeColor(colour);
        }

        ACTION_EXTRACTION_PRESET =
                new ActionExtractionPreset[SlotIndex.VALUES.length];

        for (SlotIndex index : SlotIndex.VALUES) {
            ACTION_EXTRACTION_PRESET[index.ordinal()] =
                    new ActionExtractionPreset(index);
        }

        ACTION_PIPE_DIRECTION =
                new ActionPipeDirection[Direction.values().length];

        for (Direction direction : Direction.values()) {
            ACTION_PIPE_DIRECTION[direction.ordinal()] =
                    new ActionPipeDirection(direction);
        }

        TRIGGER_POWER_REQUESTED = new TriggerPowerRequested();
        TRIGGER_ITEMS_TRAVERSING = new TriggerItemsTraversing();
        TRIGGER_FLUIDS_TRAVERSING = new TriggerFluidsTraversing();

        ACTION_IRON_RF_LIMIT =
                new ActionPowerLimit.ActionIronRfLimit[
                        PipeBehaviourLimiter.MAX_SHIFT + 1
                ];

        ACTION_DIAMOND_RF_LIMIT =
                new ActionPowerLimit.ActionDiamondRfLimit[
                        PipeBehaviourLimiter.MAX_SHIFT + 1
                ];

        int index = 0;

        for (int shift = PipeBehaviourLimiter.MAX_SHIFT; shift >= 0; shift--) {
            ACTION_IRON_RF_LIMIT[index] =
                    new ActionPowerLimit.ActionIronRfLimit(shift);

            ACTION_DIAMOND_RF_LIMIT[index] =
                    new ActionPowerLimit.ActionDiamondRfLimit(shift);

            index++;
        }
    }

    private PipeStatements() {
    }

    public static void preInit() {
        StatementManager.registerTriggerProvider(
                TriggerProviderPipes.INSTANCE
        );

        StatementManager.registerActionProvider(
                ActionProviderPipes.INSTANCE
        );
    }
}

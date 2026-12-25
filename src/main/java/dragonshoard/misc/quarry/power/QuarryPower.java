
package dragonshoard.misc.quarry.power;

import dragonshoard.core.power.MachinePower;

/**
 * Dedicated power system for the BuildCraft quarry.
 *
 * All costs are Forge Energy. No MJ conversion is used.
 * Power input and machine work are kept separate so additional
 * power sources can be integrated later.
 */
public class QuarryPower extends MachinePower {

    public static final int CAPACITY = 4_000_000;
    public static final int MAX_RECEIVE = 20_000;

    /** Maximum energy the quarry can spend on work in one tick. */
    public static final int MAX_WORK_PER_TICK = 20_000;

    /** Energy costs for individual quarry operations. */
    public static final int FRAME_BLOCK_COST = 250;
    public static final int BASE_BLOCK_BREAK_COST = 500;
    public static final int DRILL_MOVE_COST_PER_BLOCK = 200;

    /** Chunk loading upkeep, paid for every loaded chunk each tick. */
    public static final int CHUNK_UPKEEP_PER_TICK = 10;

    private int workUsedThisTick;

    public QuarryPower(Runnable changeHandler) {
        super(CAPACITY, MAX_RECEIVE, changeHandler);
    }

    /**
     * Resets the quarry's work allowance at the beginning
     * of each server tick.
     */
    public void beginTick() {
        workUsedThisTick = 0;
    }

    /**
     * Returns the remaining work allowance for this tick.
     */
    public int getRemainingWork() {
        return Math.max(
                0,
                MAX_WORK_PER_TICK - workUsedThisTick
        );
    }

    /**
     * Consumes energy for quarry work.
     *
     * Returns the amount actually consumed.
     */
    public int consumeWork(int requested) {
        if (requested <= 0) {
            return 0;
        }

        int amount = Math.min(
                requested,
                getRemainingWork()
        );

        amount = Math.min(
                amount,
                getEnergyStored()
        );

        if (amount <= 0) {
            return 0;
        }

        int consumed = consume(amount);
        workUsedThisTick += consumed;

        return consumed;
    }

    /**
     * Calculates the energy cost of breaking a block.
     * Hardness is supplied by the block state.
     */
    public int getBlockBreakCost(float hardness) {
        if (hardness < 0) {
            return Integer.MAX_VALUE;
        }

        double cost = BASE_BLOCK_BREAK_COST
                * Math.max(1.0D, hardness);

        return (int) Math.min(
                Integer.MAX_VALUE,
                Math.ceil(cost)
        );
    }

    public int getFrameBlockCost() {
        return FRAME_BLOCK_COST;
    }

    public int getDrillMoveCost(double distance) {
        if (distance <= 0) {
            return 0;
        }

        double cost = distance
                * DRILL_MOVE_COST_PER_BLOCK;

        return (int) Math.min(
                Integer.MAX_VALUE,
                Math.ceil(cost)
        );
    }

    public int getChunkLoadingCost(int chunkCount) {
        return Math.max(0, chunkCount)
                * CHUNK_UPKEEP_PER_TICK;
    }

    /**
     * Pays the upkeep for the quarry's currently loaded chunks.
     */
    public boolean payChunkLoadingUpkeep(int chunkCount) {
        int cost = getChunkLoadingCost(chunkCount);

        if (cost == 0) {
            return true;
        }

        return consume(cost) == cost;
    }

    public int getWorkUsedThisTick() {
        return workUsedThisTick;
    }

    public float getPowerFillPercentage() {
        return getMaxEnergyStored() <= 0
                ? 0.0F
                : getEnergyStored()
                        / (float) getMaxEnergyStored();
    }
}

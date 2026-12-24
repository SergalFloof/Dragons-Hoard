package dragonshoard.api.core;

import net.minecraft.world.level.Level;

public class SafeTimeTracker {

    private long lastMark = Long.MIN_VALUE;
    private long duration = -1L;
    private long randomRange = 0L;
    private long lastRandomDelay = 0L;
    private long internalDelay = 1L;

    public SafeTimeTracker() {
    }

    public SafeTimeTracker(long delay) {
        this.internalDelay = delay;
    }

    public SafeTimeTracker(long delay, long random) {
        this.internalDelay = delay;
        this.randomRange = random;
    }

    public boolean markTimeIfDelay(Level level) {
        return markTimeIfDelay(level, internalDelay);
    }

    public boolean markTimeIfDelay(Level level, long delay) {
        if (level == null) {
            return false;
        }

        long currentTime = level.getGameTime();

        if (currentTime < lastMark) {
            lastMark = currentTime;
            return false;
        }

        if (lastMark + delay + lastRandomDelay <= currentTime) {
            duration = currentTime - lastMark;
            lastMark = currentTime;
            lastRandomDelay = (long) (Math.random() * randomRange);
            return true;
        }

        return false;
    }

    public long durationOfLastDelay() {
        return duration > 0L ? duration : 0L;
    }

    public void markTime(Level level) {
        if (level != null) {
            lastMark = level.getGameTime();
        }
    }
}
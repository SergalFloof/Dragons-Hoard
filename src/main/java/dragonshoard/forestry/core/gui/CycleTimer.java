
package dragonshoard.forestry.core.gui;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.gui.screens.Screen;

public class CycleTimer {
    private long startTime;
    private long drawTime;
    private long pausedDuration = 0L;

    public CycleTimer(int offset) {
        long time = System.currentTimeMillis();
        this.startTime = time - (long) offset * 1000L;
        this.drawTime = time;
    }

    public <T> T getCycledItem(List<T> list, Supplier<T> fallback) {
        if (list.isEmpty()) {
            return fallback.get();
        }

        long index = ((this.drawTime - this.startTime) / 1000L)
                % list.size();

        return list.get(Math.toIntExact(index));
    }

    public void onDraw() {
        long currentTime = System.currentTimeMillis();

        if (!Screen.hasShiftDown()) {
            if (this.pausedDuration > 0L) {
                this.startTime += this.pausedDuration;
                this.pausedDuration = 0L;
            }

            this.drawTime = currentTime;
        } else {
            this.pausedDuration = currentTime - this.drawTime;
        }
    }
}


package dragonshoard.arboretum.core.gui.tooltips;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ToolTip {

    private final List<String> lines = new ArrayList<>();
    private final long delay;
    private long mouseOverStart;

    public ToolTip() {
        this.delay = 0;
    }

    public ToolTip(int delay) {
        this.delay = delay;
    }

    public void clear() {
        lines.clear();
    }

    public boolean add(String line) {
        return add(line, null);
    }

    public boolean add(String line, @Nullable ChatFormatting formatting) {
        if (formatting != null) {
            return lines.add(formatting + line);
        }
        return lines.add(line);
    }

    public boolean add(List<?> lines) {
        boolean changed = false;

        for (Object line : lines) {
            if (line instanceof String string) {
                changed |= add(string);
            }
        }

        return changed;
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public void onTick(boolean mouseOver) {
        if (delay == 0) {
            return;
        }

        if (mouseOver) {
            if (mouseOverStart == 0) {
                mouseOverStart = System.currentTimeMillis();
            }
        } else {
            mouseOverStart = 0;
        }
    }

    public boolean isReady() {
        return delay == 0
                || (mouseOverStart != 0
                && System.currentTimeMillis() - mouseOverStart >= delay);
    }

    public void refresh() {
    }
}

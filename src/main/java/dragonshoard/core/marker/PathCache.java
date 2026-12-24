package dragonshoard.core.marker;

import net.minecraft.world.level.Level;

public class PathCache extends MarkerCache<PathSubCache> {
    public static final PathCache INSTANCE = new PathCache();

    public PathCache() {
        super("path");
    }

    @Override
    protected PathSubCache createSubCache(Level level) {
        return new PathSubCache(level);
    }
}

package dragonshoard.core.marker;

import net.minecraft.world.level.Level;

public class VolumeCache extends MarkerCache<VolumeSubCache> {
    public static final VolumeCache INSTANCE = new VolumeCache();

    private VolumeCache() {
        super("volume");
    }

    @Override
    protected VolumeSubCache createSubCache(Level level) {
        return new VolumeSubCache(level);
    }
}

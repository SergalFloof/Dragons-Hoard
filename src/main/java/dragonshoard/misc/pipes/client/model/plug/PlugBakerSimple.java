package dragonshoard.misc.pipes.client.model.plug;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.api.pipes.pluggable.IPluggableStaticBaker;
import dragonshoard.api.pipes.pluggable.PluggableModelKey;
import dragonshoard.core.client.model.MutableQuad;

/**
 * An IPluggableStaticBaker that rotates a given model to the correct side
 * and returns the resulting quads.
 */
@OnlyIn(Dist.CLIENT)
public class PlugBakerSimple<K extends PluggableModelKey>
        implements IPluggableStaticBaker<K> {

    private final IQuadProvider provider;

    private final Map<Direction, List<BakedQuad>> cached =
            new EnumMap<>(Direction.class);

    private MutableQuad[] lastSeen;

    public PlugBakerSimple(IQuadProvider provider) {
        this.provider = provider;
    }

    @Override
    public List<BakedQuad> bake(K key) {
        MutableQuad[] quads = provider.getCutoutQuads();

        if (quads != lastSeen) {
            cached.clear();

            MutableQuad copy = new MutableQuad();

            for (Direction to : Direction.values()) {
                List<BakedQuad> list = new ArrayList<>();

                for (MutableQuad quad : quads) {
                    copy.copyFrom(quad);
                    copy.rotate(Direction.WEST, to, 0.5F, 0.5F, 0.5F);
                    copy.multShade();

                    list.add(copy.toBakedBlock());
                }

                cached.put(to, list);
            }

            lastSeen = quads;
        }

        return cached.get(key.side);
    }

    public interface IQuadProvider {
        MutableQuad[] getCutoutQuads();
    }
}
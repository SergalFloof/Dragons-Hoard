
package dragonshoard.misc.pipes.client.model;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.world.item.DyeColor;
import dragonshoard.api.pipes.core.EnumPipeColourType;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeFaceTex;
import dragonshoard.core.client.model.IModelCache;
import dragonshoard.core.client.model.ModelCache;
import dragonshoard.misc.pipes.client.model.key.PipeModelKey;

public class PipeModelCacheBase {
    public static IPipeBaseModelGen generator = PipeBaseModelGenStandard.INSTANCE;

    static final IModelCache<PipeBaseCutoutKey> cacheCutout;
    static final IModelCache<PipeBaseTranslucentKey> cacheTranslucent;

    static {
        cacheCutout = new ModelCache<>(PipeModelCacheBase::generateCutout);
        cacheTranslucent = new ModelCache<>(PipeModelCacheBase::generateTranslucent);
    }

    private static List<BakedQuad> generateCutout(PipeBaseCutoutKey key) {
        return generator.generateCutout(key);
    }

    private static List<BakedQuad> generateTranslucent(PipeBaseTranslucentKey key) {
        return generator.generateTranslucent(key);
    }

    public static final class PipeBaseCutoutKey {
        public final PipeDefinition definition;
        public final PipeFaceTex centerSprite;
        public final PipeFaceTex[] sideSprites;
        public final float[] connections;
        public final DyeColor colour;
        public final EnumPipeColourType colourType;

        private final int hashCode;

        public PipeBaseCutoutKey(PipeModelKey key) {
            definition = key.definition;
            centerSprite = key.center;
            sideSprites = key.sides;
            connections = key.connected;

            EnumPipeColourType defColourType = key.getColourType();

            if (key.colour != null && canBakeCutoutColour(defColourType)) {
                this.colour = key.colour;
                this.colourType = defColourType;
            } else {
                this.colour = null;
                this.colourType = null;
            }

            hashCode = Objects.hash(
                    System.identityHashCode(definition),
                    centerSprite,
                    Arrays.hashCode(sideSprites),
                    Arrays.hashCode(connections),
                    colour,
                    colourType
            );
        }

        private static boolean canBakeCutoutColour(EnumPipeColourType type) {
            return type == EnumPipeColourType.BORDER_OUTER
                    || type == EnumPipeColourType.BORDER_INNER;
        }

        @Override
        public int hashCode() {
            return hashCode;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null) return false;
            if (getClass() != obj.getClass()) return false;

            PipeBaseCutoutKey other = (PipeBaseCutoutKey) obj;

            if (definition != other.definition) return false;
            if (centerSprite != other.centerSprite) return false;
            if (colour != other.colour) return false;
            if (colourType != other.colourType) return false;
            if (!Arrays.equals(connections, other.connections)) return false;
            if (!Arrays.equals(sideSprites, other.sideSprites)) return false;

            return true;
        }

        @Override
        public String toString() {
            return "PipeBaseCutoutKey [center=" + centerSprite
                    + ", sides=" + Arrays.toString(sideSprites)
                    + ", connections=" + Arrays.toString(connections) + "]";
        }
    }

    public static final class PipeBaseTranslucentKey {
        public final DyeColor colour;
        public final float[] connections;

        private final int hashCode;

        public PipeBaseTranslucentKey(PipeModelKey key) {
            if (key.getColourType() == EnumPipeColourType.TRANSLUCENT) {
                this.colour = key.colour;
            } else {
                this.colour = null;
            }

            if (colour == null) {
                connections = null;
                hashCode = 0;
            } else {
                connections = key.connected;
                hashCode = Objects.hash(colour, Arrays.hashCode(connections));
            }
        }

        public boolean shouldRender() {
            return colour != null;
        }

        @Override
        public int hashCode() {
            return hashCode;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null) return false;
            if (!(obj instanceof PipeBaseTranslucentKey)) return false;

            PipeBaseTranslucentKey other = (PipeBaseTranslucentKey) obj;

            /*
             * If neither key has translucency, their other variables
             * are irrelevant and the keys are considered equal.
             */
            if (!shouldRender() && !other.shouldRender()) return true;
            if (!Arrays.equals(connections, other.connections)) return false;

            return colour == other.colour;
        }

        @Override
        public String toString() {
            return "PipeBaseTranslucentKey [colour=" + colour
                    + ", connections=" + Arrays.toString(connections) + "]";
        }
    }
}

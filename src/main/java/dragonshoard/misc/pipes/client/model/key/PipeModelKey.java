
package dragonshoard.misc.pipes.client.model.key;

import java.util.Arrays;
import java.util.Objects;

import net.minecraft.world.item.DyeColor;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.api.pipes.core.EnumPipeColourType;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeFaceTex;

@OnlyIn(Dist.CLIENT)
public final class PipeModelKey {

    public static final PipeModelKey DEFAULT_KEY;

    static {
        PipeFaceTex sprite = PipeFaceTex.get(0);
        PipeFaceTex[] sides = {
                sprite, sprite, sprite, sprite, sprite, sprite
        };
        float[] connected = {
                0, 0, 0, 0, 0, 0
        };

        DEFAULT_KEY = new PipeModelKey(
                null,
                sprite,
                sides,
                connected,
                null
        );
    }

    public final PipeDefinition definition;
    public final PipeFaceTex center;
    public final PipeFaceTex[] sides;
    public final float[] connected;
    public final DyeColor colour;

    private final int hash;

    public PipeModelKey(
            PipeDefinition definition,
            PipeFaceTex center,
            PipeFaceTex[] sides,
            float[] connected,
            DyeColor colour
    ) {
        this.definition = definition;
        this.center = center;
        this.sides = sides;
        this.connected = connected;
        this.colour = colour;

        this.hash = Arrays.hashCode(new int[] {
                Objects.hashCode(definition),
                Objects.hashCode(center),
                Arrays.hashCode(sides),
                Arrays.hashCode(connected),
                Objects.hashCode(colour)
        });
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }

        PipeModelKey other = (PipeModelKey) obj;

        return definition == other.definition
                && center == other.center
                && Arrays.equals(sides, other.sides)
                && Arrays.equals(connected, other.connected)
                && colour == other.colour;
    }

    @Override
    public int hashCode() {
        return hash;
    }

    public EnumPipeColourType getColourType() {
        if (definition != null) {
            return definition.getColourType();
        }

        return EnumPipeColourType.TRANSLUCENT;
    }
}

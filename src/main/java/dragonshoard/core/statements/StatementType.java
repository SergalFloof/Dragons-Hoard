
package dragonshoard.core.statements;

import javax.annotation.Nullable;

import dragonshoard.api.statements.IGuiSlot;
import dragonshoard.core.network.PacketBufferBC;
import net.minecraft.nbt.CompoundTag;

import java.io.IOException;

public abstract class StatementType<S extends IGuiSlot> {

    public final Class<S> clazz;
    public final S defaultStatement;

    public StatementType(Class<S> clazz, S defaultStatement) {
        this.clazz = clazz;
        this.defaultStatement = defaultStatement;
    }

    public abstract S readFromNbt(CompoundTag tag);

    public abstract CompoundTag writeToNbt(S statement);

    public abstract S readFromBuffer(PacketBufferBC buffer) throws IOException;

    public abstract void writeToBuffer(PacketBufferBC buffer, S statement);

    @Nullable
    public abstract S convertToType(Object value);
}

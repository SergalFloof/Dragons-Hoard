
package dragonshoard.core.statements;

import java.io.IOException;

import dragonshoard.api.core.InvalidInputDataException;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.StatementManager;
import dragonshoard.core.network.PacketBufferBC;
import net.minecraft.nbt.CompoundTag;

public class StatementTypeParam extends StatementType<IStatementParameter> {

    public static final StatementTypeParam INSTANCE = new StatementTypeParam();

    public StatementTypeParam() {
        super(IStatementParameter.class, null);
    }

    @Override
    public IStatementParameter convertToType(Object value) {
        return value instanceof IStatementParameter parameter
                ? parameter
                : null;
    }

    @Override
    public IStatementParameter readFromNbt(CompoundTag nbt) {
        String kind = nbt.getString("kind");
        StatementManager.IParameterReader reader =
                StatementManager.getParameterReader(kind);

        if (reader == null) {
            return null;
        }

        return reader.readFromNbt(nbt);
    }

    @Override
    public CompoundTag writeToNbt(IStatementParameter slot) {
        CompoundTag nbt = new CompoundTag();

        if (slot != null) {
            slot.writeToNbt(nbt);
            nbt.putString("kind", slot.getUniqueTag());
        }

        return nbt;
    }

    @Override
    public IStatementParameter readFromBuffer(PacketBufferBC buffer)
            throws IOException {
        if (!buffer.readBoolean()) {
            return null;
        }

        String tag = buffer.readUtf();
        StatementManager.IParamReaderBuf reader =
                StatementManager.paramsBuf.get(tag);

        if (reader == null) {
            throw new InvalidInputDataException(
                    "Unknown parameter type " + tag
            );
        }

        return reader.readFromBuf(buffer);
    }

    @Override
    public void writeToBuffer(
            PacketBufferBC buffer,
            IStatementParameter slot
    ) {
        if (slot == null) {
            buffer.writeBoolean(false);
        } else {
            buffer.writeBoolean(true);
            buffer.writeUtf(slot.getUniqueTag());
            slot.writeToBuf(buffer);
        }
    }
}

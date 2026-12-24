
package dragonshoard.core.statements;

import java.io.IOException;
import java.util.Arrays;

import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.util.data.IReference;
import net.minecraft.nbt.CompoundTag;

public class FullStatement<S extends IStatement> implements IReference<S> {

    public final StatementType<S> type;
    public final int maxParams;

    public boolean canInteract = true;

    private final IStatementChangeListener listener;
    private final IStatementParameter[] params;
    private final ParamRef[] paramRefs;

    private S statement;

    public FullStatement(
            StatementType<S> type,
            int maxParams,
            IStatementChangeListener listener
    ) {
        this.type = type;
        this.statement = type.defaultStatement;
        this.listener = listener;
        this.maxParams = maxParams;

        this.params = new IStatementParameter[maxParams];
        this.paramRefs = new ParamRef[maxParams];

        for (int i = 0; i < maxParams; i++) {
            paramRefs[i] = new ParamRef(this, i);
        }
    }

    public void readFromNbt(CompoundTag nbt) {
        statement = type.readFromNbt(nbt.getCompound("s"));

        if (statement == null) {
            Arrays.fill(params, null);
        } else {
            for (int p = 0; p < params.length; p++) {
                CompoundTag paramNbt = nbt.getCompound(Integer.toString(p));
                params[p] = StatementTypeParam.INSTANCE.readFromNbt(paramNbt);
            }
        }
    }

    public CompoundTag writeToNbt() {
        CompoundTag nbt = new CompoundTag();

        if (statement != null) {
            nbt.put("s", type.writeToNbt(statement));

            for (int p = 0; p < params.length; p++) {
                IStatementParameter param = params[p];

                if (param != null) {
                    nbt.put(
                            Integer.toString(p),
                            StatementTypeParam.INSTANCE.writeToNbt(param)
                    );
                }
            }
        }

        return nbt;
    }

    public void readFromBuffer(PacketBufferBC buffer) throws IOException {
        if (buffer.readBoolean()) {
            statement = type.readFromBuffer(buffer);

            for (int p = 0; p < params.length; p++) {
                params[p] = StatementTypeParam.INSTANCE.readFromBuffer(buffer);
            }
        } else {
            statement = type.defaultStatement;
            Arrays.fill(params, null);
        }
    }

    public void writeToBuffer(PacketBufferBC buffer) {
        if (statement == null) {
            buffer.writeBoolean(false);
        } else {
            buffer.writeBoolean(true);
            type.writeToBuffer(buffer, statement);

            for (IStatementParameter param : params) {
                StatementTypeParam.INSTANCE.writeToBuffer(buffer, param);
            }
        }
    }

    @Override
    public S get() {
        return statement;
    }

    @Override
    public void set(S to) {
        statement = to;

        if (statement == null) {
            Arrays.fill(params, null);
            return;
        }

        for (int i = 0; i < params.length; i++) {
            if (i >= statement.maxParameters()) {
                params[i] = null;
            } else {
                params[i] = statement.createParameter(params[i], i);
            }
        }
    }

    @Override
    public boolean canSet(S value) {
        return value == null || value.minParameters() <= params.length;
    }

    @Override
    public S convertToType(Object value) {
        IStatement converted = IReference.super.convertToType(value);

        if (value != null && converted == null) {
            return type.convertToType(value);
        }

        return type.clazz.cast(converted);
    }

    @Override
    public Class<S> getHeldType() {
        return type.clazz;
    }

    @FunctionalInterface
    public interface IStatementChangeListener {
        void onChange(FullStatement<?> statement, int paramIndex);
    }

    static class ParamRef implements IReference<IStatementParameter> {

        public final IReference<? extends IStatement> statementRef;
        public final IStatementParameter[] array;
        public final int index;

        public ParamRef(FullStatement<?> full, int index) {
            this.statementRef = full;
            this.array = full.params;
            this.index = index;
        }

        @Override
        public IStatementParameter get() {
            return array[index];
        }

        @Override
        public void set(IStatementParameter to) {
            array[index] = to;
        }

        @Override
        public boolean canSet(IStatementParameter value) {
            IStatement current = statementRef.get();

            if (current == null) {
                return false;
            }

            return current.createParameter(value, index) == value;
        }

        @Override
        public Class<IStatementParameter> getHeldType() {
            return IStatementParameter.class;
        }
    }

    public IReference<IStatementParameter> getParamRef(int index) {
        return paramRefs[index];
    }

    public IStatementParameter get(int index) {
        return getParamRef(index).get();
    }

    public void set(int index, IStatementParameter param) {
        getParamRef(index).set(param);
    }

    public void set(S statement, IStatementParameter[] parameters) {
        set(statement);

        for (int i = Math.min(getParamCount(), parameters.length) - 1; i >= 0; i--) {
            set(i, parameters[i]);
        }
    }

    public boolean canSet(int index, IStatementParameter param) {
        return getParamRef(index).canSet(param);
    }

    public int getParamCount() {
        return params.length;
    }

    public IStatementParameter[] getParameters() {
        return params;
    }

    public void postSetFromGui(int paramIndex) {
        if (listener != null) {
            listener.onChange(this, paramIndex);
        }
    }
}

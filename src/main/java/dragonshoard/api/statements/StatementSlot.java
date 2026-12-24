package dragonshoard.api.statements;

import java.util.Arrays;
import java.util.Objects;

import dragonshoard.api.core.EnumPipePart;

public class StatementSlot {

    public IStatement statement;
    public IStatementParameter[] parameters;
    public EnumPipePart part = EnumPipePart.CENTER;

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof StatementSlot other)) {
            return false;
        }

        if (other.statement != statement
                || parameters.length != other.parameters.length) {
            return false;
        }

        for (int i = 0; i < parameters.length; i++) {
            IStatementParameter first = parameters[i];
            IStatementParameter second = other.parameters[i];

            if (!Objects.equals(first, second)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(statement, Arrays.deepHashCode(parameters));
    }
}
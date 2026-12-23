package dragonshoard.api.statements;

public interface IStatement extends IGuiSlot {

    int maxParameters();

    int minParameters();

    IStatementParameter createParameter(int index);

    default IStatementParameter createParameter(IStatementParameter old, int index) {
        IStatementParameter replacement = createParameter(index);

        if (old == null || replacement == null) {
            return replacement;
        }

        if (old.getClass() == replacement.getClass()) {
            return old;
        }

        return replacement;
    }

    IStatement rotateLeft();

    IStatement[] getPossible();

    default boolean isPossibleOrdered() {
        return false;
    }
}
package dragonshoard.api.statements;

public final class StatementMouseClick {

    private final int button;
    private final boolean shift;

    public StatementMouseClick(int button, boolean shift) {
        this.button = button;
        this.shift = shift;
    }

    public boolean isShift() {
        return shift;
    }

    public int getButton() {
        return button;
    }
}
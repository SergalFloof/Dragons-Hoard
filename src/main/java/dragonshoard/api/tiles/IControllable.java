package dragonshoard.api.tiles;

import java.util.Locale;

public interface IControllable {

    Mode getControlMode();

    void setControlMode(Mode mode);

    enum Mode {
        ON,
        OFF,
        LOOP;

        public static final Mode[] VALUES = values();

        public final String lowerCaseName;

        Mode() {
            this.lowerCaseName = name().toLowerCase(Locale.ROOT);
        }
    }

    default boolean acceptsControlMode(Mode mode) {
        return mode != null;
    }
}
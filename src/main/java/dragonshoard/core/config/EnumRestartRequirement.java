
package dragonshoard.core.config;

public enum EnumRestartRequirement {

    NONE(false, false),
    WORLD(true, false),
    GAME(true, true);

    private final boolean restartWorld;
    private final boolean restartGame;

    EnumRestartRequirement(boolean restartWorld, boolean restartGame) {
        this.restartWorld = restartWorld;
        this.restartGame = restartGame;
    }

    public boolean requiresWorldRestart() {
        return restartWorld;
    }

    public boolean requiresGameRestart() {
        return restartGame;
    }

    public boolean hasBeenRestarted(EnumRestartRequirement requirement) {
        if (this.restartGame && !requirement.restartGame) {
            return false;
        }

        if (this.restartWorld && !requirement.restartWorld) {
            return false;
        }

        return true;
    }
}

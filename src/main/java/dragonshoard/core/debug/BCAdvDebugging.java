
package dragonshoard.core.debug;

public enum BCAdvDebugging {
    INSTANCE;

    public IAdvDebugTarget targetClient;
    private IAdvDebugTarget target;

    BCAdvDebugging() {
        this.target = null;
        this.targetClient = null;
    }

    public static boolean isBeingDebugged(IAdvDebugTarget target) {
        return INSTANCE.target == target;
    }

    public static void setCurrentDebugTarget(IAdvDebugTarget target) {
        if (INSTANCE.target != null) {
            INSTANCE.target.disableDebugging();
        }

        INSTANCE.target = target;
    }

    public static void setClientDebugTarget(IAdvDebugTarget target) {
        INSTANCE.targetClient = target;
    }

    public void onServerPostTick() {
        if (target == null) {
            return;
        }

        if (!target.doesExistInWorld()) {
            target.disableDebugging();
            target = null;
        } else {
            target.sendDebugState();
        }
    }
}

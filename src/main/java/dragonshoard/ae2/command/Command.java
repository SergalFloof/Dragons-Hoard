package dragonshoard.ae2.command;

/*
 * The original command system was part of the legacy DISK storage system.
 *
 * DISK storage is not active in Version 1, so the commands are intentionally
 * disabled. The original implementation can be restored when the generic
 * storage system is brought back.
 */
public final class Command {

    private Command() {
    }

    /*
     * Legacy commands:
     *
     * /ae2things recover <UUID>
     * /ae2things getuuid
     *
     * These depended on the old DISK storage implementation and are disabled
     * for Version 1.
     */
}
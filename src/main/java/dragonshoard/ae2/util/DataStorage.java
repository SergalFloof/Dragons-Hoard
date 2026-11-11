package dragonshoard.ae2.util;

/**
 * Legacy storage data container.
 *
 * The original implementation stored the contents of the old DISK system.
 * DISK storage is disabled in Version 1, but this class is kept as a
 * placeholder for the future storage-system rework.
 */
public class DataStorage {

    public static final DataStorage EMPTY = new DataStorage();

    public DataStorage() {
    }
}
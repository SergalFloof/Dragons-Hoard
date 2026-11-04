package dragonshoard.ae2.item;

/**
 * Item registrations for AE2 Things.
 *
 * The original implementation contained the legacy DISK storage items.
 * Those items are disabled for Version 1 and will be restored/reworked
 * when the storage system is brought back.
 */
public final class AETItems {

    private AETItems() {
    }

    /**
     * Legacy item initialization.
     *
     * Kept as a no-op for compatibility with code that may still call
     * AETItems.init() during the migration.
     */
    public static void init() {
        // Legacy DISK items are disabled in Version 1.
    }
}
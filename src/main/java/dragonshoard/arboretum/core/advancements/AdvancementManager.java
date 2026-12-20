package dragonshoard.arboretum.core.advancements;

import net.minecraft.advancements.CriteriaTriggers;

public class AdvancementManager {

    public static void registerTriggers() {
        CriteriaTriggers.register(SpeciesDiscoveredTrigger.INSTANCE);
    }
}
package dragonshoard.forestry.apiculture;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import com.mojang.datafixers.util.Pair;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;

import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Log;

public final class VillageCreationApiculture {

    private static final int HOUSE_WEIGHT = 20;

    // Temporary Plains test: add one low-weight Apiarist House entry while
    // preserving the vanilla pool so failed placements cannot suppress houses.
    private static final boolean TEST_PLAINS_APIARIST_HOUSE = true;

    private final Set<StructureTemplatePool> modifiedPools =
            Collections.newSetFromMap(new WeakHashMap<>());

    @SubscribeEvent
    public void onTagsUpdated(TagsUpdatedEvent event) {
        Log.info("[Apiarist Village] TagsUpdatedEvent fired. Cause: {}",
                event.getUpdateCause());

        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
            return;
        }

        Log.info("[Apiarist Village] Handling server data load; looking up template pool registry.");

        Registry<StructureTemplatePool> pools =
                event.getRegistryAccess().registryOrThrow(Registries.TEMPLATE_POOL);

        Log.info("[Apiarist Village] Template pool registry contains Plains houses pool: {}",
                pools.containsKey(new ResourceLocation("minecraft", "village/plains/houses")));

        addHouse(pools, "plains", TEST_PLAINS_APIARIST_HOUSE ? HOUSE_WEIGHT : 0);
        addHouse(pools, "desert", 0);
        addHouse(pools, "savanna", 0);
        addHouse(pools, "taiga", 0);
        addHouse(pools, "snowy", 0);
    }

    private void addHouse(
            Registry<StructureTemplatePool> pools,
            String villageType,
            int weight
    ) {
        if (weight <= 0) {
            return;
        }

        ResourceLocation poolId = new ResourceLocation(
                "minecraft",
                "village/" + villageType + "/houses"
        );

        StructureTemplatePool pool = pools.get(poolId);
        if (pool == null) {
            Log.error("[Apiarist Village] Could not find village pool: {}", poolId);
            return;
        }

        if (!modifiedPools.add(pool)) {
            Log.info("[Apiarist Village] Pool {} was already modified; skipping duplicate injection.", poolId);
            return;
        }

        ResourceLocation structureId = new ResourceLocation(
                Constants.MOD_ID,
                "village/" + villageType + "/houses/apiarist_house"
        );

        StructurePoolElement house = SinglePoolElement
                .single(structureId.toString())
                .apply(StructureTemplatePool.Projection.RIGID);

        if (!(pool.rawTemplates instanceof ArrayList<?>)) {
            pool.rawTemplates = new ArrayList<>(pool.rawTemplates);
        }

        int rawEntriesBefore = pool.rawTemplates.size();
        int expandedEntriesBefore = pool.templates.size();

        // Keep the vanilla entries intact. A failed custom jigsaw placement
        // must never leave a village with an empty houses pool.
        pool.rawTemplates.add(Pair.of(house, weight));
        for (int i = 0; i < weight; i++) {
            pool.templates.add(house);
        }

        Log.info(
                "[Apiarist Village] Added {} to {} with weight {}. Raw entries: {} -> {}; expanded entries: {} -> {}.",
                structureId,
                poolId,
                weight,
                rawEntriesBefore,
                pool.rawTemplates.size(),
                expandedEntriesBefore,
                pool.templates.size()
        );
    }

}

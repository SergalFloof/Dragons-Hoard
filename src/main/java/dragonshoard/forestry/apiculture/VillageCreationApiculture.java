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
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.core.config.Constants;

public final class VillageCreationApiculture {

    private static final int HOUSE_WEIGHT = 1000;

    // Temporary world-generation test: every Plains village house-pool pick
    // must select the Apiarist House. Set to false to restore weighted mixing.
    private static final boolean FORCE_PLAINS_APIARIST_HOUSE = true;

    private final Set<StructureTemplatePool> modifiedPools =
            Collections.newSetFromMap(new WeakHashMap<>());

    @SubscribeEvent
    public void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
            return;
        }

        Registry<StructureTemplatePool> pools =
                event.getRegistryAccess().registryOrThrow(Registries.TEMPLATE_POOL);

        addHouse(pools, "plains", FORCE_PLAINS_APIARIST_HOUSE);
        addHouse(pools, "desert", false);
        addHouse(pools, "savanna", false);
        addHouse(pools, "taiga", false);
        addHouse(pools, "snowy", false);
    }

    private void addHouse(
            Registry<StructureTemplatePool> pools,
            String villageType,
            boolean exclusive
    ) {
        ResourceLocation poolId = new ResourceLocation(
                "minecraft",
                "village/" + villageType + "/houses"
        );

        StructureTemplatePool pool = pools.get(poolId);
        if (pool == null || !modifiedPools.add(pool)) {
            return;
        }

        ResourceLocation structureId = new ResourceLocation(
                Constants.MOD_ID,
                "village/" + villageType + "/houses/apiarist_house"
        );

        StructurePoolElement house = SinglePoolElement
                .single(structureId.toString())
                .apply(StructureTemplatePool.Projection.RIGID);

        if (exclusive) {
            // Remove the vanilla house entries as well as their expanded
            // weighted list. This makes every Plains house-pool selection
            // use the Apiarist House during the generation test.
            pool.rawTemplates = new ArrayList<>();
            pool.rawTemplates.add(Pair.of(house, 1));
            pool.templates.clear();
            pool.templates.add(house);
            return;
        }

        if (!(pool.rawTemplates instanceof ArrayList<?>)) {
            pool.rawTemplates = new ArrayList<>(pool.rawTemplates);
        }

        pool.rawTemplates.add(Pair.of(house, HOUSE_WEIGHT));
        for (int i = 0; i < HOUSE_WEIGHT; i++) {
            pool.templates.add(house);
        }
    }
}

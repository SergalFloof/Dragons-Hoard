
package dragonshoard.binnie.extratrees.village;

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

import dragonshoard.binnie.extratrees.config.ConfigurationMain;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Log;

public final class VillageCreationExtraTrees {

    private static final int HOPE_FIELD_WEIGHT = 3;

    private final Set<StructureTemplatePool> modifiedPools =
            Collections.newSetFromMap(new WeakHashMap<>());

    @SubscribeEvent
    public void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause()
                != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
            return;
        }

        if (!ConfigurationMain.hopeField) {
            return;
        }

        Registry<StructureTemplatePool> pools =
                event.getRegistryAccess()
                        .registryOrThrow(Registries.TEMPLATE_POOL);

        addHopeField(pools, "plains");
        addHopeField(pools, "desert");
        addHopeField(pools, "savanna");
        addHopeField(pools, "taiga");
        addHopeField(pools, "snowy");
    }

    private void addHopeField(
            Registry<StructureTemplatePool> pools,
            String villageType
    ) {
        ResourceLocation poolId = new ResourceLocation(
                "minecraft",
                "village/" + villageType + "/houses"
        );

        StructureTemplatePool pool = pools.get(poolId);

        if (pool == null) {
            Log.error(
                    "[Extra Trees] Could not find village pool: {}",
                    poolId
            );
            return;
        }

        if (!modifiedPools.add(pool)) {
            return;
        }

        ResourceLocation structureId = new ResourceLocation(
                Constants.EXTRA_TREES_MOD_ID,
                "village/hope_field"
        );

        StructurePoolElement hopeField = SinglePoolElement
                .single(structureId.toString())
                .apply(StructureTemplatePool.Projection.RIGID);

        if (!(pool.rawTemplates instanceof ArrayList<?>)) {
            pool.rawTemplates = new ArrayList<>(pool.rawTemplates);
        }

        pool.rawTemplates.add(
                Pair.of(hopeField, HOPE_FIELD_WEIGHT)
        );

        for (int i = 0; i < HOPE_FIELD_WEIGHT; i++) {
            pool.templates.add(hopeField);
        }

        Log.info(
                "[Extra Trees] Added Hope Field to {} with weight {}.",
                poolId,
                HOPE_FIELD_WEIGHT
        );
    }
}

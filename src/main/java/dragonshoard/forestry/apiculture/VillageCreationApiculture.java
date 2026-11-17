package dragonshoard.forestry.apiculture;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import com.mojang.datafixers.util.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.Vec3i;

import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.registration.VillagerRegistration;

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

        // The Apiarist is spawned by the pool element after its structure has
        // been placed. This avoids hand-editing the binary structure template.
        if ("plains".equals(villageType)) {
            house = new ApiaristHousePoolElement(house);
        }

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

    /**
     * Wraps the regular structure element and creates one level-one Apiarist
     * inside the completed house. The chunk clipping box ensures the spawn
     * happens only during the chunk pass containing the house centre.
     */
    private static final class ApiaristHousePoolElement
            extends StructurePoolElement {

        private final StructurePoolElement delegate;

        private ApiaristHousePoolElement(StructurePoolElement delegate) {
            super(delegate.getProjection());
            this.delegate = delegate;
        }

        @Override
        public Vec3i getSize(
                StructureTemplateManager manager,
                Rotation rotation
        ) {
            return delegate.getSize(manager, rotation);
        }

        @Override
        public List<StructureTemplate.StructureBlockInfo> getShuffledJigsawBlocks(
                StructureTemplateManager manager,
                BlockPos pos,
                Rotation rotation,
                RandomSource random
        ) {
            return delegate.getShuffledJigsawBlocks(
                    manager, pos, rotation, random
            );
        }

        @Override
        public BoundingBox getBoundingBox(
                StructureTemplateManager manager,
                BlockPos pos,
                Rotation rotation
        ) {
            return delegate.getBoundingBox(manager, pos, rotation);
        }

        @Override
        public StructurePoolElementType<?> getType() {
            return delegate.getType();
        }

        @Override
        public int getGroundLevelDelta() {
            return delegate.getGroundLevelDelta();
        }

        @Override
        public boolean place(
                StructureTemplateManager templateManager,
                WorldGenLevel level,
                StructureManager structureManager,
                ChunkGenerator chunkGenerator,
                BlockPos pos,
                BlockPos pivot,
                Rotation rotation,
                BoundingBox chunkBounds,
                RandomSource random,
                boolean keepJigsaws
        ) {
            boolean placed = delegate.place(
                    templateManager,
                    level,
                    structureManager,
                    chunkGenerator,
                    pos,
                    pivot,
                    rotation,
                    chunkBounds,
                    random,
                    keepJigsaws
            );

            if (!placed) {
                return false;
            }

            BoundingBox houseBounds =
                    delegate.getBoundingBox(templateManager, pos, rotation);

            BlockPos centre = new BlockPos(
                    (houseBounds.minX() + houseBounds.maxX()) / 2,
                    houseBounds.minY() + 1,
                    (houseBounds.minZ() + houseBounds.maxZ()) / 2
            );

            if (chunkBounds.isInside(centre)) {
                spawnApiarist(level, houseBounds, centre);
            }

            return true;
        }

        private static void spawnApiarist(
                WorldGenLevel level,
                BoundingBox houseBounds,
                BlockPos centre
        ) {
            ServerLevel serverLevel = level.getLevel();
            Villager villager = EntityType.VILLAGER.create(serverLevel);

            if (villager == null) {
                return;
            }

            villager.setVillagerData(new VillagerData(
                    VillagerType.PLAINS,
                    VillagerRegistration.APIARIST.get(),
                    1
            ));
            villager.setPersistenceRequired();

            // Search a small area around the room centre for a clear floor
            // position, rather than risking a villager inside a wall or prop.
            for (int y = 0; y <= 2; y++) {
                for (int radius = 0; radius <= 2; radius++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        for (int dz = -radius; dz <= radius; dz++) {
                            if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                                continue;
                            }

                            BlockPos spawnPos = centre.offset(dx, y, dz);
                            BlockPos below = spawnPos.below();

                            if (!houseBounds.isInside(spawnPos)
                                    || !level.getBlockState(spawnPos).isAir()
                                    || !level.getBlockState(spawnPos.above()).isAir()
                                    || !level.getBlockState(below)
                                            .isSolidRender(level, below)) {
                                continue;
                            }

                            villager.moveTo(
                                    spawnPos.getX() + 0.5D,
                                    spawnPos.getY(),
                                    spawnPos.getZ() + 0.5D,
                                    level.getRandom().nextFloat() * 360.0F,
                                    0.0F
                            );

                            if (level.addFreshEntity(villager)) {
                                Log.info(
                                        "[Apiarist Village] Spawned level-one Apiarist at {}.",
                                        spawnPos
                                );
                            }
                            return;
                        }
                    }
                }
            }

            Log.warn(
                    "[Apiarist Village] Could not find a clear floor position for the house Apiarist near {}.",
                    centre
            );
        }
    }
}

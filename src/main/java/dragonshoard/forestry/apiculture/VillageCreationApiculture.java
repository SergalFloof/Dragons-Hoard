
package dragonshoard.forestry.apiculture;

import java.lang.reflect.Field;
import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import dragonshoard.forestry.core.config.Constants;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VillageCreationApiculture {

    private static final ResourceLocation APIARIST_HOUSE =
            new ResourceLocation(
                    Constants.MOD_ID,
                    "village/apiarist_house");

    private static final int HOUSE_WEIGHT = 2;

    private VillageCreationApiculture() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();

        addHouse(server, "plains");
        addHouse(server, "desert");
        addHouse(server, "savanna");
        addHouse(server, "taiga");
        addHouse(server, "snowy");
    }

    private static void addHouse(
            MinecraftServer server,
            String villageType) {

        ResourceLocation poolId = new ResourceLocation(
                "minecraft",
                "village/" + villageType + "/houses");

        Registry<StructureTemplatePool> pools =
                server.registryAccess().registryOrThrow(
                        Registries.TEMPLATE_POOL);

        StructureTemplatePool pool = pools.get(poolId);

        if (pool == null) {
            return;
        }

        StructurePoolElement house =
                StructurePoolElement.single(APIARIST_HOUSE.toString())
                        .apply(StructureTemplatePool.Projection.RIGID);

        try {
            List<StructurePoolElement> templates =
                    getTemplates(pool);

            for (int i = 0; i < HOUSE_WEIGHT; i++) {
                templates.add(house);
            }

        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Unable to add the apiarist house to village pool "
                            + poolId,
                    exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<StructurePoolElement> getTemplates(
            StructureTemplatePool pool)
            throws ReflectiveOperationException {

        Field field =
                StructureTemplatePool.class.getDeclaredField("templates");

        field.setAccessible(true);

        return (List<StructurePoolElement>) field.get(pool);
    }
}

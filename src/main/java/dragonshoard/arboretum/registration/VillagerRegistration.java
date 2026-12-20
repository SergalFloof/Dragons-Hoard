package dragonshoard.arboretum.registration;

import com.google.common.collect.ImmutableSet;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class VillagerRegistration {

    private static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(
                    ForgeRegistries.POI_TYPES,
                    Constants.MOD_ID
            );

    private static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(
                    ForgeRegistries.VILLAGER_PROFESSIONS,
                    Constants.MOD_ID
            );

    public static final RegistryObject<PoiType> APIARIST_POI =
            POI_TYPES.register(
                    "apiarist",
                    () -> new PoiType(
                            ImmutableSet.<BlockState>builder()
                                    .addAll(
                                            BlockRegistration.BEE_HOUSE.get()
                                                    .getStateDefinition()
                                                    .getPossibleStates()
                                    )
                                    .addAll(
                                            BlockRegistration.BEE_COMBS_0.get()
                                                    .getStateDefinition()
                                                    .getPossibleStates()
                                    )
                                    .build(),
                            1,
                            1
                    )
            );

    public static final RegistryObject<VillagerProfession> APIARIST =
            PROFESSIONS.register(
                    "apiarist",
                    () -> new VillagerProfession(
                            "apiarist",
                            poi -> poi.value() == APIARIST_POI.get(),
                            poi -> poi.value() == APIARIST_POI.get(),
                            ImmutableSet.<Item>of(),
                            ImmutableSet.<Block>of(),
                            SoundEvents.VILLAGER_WORK_FARMER
                    )
            );

    private VillagerRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        POI_TYPES.register(modEventBus);
        PROFESSIONS.register(modEventBus);
    }
}

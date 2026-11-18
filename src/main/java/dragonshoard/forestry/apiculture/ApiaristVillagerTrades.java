package dragonshoard.forestry.apiculture;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import dragonshoard.DragonsHoard;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;
import dragonshoard.forestry.core.utils.VillagerTradeLists;
import dragonshoard.forestry.core.utils.VillagerTradeLists.PriceInfo;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.registration.VillagerRegistration;

/**
 * Registers the original Forestry Apiarist trade progression.
 */
@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class ApiaristVillagerTrades {

    private ApiaristVillagerTrades() {
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerRegistration.APIARIST.get()) {
            return;
        }

        ItemStack wildcardPrincess =
                new ItemStack(ItemRegistration.BEE_PRINCESS_GE.get());
        ItemStack wildcardDrone =
                new ItemStack(ItemRegistration.BEE_DRONE_GE.get());
        ItemStack apiary =
                new ItemStack(BlockRegistration.APIARY.get());
        ItemStack provenFrames =
                new ItemStack(ItemRegistration.FRAME_PROVEN.get());
        ItemStack monasticDrone =
                BeeDefinition.MONASTIC.getMemberStack(EnumBeeType.DRONE);
        ItemStack endDrone =
                BeeDefinition.ENDED.getMemberStack(EnumBeeType.DRONE);
        ItemStack propolis =
                new ItemStack(ItemRegistration.PROPOLIS.get());

        // Level 1: basic crops for random combs.
        addTrades(event, 1,
                new VillagerApiaristTrades.GiveRandomCombsForItems(
                        ItemRegistration.BEE_COMBS.get(),
                        new ItemStack(Items.WHEAT),
                        new PriceInfo(8, 12),
                        new PriceInfo(2, 4)
                ),
                new VillagerApiaristTrades.GiveRandomCombsForItems(
                        ItemRegistration.BEE_COMBS.get(),
                        new ItemStack(Items.CARROT),
                        new PriceInfo(8, 12),
                        new PriceInfo(2, 4)
                ),
                new VillagerApiaristTrades.GiveRandomCombsForItems(
                        ItemRegistration.BEE_COMBS.get(),
                        new ItemStack(Items.POTATO),
                        new PriceInfo(8, 12),
                        new PriceInfo(2, 4)
                )
        );

        // Level 2: useful beekeeping equipment and basic drones.
        addTrades(event, 2,
                new VillagerTradeLists.GiveItemForEmeralds(
                        new PriceInfo(1, 4),
                        new ItemStack(ItemRegistration.SMOKER.get()),
                        null
                ),
                new VillagerTradeLists.GiveItemForLogsAndEmeralds(
                        apiary,
                        new PriceInfo(1, 1),
                        new PriceInfo(16, 32),
                        new PriceInfo(1, 2)
                ),
                new VillagerApiaristTrades.GiveRandomHiveDroneForItems(
                        propolis,
                        null,
                        wildcardDrone,
                        new PriceInfo(2, 4)
                )
        );

        // Level 3: princesses and proven frames.
        addTrades(event, 3,
                new VillagerTradeLists.GiveEmeraldForItems(
                        wildcardPrincess,
                        null
                ),
                new VillagerTradeLists.GiveItemForEmeralds(
                        new PriceInfo(1, 2),
                        provenFrames,
                        new PriceInfo(1, 6)
                )
        );

        // Level 4: specialist drones for a princess and additional materials.
        addTrades(event, 4,
                new VillagerTradeLists.GiveItemForItemAndEmerald(
                        wildcardPrincess,
                        null,
                        new PriceInfo(10, 64),
                        monasticDrone,
                        null
                ),
                new VillagerTradeLists.GiveItemForTwoItems(
                        wildcardPrincess,
                        null,
                        new ItemStack(Items.ENDER_EYE),
                        new PriceInfo(12, 16),
                        endDrone,
                        null
                )
        );
    }

    private static void addTrades(
            VillagerTradesEvent event,
            int level,
            ItemListing... listings
    ) {
        event.getTrades()
                .computeIfAbsent(level, ignored -> new ArrayList<>())
                .addAll(List.of(listings));
    }
}

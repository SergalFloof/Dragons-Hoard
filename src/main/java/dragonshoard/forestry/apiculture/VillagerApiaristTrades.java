
package dragonshoard.forestry.apiculture;

import javax.annotation.Nullable;

import java.util.Random;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.util.RandomSource;

import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;
import dragonshoard.forestry.apiculture.items.ItemHoneyComb;
import dragonshoard.forestry.core.utils.VillagerTradeLists.PriceInfo;

public class VillagerApiaristTrades {

    public static class GiveRandomCombsForItems implements ItemListing {

        public final ItemHoneyComb honeyComb;
        public final ItemStack itemToBuy;

        @Nullable
        public final PriceInfo buyInfo;

        @Nullable
        public final PriceInfo priceInfo;

        public GiveRandomCombsForItems(
                ItemHoneyComb honeyComb,
                ItemStack stack,
                @Nullable PriceInfo buyInfo,
                @Nullable PriceInfo priceInfo
        ) {
            this.honeyComb = honeyComb;
            this.itemToBuy = stack;
            this.buyInfo = buyInfo;
            this.priceInfo = priceInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int sellAmount = priceInfo != null
                    ? priceInfo.getPrice(random)
                    : 1;

            int buyAmount = buyInfo != null
                    ? buyInfo.getPrice(random)
                    : 1;

            ItemStack itemToBuy = this.itemToBuy.copy();
            itemToBuy.setCount(buyAmount);

            // ItemHoneyComb currently accepts java.util.Random.
            ItemStack randomComb = honeyComb.getRandomComb(
                    sellAmount,
                    new Random(random.nextLong()),
                    false
            );

            if (randomComb.isEmpty()) {
                return null;
            }

            return new MerchantOffer(
                    itemToBuy,
                    randomComb,
                    7,
                    1,
                    0.05F
            );
        }
    }

    public static class GiveRandomHiveDroneForItems implements ItemListing {

        public final ItemStack buyingItemStack;

        @Nullable
        public final PriceInfo buyingPriceInfo;

        public final ItemStack buyingItemStackTwo;

        @Nullable
        public final PriceInfo buyingPriceItemTwoInfo;

        public GiveRandomHiveDroneForItems(
                ItemStack buyingItemStack,
                @Nullable PriceInfo buyingPriceInfo,
                ItemStack buyingItemStackTwo,
                @Nullable PriceInfo buyingPriceItemTwoInfo
        ) {
            this.buyingItemStack = buyingItemStack;
            this.buyingPriceInfo = buyingPriceInfo;
            this.buyingItemStackTwo = buyingItemStackTwo;
            this.buyingPriceItemTwoInfo = buyingPriceItemTwoInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int buyAmount = buyingPriceInfo != null
                    ? buyingPriceInfo.getPrice(random)
                    : 1;

            int buyTwoAmount = buyingPriceItemTwoInfo != null
                    ? buyingPriceItemTwoInfo.getPrice(random)
                    : 1;

            BeeDefinition[] forestryMundane = {
                    BeeDefinition.FOREST,
                    BeeDefinition.MEADOWS,
                    BeeDefinition.MODEST,
                    BeeDefinition.WINTRY,
                    BeeDefinition.TROPICAL,
                    BeeDefinition.MARSHY
            };

            ItemStack randomHiveDrone = forestryMundane[
                    random.nextInt(forestryMundane.length)
            ].getMemberStack(EnumBeeType.DRONE);

            ItemStack buyItemStack = buyingItemStack.copy();
            buyItemStack.setCount(buyAmount);

            ItemStack buyItemStackTwo = buyingItemStackTwo.copy();
            buyItemStackTwo.setCount(buyTwoAmount);

            return new MerchantOffer(
                    buyItemStack,
                    buyItemStackTwo,
                    randomHiveDrone,
                    7,
                    1,
                    0.05F
            );
        }
    }
}

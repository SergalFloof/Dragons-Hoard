
package dragonshoard.forestry.core.utils;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;

public class VillagerTradeLists {

    /**
     * Replacement for the old EntityVillager.PriceInfo.
     * Generates a random price between the minimum and maximum, inclusive.
     */
    public static class PriceInfo {
        private final int minimum;
        private final int maximum;

        public PriceInfo(int minimum, int maximum) {
            if (minimum > maximum) {
                throw new IllegalArgumentException(
                    "Minimum price cannot exceed maximum price"
                );
            }

            this.minimum = minimum;
            this.maximum = maximum;
        }

        public int getPrice(RandomSource random) {
            return minimum + random.nextInt(maximum - minimum + 1);
        }

        public int getPrice(Random random) {
            return minimum + random.nextInt(maximum - minimum + 1);
        }
    }

    /**
     * Offers an item and emeralds in exchange for another item.
     */
    public static class GiveItemForItemAndEmerald implements ItemListing {

        public final ItemStack buyingItemStack;
        public final ItemStack sellingItemstack;

        @Nullable
        public final PriceInfo buyingPriceInfo;

        @Nullable
        public final PriceInfo emeraldPriceInfo;

        @Nullable
        public final PriceInfo sellingPriceInfo;

        public GiveItemForItemAndEmerald(
                ItemStack buyingItemStack,
                @Nullable PriceInfo buyingPriceInfo,
                @Nullable PriceInfo emeraldPriceInfo,
                ItemStack sellingItemstack,
                @Nullable PriceInfo sellingPriceInfo) {

            this.buyingItemStack = buyingItemStack;
            this.buyingPriceInfo = buyingPriceInfo;
            this.emeraldPriceInfo = emeraldPriceInfo;
            this.sellingItemstack = sellingItemstack;
            this.sellingPriceInfo = sellingPriceInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int buyAmount = buyingPriceInfo != null
                    ? buyingPriceInfo.getPrice(random) : 1;
            int emeraldAmount = emeraldPriceInfo != null
                    ? emeraldPriceInfo.getPrice(random) : 1;
            int sellAmount = sellingPriceInfo != null
                    ? sellingPriceInfo.getPrice(random) : 1;

            ItemStack buyItemStack = buyingItemStack.copy();
            buyItemStack.setCount(buyAmount);

            ItemStack emeraldStack = new ItemStack(
                    Items.EMERALD, emeraldAmount);

            ItemStack sellItemStack = sellingItemstack.copy();
            sellItemStack.setCount(sellAmount);

            return new MerchantOffer(
                    buyItemStack,
                    emeraldStack,
                    sellItemStack,
                    7, 1, 0.05F
            );
        }
    }

    /**
     * Offers emeralds in exchange for an item.
     */
    public static class GiveEmeraldForItems implements ItemListing {

        public final ItemStack buyingItem;

        @Nullable
        public final PriceInfo price;

        public GiveEmeraldForItems(
                ItemStack itemIn,
                @Nullable PriceInfo priceIn) {
            this.buyingItem = itemIn;
            this.price = priceIn;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int buyAmount = price != null
                    ? price.getPrice(random) : 1;

            ItemStack itemToBuy = buyingItem.copy();
            itemToBuy.setCount(buyAmount);

            return new MerchantOffer(
                    itemToBuy,
                    new ItemStack(Items.EMERALD),
                    7, 1, 0.05F
            );
        }
    }

    /**
     * Offers an item in exchange for emeralds.
     */
    public static class GiveItemForEmeralds implements ItemListing {

        public final ItemStack itemToSell;

        @Nullable
        public final PriceInfo emeraldPriceInfo;

        @Nullable
        public final PriceInfo sellInfo;

        public GiveItemForEmeralds(
                @Nullable PriceInfo emeraldPriceInfo,
                ItemStack itemToSell,
                @Nullable PriceInfo sellInfo) {

            this.emeraldPriceInfo = emeraldPriceInfo;
            this.itemToSell = itemToSell;
            this.sellInfo = sellInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int sellAmount = sellInfo != null
                    ? sellInfo.getPrice(random) : 1;
            int emeraldAmount = emeraldPriceInfo != null
                    ? emeraldPriceInfo.getPrice(random) : 1;

            ItemStack sellStack = itemToSell.copy();
            sellStack.setCount(sellAmount);

            ItemStack emeralds = new ItemStack(
                    Items.EMERALD, emeraldAmount);

            return new MerchantOffer(
                    emeralds,
                    sellStack,
                    7, 1, 0.05F
            );
        }
    }

    /**
     * Offers an item in exchange for logs and emeralds.
     */
    public static class GiveItemForLogsAndEmeralds implements ItemListing {

        public final ItemStack itemToSell;
        public final PriceInfo itemInfo;
        public final PriceInfo logsInfo;
        public final PriceInfo emeraldsInfo;

        public GiveItemForLogsAndEmeralds(
                ItemStack itemToSell,
                PriceInfo itemInfo,
                PriceInfo logsInfo,
                PriceInfo emeraldsInfo) {

            this.itemToSell = itemToSell;
            this.itemInfo = itemInfo;
            this.logsInfo = logsInfo;
            this.emeraldsInfo = emeraldsInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int itemAmount = itemInfo.getPrice(random);
            int emeraldsAmount = emeraldsInfo.getPrice(random);
            int logsAmount = logsInfo.getPrice(random);

            ItemStack itemStack = itemToSell.copy();
            itemStack.setCount(itemAmount);

            Block[] logBlocks = {
                Blocks.OAK_LOG,
                Blocks.SPRUCE_LOG,
                Blocks.BIRCH_LOG,
                Blocks.JUNGLE_LOG,
                Blocks.ACACIA_LOG,
                Blocks.DARK_OAK_LOG
            };

            Block log = logBlocks[random.nextInt(logBlocks.length)];
            ItemStack randomLog = new ItemStack(log, logsAmount);
            ItemStack emeralds = new ItemStack(
                    Items.EMERALD, emeraldsAmount);

            return new MerchantOffer(
                    randomLog,
                    emeralds,
                    itemStack,
                    7, 1, 0.05F
            );
        }
    }

    /**
     * Offers an item in exchange for two different items.
     */
    public static class GiveItemForTwoItems implements ItemListing {

        public final ItemStack buyingItemStack;

        @Nullable
        public final PriceInfo buyingPriceInfo;

        public final ItemStack buyingItemStackTwo;

        @Nullable
        public final PriceInfo buyingPriceItemTwoInfo;

        public final ItemStack sellingItemstack;

        @Nullable
        public final PriceInfo sellingPriceInfo;

        public GiveItemForTwoItems(
                ItemStack buyingItemStack,
                @Nullable PriceInfo buyingPriceInfo,
                ItemStack buyingItemStackTwo,
                @Nullable PriceInfo buyingPriceItemTwoInfo,
                ItemStack sellingItemstack,
                @Nullable PriceInfo sellingPriceInfo) {

            this.buyingItemStack = buyingItemStack;
            this.buyingPriceInfo = buyingPriceInfo;
            this.buyingItemStackTwo = buyingItemStackTwo;
            this.buyingPriceItemTwoInfo = buyingPriceItemTwoInfo;
            this.sellingItemstack = sellingItemstack;
            this.sellingPriceInfo = sellingPriceInfo;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int buyAmount = buyingPriceInfo != null
                    ? buyingPriceInfo.getPrice(random) : 1;
            int buyTwoAmount = buyingPriceItemTwoInfo != null
                    ? buyingPriceItemTwoInfo.getPrice(random) : 1;
            int sellAmount = sellingPriceInfo != null
                    ? sellingPriceInfo.getPrice(random) : 1;

            ItemStack buyItemStack = buyingItemStack.copy();
            buyItemStack.setCount(buyAmount);

            ItemStack buyItemStackTwo = buyingItemStackTwo.copy();
            buyItemStackTwo.setCount(buyTwoAmount);

            ItemStack sellItemStack = sellingItemstack.copy();
            sellItemStack.setCount(sellAmount);

            return new MerchantOffer(
                    buyItemStack,
                    buyItemStackTwo,
                    sellItemStack,
                    7, 1, 0.05F
            );
        }
    }
}

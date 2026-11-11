package dragonshoard.forestry.apiculture.items;

import javax.annotation.Nullable;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.apiculture.gui.ContainerHabitatLocator;
import dragonshoard.forestry.apiculture.gui.GuiHabitatLocator;
import dragonshoard.forestry.apiculture.inventory.ItemInventoryHabitatLocator;
import dragonshoard.forestry.core.gui.IGuiHandlerItem;
import dragonshoard.forestry.core.items.ItemWithGui;
import dragonshoard.forestry.core.utils.Translator;

public class ItemHabitatLocator extends ItemWithGui {

    private final HabitatLocatorLogic locatorLogic;

    public ItemHabitatLocator() {
        super();
        this.locatorLogic = new HabitatLocatorLogic();
    }

    public HabitatLocatorLogic getLocatorLogic() {
        return locatorLogic;
    }

    @Override
    public void inventoryTick(
            ItemStack stack,
            Level level,
            Entity entity,
            int slot,
            boolean selected
    ) {
        super.inventoryTick(stack, level, entity, slot, selected);

        if (!level.isClientSide) {
            locatorLogic.onUpdate(level, entity);
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        if (level == null || player == null || player.level() != level) {
            return;
        }

        Biome currentBiome = level.getBiome(player.blockPosition()).value();

        EnumTemperature temperature =
                EnumTemperature.getFromBiome(
                        currentBiome,
                        player.blockPosition()
                );

        EnumHumidity humidity =
                EnumHumidity.getFromValue(currentBiome.getModifiedClimateSettings().downfall());

        ResourceLocation biomeId = ForgeRegistries.BIOMES.getKey(currentBiome);

        String biomeName = biomeId != null
                ? Component.translatable(biomeId.toLanguageKey("biome")).getString()
                : currentBiome.toString();

        tooltip.add(Component.literal(
                Translator.translateToLocal("for.gui.currentBiome")
                        + ": "
                        + biomeName
        ));

        tooltip.add(Component.literal(
                Translator.translateToLocal("for.gui.temperature")
                        + ": "
                        + AlleleManager.climateHelper.toDisplay(temperature)
        ));

        tooltip.add(Component.literal(
                Translator.translateToLocal("for.gui.humidity")
                        + ": "
                        + AlleleManager.climateHelper.toDisplay(humidity)
        ));
    }

    @Override
    @Nullable
    public net.minecraft.client.gui.screens.Screen getGui(
            Player player,
            ItemStack heldItem,
            int data
    ) {
        ItemInventoryHabitatLocator inventory =
                new ItemInventoryHabitatLocator(player, heldItem);

        ContainerHabitatLocator menu =
                new ContainerHabitatLocator(player, inventory);

        return new GuiHabitatLocator(
                menu,
                player.getInventory(),
                heldItem.getHoverName(),
                inventory
        );
    }

    @Override
    @Nullable
    public net.minecraft.world.inventory.AbstractContainerMenu getContainer(
            Player player,
            ItemStack heldItem,
            int data
    ) {
        return new ContainerHabitatLocator(
                player,
                new ItemInventoryHabitatLocator(player, heldItem)
        );
    }
}
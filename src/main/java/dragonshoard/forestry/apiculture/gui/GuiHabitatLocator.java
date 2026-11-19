package dragonshoard.forestry.apiculture.gui;

import com.google.common.collect.LinkedListMultimap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.apiculture.inventory.ItemInventoryHabitatLocator;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestry;
import dragonshoard.forestry.core.render.ColourProperties;
import dragonshoard.forestry.core.utils.Translator;

public class GuiHabitatLocator extends GuiForestry<ContainerHabitatLocator> {

    private static final LinkedListMultimap<String, TagKey<Biome>> habitats =
            LinkedListMultimap.create();

    static {
        habitats.putAll("Ocean", Arrays.asList(
                BiomeTags.IS_OCEAN,
                BiomeTags.IS_BEACH
        ));
        habitats.put("Plains", BiomeTags.HAS_VILLAGE_PLAINS);
        habitats.put("Desert", BiomeTags.IS_BADLANDS);
        habitats.putAll("Forest", Arrays.asList(
                BiomeTags.IS_FOREST,
                BiomeTags.IS_RIVER
        ));
        habitats.put("Jungle", BiomeTags.IS_JUNGLE);
        habitats.put("Taiga", BiomeTags.IS_TAIGA);
        habitats.put("Hills", BiomeTags.IS_MOUNTAIN);
        habitats.put("Swamp", BiomeTags.HAS_SWAMP_HUT);
        habitats.put("Snow", BiomeTags.HAS_IGLOO);
        habitats.put("Nether", BiomeTags.IS_NETHER);
        habitats.put("End", BiomeTags.IS_END);
    }

    private final ItemInventoryHabitatLocator itemInventory;
    private final List<HabitatSlot> habitatSlots =
            new ArrayList<>(habitats.size());

    private int startX;
    private int startY;

    public GuiHabitatLocator(
            ContainerHabitatLocator menu,
            net.minecraft.world.entity.player.Inventory inventory,
            net.minecraft.network.chat.Component title,
            ItemInventoryHabitatLocator itemInventory
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/biomefinder.png",
                menu,
                inventory,
                title
        );

        this.itemInventory = itemInventory;

        this.imageWidth = 176;
        this.imageHeight = 184;

        int slot = 0;

        for (String habitatName : habitats.keySet()) {
            int x;
            int y;

            if (slot > 5) {
                x = 18 + (slot - 6) * 20;
                y = 50;
            } else {
                x = 18 + slot * 20;
                y = 32;
            }

            Collection<TagKey<Biome>> biomeTags =
                    habitats.get(habitatName);

            HabitatSlot habitatSlot = new HabitatSlot(
                    widgetManager,
                    x,
                    y,
                    habitatName,
                    biomeTags
            );

            habitatSlots.add(habitatSlot);
            widgetManager.add(habitatSlot);
            slot++;
        }
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        String text = Translator.translateToLocal(
                "item.dragonshoard.forestry.habitat_locator"
        ).toUpperCase(Locale.ENGLISH);

        graphics.drawString(
                font,
                text,
                startX + 8 + textLayout.getCenteredOffset(text, 138),
                startY + 16,
                ColourProperties.INSTANCE.get("gui.screen"),
                false
        );

        Set<TagKey<Biome>> activeBiomeTags = new HashSet<>();

        for (Biome biome : itemInventory.getBiomesToSearch()) {
            ForgeRegistries.BIOMES.getHolder(biome).ifPresent(holder -> {
                for (TagKey<Biome> tag : getAllHabitatTags()) {
                    if (holder.is(tag)) {
                        activeBiomeTags.add(tag);
                    }
                }
            });
        }

        for (HabitatSlot habitatSlot : habitatSlots) {
            habitatSlot.setActive(activeBiomeTags);
        }

    }

    private static Set<TagKey<Biome>> getAllHabitatTags() {
        return new HashSet<>(habitats.values());
    }

    @Override
    protected void init() {
        super.init();

        startX = (this.width - this.imageWidth) / 2;
        startY = (this.height - this.imageHeight) / 2;
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(itemInventory);
        addHintLedger("habitat.locator");
    }
}
package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;
import dragonshoard.forestry.core.genetics.ForestryAllele;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.EnumColor;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.api.apiculture.hives.IHiveRegistry.HiveType;

import dragonshoard.forestry.registration.BlockRegistration;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collection;

public class AnalystPageMutations extends Control implements ITitledWidget {

    public AnalystPageMutations(
            IWidget parent,
            IArea area,
            IIndividual ind,
            boolean isMaster) {

        super(parent, area);

        setColor(3355392);

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 18;

        IBreedingSystem system =
                ForestryManagerBase.getManager(ManagerGenetics.class)
                        .getSystem(ind.getGenome().getSpeciesRoot());

        IAlleleSpecies speciesCurrent = ind.getGenome().getPrimary();

        Collection<IMutation> resultant =
                system.getResultantMutations(speciesCurrent);

        Collection<IMutation> further =
                system.getFurtherMutations(speciesCurrent);

        if (ind instanceof IBee) {
            ItemStack hive = getHive(speciesCurrent);

            if (speciesCurrent == ForestryAllele.BeeSpecies.Valiant.getAllele()) {
                new ControlTextCentered(
                        this,
                        y,
                        Translator.translateToLocal(
                                AnalystConstants.MUTATIONS_KEY + ".bee.natural"
                        )
                ).setColor(getColor());

                y += 10;

                new ControlTextCentered(
                        this,
                        y,
                        ChatFormatting.ITALIC
                                + Translator.translateToLocal(
                                        AnalystConstants.MUTATIONS_KEY + ".bee.hive"
                                )
                ).setColor(getColor());

                y += 22;

            } else if (speciesCurrent == ForestryAllele.BeeSpecies.Monastic.getAllele()) {
                new ControlTextCentered(
                        this,
                        y,
                        Translator.translateToLocal(
                                AnalystConstants.MUTATIONS_KEY + ".bee.natural"
                        )
                ).setColor(getColor());

                y += 10;

                new ControlTextCentered(
                        this,
                        y,
                        ChatFormatting.ITALIC
                                + Translator.translateToLocal(
                                        AnalystConstants.MUTATIONS_KEY + ".bee.villager"
                                )
                ).setColor(getColor());

                y += 22;

            } else if (!hive.isEmpty()) {
                new ControlTextCentered(
                        this,
                        y,
                        Translator.translateToLocal(
                                AnalystConstants.MUTATIONS_KEY + ".bee.natural"
                        )
                ).setColor(getColor());

                y += 10;

                ControlItemDisplay display = new ControlItemDisplay(
                        this,
                        (getWidth() - 16) / 2,
                        y
                );

                if (speciesCurrent == ForestryAllele.BeeSpecies.Steadfast.getAllele()) {
                    display.addTooltip(
                            Translator.translateToLocal(
                                    AnalystConstants.MUTATIONS_KEY + ".bee.dungeon"
                            )
                    );
                } else {
                    display.setTooltip();
                }

                display.setItemStack(hive);

                y += 24;
            }
        }

        int ox = (getWidth() - 88 - 8) / 2;
        int dx = 0;

        if (!resultant.isEmpty()) {

            if (resultant.size() == 1) {
                ox = (getWidth() - 44) / 2;
            }

            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.MUTATIONS_KEY + ".resultant"
                    )
            ).setColor(getColor());

            y += 10;

            for (IMutation mutation : resultant) {

                float specificChance = getSpecificChance(ind, mutation, system);

                if (!isMaster && !isKnown(system, mutation)) {
                    new ControlUnknownMutation(
                            this,
                            ox + dx,
                            y,
                            44,
                            16
                    );
                } else {
                    new ControlResultantMutation(
                            this,
                            ox + dx,
                            y,
                            mutation,
                            specificChance,
                            system,
                            mutation.getAllele0(),
                            mutation.getAllele1()
                    );
                }

                dx = 52 - dx;

                if (dx == 0 || resultant.size() == 1) {
                    y += 18;
                }
            }

            if (dx != 0 && resultant.size() != 1) {
                y += 18;
            }

            y += 10;
        }

        ox = (getWidth() - 88 - 8) / 2;
        dx = 0;

        if (!further.isEmpty()) {

            if (further.size() == 1) {
                ox = (getWidth() - 44) / 2;
            }

            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.MUTATIONS_KEY + ".further"
                    )
            ).setColor(getColor());

            y += 10;

            for (IMutation mutation : further) {

                IAllele speciesComb = mutation.getPartner(speciesCurrent);

                float specificChance = getSpecificChance(ind, mutation, system);

                if (!isMaster && !isKnown(system, mutation)) {
                    new ControlUnknownMutation(
                            this,
                            ox + dx,
                            y,
                            44,
                            16
                    );
                } else {
                    new ControlFurtherMutation(
                            this,
                            ox + dx,
                            y,
                            mutation,
                            specificChance,
                            system,
                            speciesCurrent,
                            (IAlleleSpecies) speciesComb,
                            (IAlleleSpecies) mutation.getTemplate()[0]
                    );
                }

                dx = 52 - dx;

                if (dx == 0 || further.size() == 1) {
                    y += 18;
                }
            }

            if (dx != 0 && further.size() != 1) {
                y += 18;
            }
        }

        y += 8;

        setSize(new Point(getWidth(), y));
    }

    private boolean isKnown(
            IBreedingSystem system,
            IMutation mutation) {

        return system.getDiscoveredMutations(
                getWindow().getWorld(),
                getWindow().getPlayer().getGameProfile()
        ).contains(mutation);
    }

    private float getSpecificChance(
            IIndividual ind,
            IMutation mutation,
            IBreedingSystem system) {

        return system.getChance(
                mutation,
                getWindow().getPlayer(),
                mutation.getAllele0(),
                mutation.getAllele1()
        );
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.MUTATIONS_KEY + ".title"
        );
    }

    protected EnumColor getMutationColour(float percent) {
        if (percent >= 20.0F) {
            return EnumColor.DARK_GREEN;
        }

        if (percent >= 15.0F) {
            return EnumColor.GREEN;
        }

        if (percent >= 10.0F) {
            return EnumColor.YELLOW;
        }

        if (percent >= 5.0F) {
            return EnumColor.GOLD;
        }

        if (percent > 0.0F) {
            return EnumColor.RED;
        }

        return EnumColor.DARK_RED;
    }


protected ItemStack getHive(IAlleleSpecies speciesCurrent) {

    if (speciesCurrent == ForestryAllele.BeeSpecies.Forest.getAllele()) {
        return createHiveStack(HiveType.FOREST);
    }

    if (speciesCurrent == ForestryAllele.BeeSpecies.Meadows.getAllele()) {
        return createHiveStack(HiveType.MEADOWS);
    }

    if (speciesCurrent == ForestryAllele.BeeSpecies.Modest.getAllele()) {
        return createHiveStack(HiveType.DESERT);
    }

    if (speciesCurrent == ForestryAllele.BeeSpecies.Tropical.getAllele()) {
        return createHiveStack(HiveType.JUNGLE);
    }

    if (speciesCurrent == ForestryAllele.BeeSpecies.Ended.getAllele()) {
        return createHiveStack(HiveType.END);
    }

    if (speciesCurrent == ForestryAllele.BeeSpecies.Wintry.getAllele()) {
        return createHiveStack(HiveType.SNOW);
    }

    if (speciesCurrent == ForestryAllele.BeeSpecies.Marshy.getAllele()) {
        return createHiveStack(HiveType.SWAMP);
    }

    // Migrated ExtraBees species
    if (speciesCurrent == BeeDefinition.WATER.getIndividual().getGenome().getPrimary()) {
        return createHiveStack(HiveType.WATER);
    }

    if (speciesCurrent == BeeDefinition.ROCK.getIndividual().getGenome().getPrimary()) {
        return createHiveStack(HiveType.ROCK);
    }

    if (speciesCurrent == BeeDefinition.BASALT.getIndividual().getGenome().getPrimary()) {
        return createHiveStack(HiveType.NETHER);
    }

    if (speciesCurrent == BeeDefinition.MARBLE.getIndividual().getGenome().getPrimary()) {
        return createHiveStack(HiveType.MARBLE);
    }

    if (speciesCurrent == ForestryAllele.BeeSpecies.Steadfast.getAllele()) {
        return new ItemStack(Blocks.CHEST);
    }

    return ItemStack.EMPTY;
}

private static ItemStack createHiveStack(HiveType type) {
    ItemStack stack = new ItemStack(BlockRegistration.BEEHIVES.get());

    stack.setDamageValue(type.ordinal());

    CompoundTag stateTag = new CompoundTag();
    stateTag.putString("hive", type.getSerializedName());

    stack.getOrCreateTag().put("BlockStateTag", stateTag);

    return stack;
}

    private static ItemStack createHiveStack(int variant) {
        ItemStack stack = new ItemStack(BlockRegistration.BEEHIVES.get());
        stack.setDamageValue(variant);
        return stack;
    }

    static class ControlUnknownMutation extends Control {

        public ControlUnknownMutation(
                IWidget parent,
                int x,
                int y,
                int w,
                int h) {

            super(parent, x, y, w, h);

            addAttribute(Attribute.MOUSE_OVER);

            addTooltip(
                    Translator.translateToLocal(
                            AnalystConstants.MUTATIONS_KEY + ".unknown.tooltip"
                    )
            );
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderBackground(int guiWidth, int guiHeight) {
            RenderUtil.drawText(
                    getArea(),
                    TextJustification.MIDDLE_CENTER,
                    Translator.translateToLocal(
                            AnalystConstants.MUTATIONS_KEY + ".unknown"
                    ),
                    11184810
            );
        }
    }
}
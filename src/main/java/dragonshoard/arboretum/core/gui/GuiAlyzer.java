
package dragonshoard.arboretum.core.gui;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Stack;

import javax.annotation.Nullable;

import org.apache.commons.lang3.StringUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.apiculture.EnumBeeChromosome;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IAlyzerPlugin;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IClassification;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.IClassification.EnumClassLevel;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.mutations.EnumMutateChance;
import dragonshoard.arboretum.core.gui.widgets.ItemStackWidget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.core.inventory.ItemInventoryAlyzer;
import dragonshoard.arboretum.core.render.ColourProperties;
import dragonshoard.core.util.Translator;

public class GuiAlyzer extends GuiForestry<ContainerAlyzer> {

    public static final int COLUMN_0 = 12;
    public static final int COLUMN_1 = 90;
    public static final int COLUMN_2 = 155;

    private final ItemInventoryAlyzer itemInventory;

    @Nullable
    private GuiGraphics activeGraphics;

    public GuiAlyzer(Player player, ItemInventoryAlyzer itemInventory) {
        this(
                new ContainerAlyzer(itemInventory, player),
                player.getInventory(),
                Component.empty()
        );
    }

    public GuiAlyzer(
            ContainerAlyzer menu,
            Inventory playerInventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/portablealyzer.png",
                menu,
                playerInventory,
                title
        );

        this.itemInventory = menu.getItemInventory();
        this.imageWidth = 246;
        this.imageHeight = 238;
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        activeGraphics = graphics;

        try {
            super.render(graphics, mouseX, mouseY, partialTick);
        } finally {
            activeGraphics = null;
        }
    }

    private GuiGraphics getActiveGraphics() {
        if (activeGraphics == null) {
            throw new IllegalStateException(
                    "GuiAlyzer rendering called outside the render cycle"
            );
        }

        return activeGraphics;
    }

    public final int getColorCoding(boolean dominant) {
        return ColourProperties.INSTANCE.get(
                dominant
                        ? "gui.beealyzer.dominant"
                        : "gui.beealyzer.recessive"
        );
    }

    public final void drawLine(
            String text,
            int x,
            IIndividual individual,
            IChromosomeType chromosome,
            boolean inactive
    ) {
        IAllele allele = inactive
                ? individual.getGenome().getInactiveAllele(chromosome)
                : individual.getGenome().getActiveAllele(chromosome);

        textLayout.drawLine(text, x, getColorCoding(allele.isDominant()));
    }

    public final void drawSplitLine(
            String text,
            int x,
            int maxWidth,
            IIndividual individual,
            IChromosomeType chromosome,
            boolean inactive
    ) {
        IAllele allele = inactive
                ? individual.getGenome().getInactiveAllele(chromosome)
                : individual.getGenome().getActiveAllele(chromosome);

        textLayout.drawSplitLine(
                text,
                x,
                maxWidth,
                getColorCoding(allele.isDominant())
        );
    }

    public final void drawRow(
            String text0,
            String text1,
            String text2,
            IIndividual individual,
            IChromosomeType chromosome
    ) {
        textLayout.drawRow(
                text0,
                text1,
                text2,
                ColourProperties.INSTANCE.get("gui.screen"),
                getColorCoding(
                        individual.getGenome()
                                .getActiveAllele(chromosome)
                                .isDominant()
                ),
                getColorCoding(
                        individual.getGenome()
                                .getInactiveAllele(chromosome)
                                .isDominant()
                )
        );
    }

    public final void drawChromosomeRow(
            String chromosomeName,
            IIndividual individual,
            IChromosomeType chromosome
    ) {
        IAllele active = individual.getGenome().getActiveAllele(chromosome);
        IAllele inactive = individual.getGenome().getInactiveAllele(chromosome);

        textLayout.drawRow(
                chromosomeName,
                active.getAlleleName(),
                inactive.getAlleleName(),
                ColourProperties.INSTANCE.get("gui.screen"),
                getColorCoding(active.isDominant()),
                getColorCoding(inactive.isDominant())
        );
    }

    public final void drawSpeciesRow(
            String text0,
            IIndividual individual,
            IChromosomeType chromosome,
            @Nullable String customPrimaryName,
            @Nullable String customSecondaryName
    ) {
        IAlleleSpecies primary = individual.getGenome().getPrimary();
        IAlleleSpecies secondary = individual.getGenome().getSecondary();

        textLayout.drawLine(text0, textLayout.column0);

        int columnWidth = textLayout.column2 - textLayout.column1 - 2;

        Map<String, ItemStack> iconStacks =
                chromosome.getSpeciesRoot()
                        .getAlyzerPlugin()
                        .getIconStacks();

        GuiGraphics graphics = getActiveGraphics();

        ItemStack primaryStack = iconStacks.get(primary.getUID());
        ItemStack secondaryStack = iconStacks.get(secondary.getUID());

        if (primaryStack != null && !primaryStack.isEmpty()) {
            GuiUtil.drawItemStack(
                    graphics,
                    this,
                    primaryStack,
                    leftPos + textLayout.column1 + columnWidth - 20,
                    topPos + 10
            );
        }

        if (secondaryStack != null && !secondaryStack.isEmpty()) {
            GuiUtil.drawItemStack(
                    graphics,
                    this,
                    secondaryStack,
                    leftPos + textLayout.column2 + columnWidth - 20,
                    topPos + 10
            );
        }

        String primaryName = customPrimaryName == null
                ? primary.getAlleleName()
                : customPrimaryName;

        String secondaryName = customSecondaryName == null
                ? secondary.getAlleleName()
                : customSecondaryName;

        drawSplitLine(
                primaryName,
                textLayout.column1,
                columnWidth,
                individual,
                chromosome,
                false
        );

        drawSplitLine(
                secondaryName,
                textLayout.column2,
                columnWidth,
                individual,
                chromosome,
                true
        );

        textLayout.newLine();
    }

    @Nullable
    public static String checkCustomName(String key) {
        return Translator.canTranslateToLocal(key)
                ? Translator.translateToLocal(key)
                : null;
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
                ledgerManager.drawTooltips(graphics, mouseX, mouseY);
        
                if (minecraft != null
                        && minecraft.player != null
                        && minecraft.player.containerMenu.getCarried().isEmpty()) {
                    GuiUtil.drawToolTips(
                            graphics,
                            this,
                            widgetManager.getWidgets(),
                            mouseX,
                            mouseY
                    );
        
                    GuiUtil.drawToolTips(
                            graphics,
                            this,
                            menu.slots,
                            mouseX,
                            mouseY
                    );
        
                    window.drawTooltip(graphics, mouseX, mouseY);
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

        widgetManager.clear();

        int specimenSlot = getSpecimenSlot();

        if (specimenSlot < ItemInventoryAlyzer.SLOT_ANALYZE_1) {
            drawAnalyticsOverview(graphics);
            return;
        }

        ItemStack stackInSlot = itemInventory.getItem(specimenSlot);

        ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(stackInSlot);

        if (speciesRoot == null) {
            return;
        }

        switch (specimenSlot) {
            case ItemInventoryAlyzer.SLOT_ANALYZE_1 ->
                    speciesRoot.getAlyzerPlugin()
                            .drawAnalyticsPage1(this, stackInSlot);

            case ItemInventoryAlyzer.SLOT_ANALYZE_2 ->
                    speciesRoot.getAlyzerPlugin()
                            .drawAnalyticsPage2(this, stackInSlot);

            case ItemInventoryAlyzer.SLOT_ANALYZE_3 ->
                    speciesRoot.getAlyzerPlugin()
                            .drawAnalyticsPage3(this, stackInSlot);

            case ItemInventoryAlyzer.SLOT_ANALYZE_4 ->
                    drawAnalyticsPageMutations(
                            speciesRoot.getMember(stackInSlot)
                    );

            case ItemInventoryAlyzer.SLOT_ANALYZE_5 ->
                    drawAnalyticsPageClassification(
                            speciesRoot.getMember(stackInSlot)
                    );

            default -> drawAnalyticsOverview(graphics);
        }
    }

    private int getSpecimenSlot() {
        for (int slot = ItemInventoryAlyzer.SLOT_SPECIMEN;
             slot <= ItemInventoryAlyzer.SLOT_ANALYZE_5;
             slot++) {

            ItemStack stackInSlot = itemInventory.getItem(slot);

            if (stackInSlot.isEmpty()) {
                continue;
            }

            ISpeciesRoot speciesRoot =
                    AlleleManager.alleleRegistry.getSpeciesRoot(stackInSlot);

            if (speciesRoot == null) {
                continue;
            }

            IIndividual individual = speciesRoot.getMember(stackInSlot);

            if (!individual.isAnalyzed()) {
                continue;
            }

            return slot;
        }

        return -1;
    }

    public void drawAnalyticsOverview(GuiGraphics graphics) {
        textLayout.startPage();

        textLayout.newLine();

        String title = Translator
                .translateToLocal("for.gui.portablealyzer")
                .toUpperCase(Locale.ENGLISH);

        textLayout.drawCenteredLine(
                title,
                8,
                208,
                ColourProperties.INSTANCE.get("gui.screen")
        );

        textLayout.newLine();

        graphics.drawWordWrap(
                font,
                Component.literal(
                        Translator.translateToLocal(
                                "for.gui.portablealyzer.help"
                        )
                ),
                leftPos + COLUMN_0 + 4,
                topPos + 42,
                200,
                ColourProperties.INSTANCE.get("gui.screen")
        );

        textLayout.newLine();
        textLayout.newLine();
        textLayout.newLine();
        textLayout.newLine();

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.alyzer.overview") + ":",
                COLUMN_0 + 4
        );

        textLayout.newLine();
        textLayout.drawLine(
                "I  : " + Translator.translateToLocal("for.gui.general"),
                COLUMN_0 + 4
        );

        textLayout.newLine();
        textLayout.drawLine(
                "II : " + Translator.translateToLocal("for.gui.environment"),
                COLUMN_0 + 4
        );

        textLayout.newLine();
        textLayout.drawLine(
                "III: " + Translator.translateToLocal("for.gui.produce"),
                COLUMN_0 + 4
        );

        textLayout.newLine();
        textLayout.drawLine(
                "IV : " + Translator.translateToLocal("for.gui.evolution"),
                COLUMN_0 + 4
        );

        textLayout.endPage();
    }

    public final void drawAnalyticsPageClassification(IIndividual individual) {
        GuiGraphics graphics = getActiveGraphics();

        textLayout.startPage();

        textLayout.drawLine(
                Translator.translateToLocal(
                        "for.gui.alyzer.classification"
                ) + ":",
                12
        );

        textLayout.newLine();

        Stack<IClassification> hierarchy = new Stack<>();
        IClassification classification =
                individual.getGenome().getPrimary().getBranch();

        while (classification != null) {
            if (!classification.getScientific().isEmpty()) {
                hierarchy.push(classification);
            }

            classification = classification.getParent();
        }

        boolean overcrowded = hierarchy.size() > 5;
        int x = 12;
        IClassification group = null;

        while (!hierarchy.isEmpty()) {
            group = hierarchy.pop();

            if (overcrowded && group.getLevel().isDroppable()) {
                continue;
            }

            textLayout.drawLine(
                    group.getScientific(),
                    x,
                    group.getLevel().getColour()
            );

            textLayout.drawLine(
                    group.getLevel().name(),
                    170,
                    group.getLevel().getColour()
            );

            textLayout.newLineCompressed();
            x += 12;
        }

        String binomial = individual.getGenome().getPrimary().getBinomial();

        if (group != null && group.getLevel() == EnumClassLevel.GENUS) {
            binomial = group.getScientific().substring(0, 1)
                    + ". "
                    + binomial.toLowerCase(Locale.ENGLISH);
        }

        textLayout.drawLine(binomial, x, 0xebae85);
        textLayout.drawLine("SPECIES", 170, 0xebae85);

        textLayout.newLine();

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.alyzer.authority")
                        + ": "
                        + individual.getGenome().getPrimary().getAuthority(),
                12
        );

        if (AlleleManager.alleleRegistry.isBlacklisted(individual.getIdent())) {
            String extinct = ">> "
                    + Translator.translateToLocal("for.gui.alyzer.extinct")
                            .toUpperCase(Locale.ENGLISH)
                    + " <<";

            graphics.drawString(
                    font,
                    extinct,
                    leftPos + 200 - font.width(extinct),
                    topPos + textLayout.getLineY(),
                    ColourProperties.INSTANCE.get("gui.beealyzer.dominant"),
                    true
            );
        }

        textLayout.newLine();

        String description =
                individual.getGenome().getPrimary().getDescription();

        if (StringUtils.isBlank(description)
                || description.startsWith("for.description.")) {

            textLayout.drawSplitLine(
                    Translator.translateToLocal(
                            "for.gui.alyzer.nodescription"
                    ),
                    12,
                    200,
                    0x666666
            );
        } else {
            String[] tokens = description.split("\\|");

            textLayout.drawSplitLine(tokens[0], 12, 200, 0x666666);

            if (tokens.length > 1) {
                String signature = "- " + tokens[1];

                graphics.drawString(
                        font,
                        signature,
                        leftPos + 210 - font.width(signature),
                        topPos + 145 - 14,
                        0x99cc32,
                        true
                );
            }
        }

        textLayout.endPage();
    }

    public void drawAnalyticsPageMutations(IIndividual individual) {
        textLayout.startPage(COLUMN_0, COLUMN_1, COLUMN_2);

        textLayout.drawLine(
                Translator.translateToLocal(
                        "for.gui.beealyzer.mutations"
                ) + ":",
                COLUMN_0
        );

        textLayout.newLine();

        IGenome genome = individual.getGenome();
        ISpeciesRoot speciesRoot = genome.getSpeciesRoot();
        IAlleleSpecies species = genome.getPrimary();

        Player player = Minecraft.getInstance().player;

        if (player == null) {
            textLayout.endPage();
            return;
        }

        // Breeding trackers are server-side world data and cannot be accessed while rendering the client GUI.
        IBreedingTracker breedingTracker = player.level().isClientSide
                ? null
                : speciesRoot.getBreedingTracker(
                        player.level(),
                        player.getGameProfile()
                );

        int columnWidth = 50;
        int x = 0;

        for (IMutation mutation : speciesRoot.getCombinations(species)) {
            if (breedingTracker != null && breedingTracker.isDiscovered(mutation)) {
                drawMutationInfo(
                        mutation,
                        species,
                        COLUMN_0 + x,
                        breedingTracker
                );
            } else {
                if (mutation.isSecret()) {
                    continue;
                }

                drawUnknownMutation(
                        mutation,
                        COLUMN_0 + x,
                        breedingTracker
                );
            }

            x += columnWidth;

            if (x >= columnWidth * 4) {
                x = 0;
                textLayout.newLine(16);
            }
        }

        textLayout.endPage();
    }

    public void drawMutationInfo(
            IMutation combination,
            IAllele species,
            int x,
            IBreedingTracker breedingTracker
    ) {
        Map<String, ItemStack> iconStacks =
                combination.getRoot()
                        .getAlyzerPlugin()
                        .getIconStacks();

        ItemStack partnerBee =
                iconStacks.get(combination.getPartner(species).getUID());

        if (partnerBee != null && !partnerBee.isEmpty()) {
            widgetManager.add(
                    new ItemStackWidget(
                            widgetManager,
                            x,
                            textLayout.getLineY(),
                            partnerBee
                    )
            );
        }

        drawProbabilityArrow(
                combination,
                leftPos + x + 18,
                topPos + textLayout.getLineY() + 4,
                breedingTracker
        );

        IAllele result =
                combination.getTemplate()[
                        EnumBeeChromosome.SPECIES.ordinal()
                ];

        ItemStack resultBee = iconStacks.get(result.getUID());

        if (resultBee != null && !resultBee.isEmpty()) {
            widgetManager.add(
                    new ItemStackWidget(
                            widgetManager,
                            x + 33,
                            textLayout.getLineY(),
                            resultBee
                    )
            );
        }
    }

    private void drawUnknownMutation(
            IMutation combination,
            int x,
            IBreedingTracker breedingTracker
    ) {
        drawQuestionMark(
                leftPos + x,
                topPos + textLayout.getLineY()
        );

        drawProbabilityArrow(
                combination,
                leftPos + x + 18,
                topPos + textLayout.getLineY() + 4,
                breedingTracker
        );

        drawQuestionMark(
                leftPos + x + 32,
                topPos + textLayout.getLineY()
        );
    }

    private void drawQuestionMark(int x, int y) {
        getActiveGraphics().blit(
                textureFile,
                x,
                y,
                78,
                240,
                16,
                16,
                256,
                256
        );
    }

    private void drawProbabilityArrow(
            IMutation combination,
            int x,
            int y,
            IBreedingTracker breedingTracker
    ) {
        float chance = combination.getBaseChance();

        int column;

        switch (EnumMutateChance.rateChance(chance)) {
            case HIGHEST -> column = 100;
            case HIGHER -> column = 100 + 15;
            case HIGH -> column = 100 + 15 * 2;
            case NORMAL -> column = 100 + 15 * 3;
            case LOW -> column = 100 + 15 * 4;
            case LOWEST -> column = 100 + 15 * 5;
            default -> column = 100;
        }

        getActiveGraphics().blit(
                textureFile,
                x,
                y,
                column,
                247,
                15,
                9,
                256,
                256
        );

        if (breedingTracker != null && breedingTracker.isResearched(combination)) {
            getActiveGraphics().drawString(
                    font,
                    "+",
                    x + 9,
                    y + 1,
                    0
            );
        }
    }

    public void drawToleranceInfo(IAlleleTolerance toleranceAllele, int x) {
        int textColor = getColorCoding(toleranceAllele.isDominant());
        EnumTolerance tolerance = toleranceAllele.getValue();

        String text = "(" + toleranceAllele.getAlleleName() + ")";
        int y = textLayout.getLineY() - 1;

        switch (tolerance) {
            case BOTH_1, BOTH_2, BOTH_3, BOTH_4, BOTH_5 -> {
                drawToleranceSymbol(x - 2, y, 30);
                textLayout.drawLine(text, x + 14, textColor);
            }

            case DOWN_1, DOWN_2, DOWN_3, DOWN_4, DOWN_5 -> {
                drawToleranceSymbol(x - 2, y, 0);
                textLayout.drawLine(text, x + 14, textColor);
            }

            case UP_1, UP_2, UP_3, UP_4, UP_5 -> {
                drawToleranceSymbol(x - 2, y, 15);
                textLayout.drawLine(text, x + 14, textColor);
            }

            default -> {
                drawToleranceSymbol(x - 2, y, 45);
                textLayout.drawLine("(0)", x + 14, textColor);
            }
        }
    }

    private void drawToleranceSymbol(int x, int y, int textureX) {
        getActiveGraphics().blit(
                textureFile,
                leftPos + x,
                topPos + y,
                textureX,
                247,
                15,
                9,
                256,
                256
        );
    }

    public void drawFertilityInfo(
            int fertility,
            int x,
            int textColor,
            int texOffset
    ) {
        String fertilityString = fertility + " x";
        int stringWidth = font.width(fertilityString);

        getActiveGraphics().blit(
                textureFile,
                leftPos + x + stringWidth + 2,
                topPos + textLayout.getLineY() - 1,
                60,
                240 + texOffset,
                12,
                8,
                256,
                256
        );

        textLayout.drawLine(fertilityString, x, textColor);
    }

    public TextLayoutHelper getTextLayout() {
        return textLayout;
    }

    public WidgetManager getWidgetManager() {
        return widgetManager;
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(itemInventory);
        addHintLedger(getHints());
    }

    public List<String> getHints() {
        ItemStack specimen = itemInventory.getSpecimen();

        if (!specimen.isEmpty()) {
            ISpeciesRoot speciesRoot =
                    AlleleManager.alleleRegistry.getSpeciesRoot(specimen);

            if (speciesRoot != null) {
                IAlyzerPlugin alyzerPlugin =
                        speciesRoot.getAlyzerPlugin();

                return alyzerPlugin.getHints();
            }
        }

        return Collections.emptyList();
    }
}

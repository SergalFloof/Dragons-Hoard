
package dragonshoard.arboretum.core.gui;

import com.google.common.collect.ImmutableList;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.apiculture.IApiaristTracker;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.mutations.EnumMutateChance;
import dragonshoard.arboretum.core.gui.buttons.GuiBetterButton;
import dragonshoard.arboretum.core.gui.buttons.StandardButtonTextureSets;
import dragonshoard.arboretum.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.arboretum.core.render.ColourProperties;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.client.gui.CycleTimer;
import dragonshoard.core.util.Translator;

public class GuiNaturalistInventory<T extends AbstractContainerMenu> extends GuiForestry<T> {

    private final ISpeciesRoot speciesRoot;
    private final IBreedingTracker breedingTracker;
    private final Map<String, ItemStack> iconStacks = new HashMap<>();

    private final int pageCurrent;
    private final int pageMax;

    private final CycleTimer timer = new CycleTimer(0);

    public GuiNaturalistInventory(
            ISpeciesRoot speciesRoot,
            Player player,
            T container,
            int page,
            int maxPages
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/apiaristinventory.png",
                container,
                player.getInventory(),
                Component.empty()
        );

        this.speciesRoot = speciesRoot;
        this.pageCurrent = page;
        this.pageMax = maxPages;

        this.imageWidth = 196;
        this.imageHeight = 202;

        for (IIndividual individual : speciesRoot.getIndividualTemplates()) {
            iconStacks.put(
                    individual.getIdent(),
                    speciesRoot.getMemberStack(
                            individual,
                            speciesRoot.getIconType()
                    )
            );
        }

        this.breedingTracker = speciesRoot.getBreedingTracker(
                player.level(),
                player.getGameProfile()
        );
    }

    @Override
    protected void init() {
        super.init();

        GuiBetterButton previousButton = new GuiBetterButton(
                1,
                leftPos + 99,
                topPos + 7,
                StandardButtonTextureSets.LEFT_BUTTON_SMALL
        );

        previousButton.active = pageCurrent > 0;
        previousButton.setOnPress(() -> {
            if (pageCurrent > 0) {
                flipPage(pageCurrent - 1);
            }
        });

        addRenderableWidget(previousButton);

        GuiBetterButton nextButton = new GuiBetterButton(
                2,
                leftPos + 180,
                topPos + 7,
                StandardButtonTextureSets.RIGHT_BUTTON_SMALL
        );

        nextButton.active = pageCurrent < pageMax - 1;
        nextButton.setOnPress(() -> {
            if (pageCurrent < pageMax - 1) {
                flipPage(pageCurrent + 1);
            }
        });

        addRenderableWidget(nextButton);
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        timer.onDraw();

        String header = Translator.translateToLocal("for.gui.page")
                + " " + (pageCurrent + 1) + "/" + pageMax;

        // Keep the page indicator anchored at the top of the inventory section.
        textLayout.line = 0;
        textLayout.drawCenteredLine(
                header,
                95,
                10,
                98,
                ColourProperties.INSTANCE.get("gui.title"),
                false
        );

        IIndividual individual = getIndividualAtPosition(mouseX, mouseY);

        if (individual == null) {
            displayBreedingStatistics(10);
            return;
        }

        textLayout.startPage();

        boolean pureBred = individual.isPureBred(
                individual.getGenome()
                        .getSpeciesRoot()
                        .getSpeciesChromosomeType()
        );

        displaySpeciesInformation(
                true,
                individual.getGenome().getPrimary(),
                iconStacks.get(individual.getIdent()),
                10,
                pureBred ? 25 : 10
        );

        if (!pureBred) {
            textLayout.line = 66;

            displaySpeciesInformation(
                    individual.isAnalyzed(),
                    individual.getGenome().getSecondary(),
                    iconStacks.get(
                            individual.getGenome()
                                    .getSecondary()
                                    .getUID()
                    ),
                    10,
                    10
            );
        }

        textLayout.endPage();
    }

    private static void flipPage(int page) {
        NetworkUtil.sendToServer(new PacketGuiSelectRequest(page, 0));
    }

    @Nullable
    private IIndividual getIndividualAtPosition(int mouseX, int mouseY) {
        Slot slot = getSlotAtPosition(mouseX, mouseY);

        if (slot == null) {
            return null;
        }

        ItemStack stack = slot.getItem();

        if (stack.isEmpty() || stack.getTag() == null) {
            return null;
        }

        if (!speciesRoot.isMember(stack)) {
            return null;
        }

        return speciesRoot.getMember(stack);
    }

    private void displayBreedingStatistics(int x) {
        textLayout.startPage();

        textLayout.drawLine(
                Translator.translateToLocal("for.gui.speciescount")
                        + ": " + breedingTracker.getSpeciesBred()
                        + "/" + speciesRoot.getSpeciesCount(),
                x
        );

        textLayout.newLine();
        textLayout.newLine();

        if (breedingTracker instanceof IApiaristTracker tracker) {
            textLayout.drawLine(
                    Translator.translateToLocal("for.gui.queens")
                            + ": " + tracker.getQueenCount(),
                    x
            );

            textLayout.newLine();

            textLayout.drawLine(
                    Translator.translateToLocal("for.gui.princesses")
                            + ": " + tracker.getPrincessCount(),
                    x
            );

            textLayout.newLine();

            textLayout.drawLine(
                    Translator.translateToLocal("for.gui.drones")
                            + ": " + tracker.getDroneCount(),
                    x
            );

            textLayout.newLine();
        }

        textLayout.endPage();
    }

    private void displaySpeciesInformation(
            boolean analyzed,
            IAlleleSpecies species,
            ItemStack iconStack,
            int x,
            int maxMutationCount
    ) {
        if (!analyzed) {
            textLayout.drawLine(
                    Translator.translateToLocal("for.gui.unknown"),
                    x
            );
            return;
        }

        textLayout.drawLine(species.getAlleleName(), x);

        if (iconStack != null && !iconStack.isEmpty()) {
            GuiUtil.drawItemStack(
                    currentGraphics(),
                    this,
                    iconStack,
                    leftPos + x + 69,
                    topPos + textLayout.getLineY() - 2
            );
        }

        textLayout.newLine();

        int columnWidth = 16;
        int column = 10;

        List<List<? extends IMutation>> mutations = splitMutations(
                speciesRoot.getCombinations(species),
                maxMutationCount
        );

        for (IMutation combination :
                timer.getCycledItem(mutations, Collections::emptyList)) {

            if (breedingTracker.isDiscovered(combination)) {
                drawMutationIcon(combination, species, column);
            } else {
                drawUnknownIcon(combination, column);
            }

            column += columnWidth;

            if (column > 75) {
                column = 10;
                textLayout.newLine(18);
            }
        }
    }

    private GuiGraphics currentGraphics() {
        return graphicsForRendering;
    }

    private GuiGraphics graphicsForRendering;

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        graphicsForRendering = graphics;

        try {
            super.render(graphics, mouseX, mouseY, partialTick);
        } finally {
            graphicsForRendering = null;
        }
    }

    private void drawMutationIcon(
            IMutation mutation,
            IAlleleSpecies species,
            int x
    ) {
        ItemStack partnerStack = iconStacks.get(
                mutation.getPartner(species).getUID()
        );

        if (partnerStack != null && !partnerStack.isEmpty()) {
            GuiUtil.drawItemStack(
                    currentGraphics(),
                    this,
                    partnerStack,
                    leftPos + x,
                    topPos + textLayout.getLineY()
            );
        }

        int v = 48;
        int u;

        EnumMutateChance chance =
                EnumMutateChance.rateChance(mutation.getBaseChance());

        if (chance == EnumMutateChance.HIGHEST) {
            v += 16;
            u = 228;
        } else if (chance == EnumMutateChance.HIGHER) {
            v += 16;
            u = 212;
        } else if (chance == EnumMutateChance.HIGH) {
            v += 16;
            u = 196;
        } else if (chance == EnumMutateChance.NORMAL) {
            u = 228;
        } else if (chance == EnumMutateChance.LOW) {
            u = 212;
        } else {
            u = 196;
        }

        currentGraphics().blit(
                textureFile,
                leftPos + x,
                topPos + textLayout.getLineY(),
                u,
                v,
                16,
                16,
                256,
                256
        );
    }

    private void drawUnknownIcon(IMutation mutation, int x) {
        float chance = mutation.getBaseChance();

        int v;
        int u;

        if (chance >= 20) {
            v = 16;
            u = 228;
        } else if (chance >= 15) {
            v = 16;
            u = 212;
        } else if (chance >= 12) {
            v = 16;
            u = 196;
        } else if (chance >= 10) {
            v = 0;
            u = 228;
        } else if (chance >= 5) {
            v = 0;
            u = 212;
        } else {
            v = 0;
            u = 196;
        }

        currentGraphics().blit(
                textureFile,
                leftPos + x,
                topPos + textLayout.getLineY(),
                u,
                v,
                16,
                16,
                256,
                256
        );
    }

    private static List<List<? extends IMutation>> splitMutations(
            List<? extends IMutation> mutations,
            int maxMutationCount
    ) {
        if (maxMutationCount <= 0) {
            return Collections.emptyList();
        }

        if (mutations.size() <= maxMutationCount) {
            return Collections.singletonList(mutations);
        }

        ImmutableList.Builder<List<? extends IMutation>> subGroups =
                ImmutableList.builder();

        List<IMutation> subList = new LinkedList<>();
        subGroups.add(subList);

        int count = 0;

        for (IMutation mutation : mutations) {
            if (mutation.isSecret()) {
                continue;
            }

            if (count != 0 && count % maxMutationCount == 0) {
                subList = new LinkedList<>();
                subGroups.add(subList);
            }

            subList.add(mutation);
            count++;
        }

        return subGroups.build();
    }

    @Override
    protected void addLedgers() {
        addHintLedger("naturalist.chest");
    }
}

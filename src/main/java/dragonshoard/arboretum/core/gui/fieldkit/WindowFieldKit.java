package dragonshoard.arboretum.core.gui.fieldkit;



import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.events.EventHandlerOrigin;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.events.EventValueChanged;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.InventoryType;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.WindowInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlImage;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlot;
import dragonshoard.arboretum.core.gui.resource.stylesheet.StyleSheetManager;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.core.texture.ForestryCoreTexture;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.core.client.gui.TextJustification;
import dragonshoard.core.util.Translator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class WindowFieldKit extends Window {

    public static final int INDIVIDUAL_SLOT = 0;
    public static final int PAPER_SLOT = 1;

    private float glassOffsetX;
    private float glassOffsetY;
    private float glassVX;
    private float glassVY;

    private final Random glassRand;

    private Control glassControl;
    private ControlChromosome chromo;
    private ControlText text;

    private float analyseProgress;
    private boolean isAnalysing;

    private final Map<IChromosomeType, String> info;

    public WindowFieldKit(
            final Player player,
            @Nullable final net.minecraft.world.Container inventory,
            final Dist side
    ) {
        super(280, 230, player, inventory, side);

        this.glassOffsetX = 0;
        this.glassOffsetY = 0;
        this.glassVX = 0;
        this.glassVY = 0;

        this.glassRand = new Random();

        this.analyseProgress = 1;
        this.isAnalysing = false;

        this.info = new HashMap<>();
    }

    @Override
    protected String getModId() {
        return Constants.MOD_ID;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "Field Kit";
    }

    private void setupValidators() {
        final WindowInventory inventory = this.getWindowInventory();

        inventory.setValidator(
                INDIVIDUAL_SLOT,
                new SlotValidatorIndividual(null)
        );

        inventory.setValidator(
                PAPER_SLOT,
                new SlotValidatorPaper(null)
        );

        inventory.disableAutoDispense(PAPER_SLOT);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        this.setTitle(Translator.translateToLocal("dragonshoard.arboretum.gui.fieldkit.title"));

        CraftGUI.RENDER.setStyleSheet(
                StyleSheetManager.getSheet(StyleSheetManager.PUNNETT_SHEET)
        );

        final WindowInventory inventory = this.getWindowInventory();

        inventory.createSlot(INDIVIDUAL_SLOT);
        inventory.createSlot(PAPER_SLOT);

        this.setupValidators();

        new ControlPlayerInventory(this);

        final Point handGlass = new Point(16, 32);

        this.glassControl = new ControlImage(
                this,
                handGlass.xPos(),
                handGlass.yPos(),
                new StandardTexture(
                        0,
                        160,
                        96,
                        96,
                        ForestryCoreTexture.GUI_PUNNETT
                )
        );

        new ControlSlot.Builder(
                this,
                handGlass.xPos() + 54,
                handGlass.yPos() + 26
        ).assign(InventoryType.WINDOW, INDIVIDUAL_SLOT);

        new ControlSlot.Builder(this, 208, 8)
                .assign(InventoryType.WINDOW, PAPER_SLOT);

        new ControlText(
                this,
                new Point(232, 13),
                Translator.translateToLocal("dragonshoard.arboretum.gui.fieldkit.paper")
        ).setColor(2236962);

        this.text = new ControlText(
                this,
                new Area(0, 120, this.getWidth(), 24),
                "",
                TextJustification.MIDDLE_CENTER
        );

        this.text.setColor(2236962);

        this.chromo = new ControlChromosome(this, 150, 24);

        this.addEventHandler(
                EventValueChanged.class,
                EventHandlerOrigin.DIRECT_CHILD,
                this.chromo,
                event -> {
                    final IChromosomeType type =
                            (IChromosomeType) event.getValue();

                    if (type != null && this.info.containsKey(type)) {
                        this.text.setValue(this.info.get(type));
                    } else {
                        this.text.setValue("");
                    }
                }
        );
    }

    @Override
    public void initialiseServer() {
        final WindowInventory inventory = this.getWindowInventory();
        final ItemStack kit = this.getPlayer().getMainHandItem();

        final int sheets = 64 - kit.getDamageValue();

        inventory.createSlot(INDIVIDUAL_SLOT);
        inventory.createSlot(PAPER_SLOT);

        if (sheets != 0) {
            inventory.setItem(
                    PAPER_SLOT,
                    new ItemStack(Items.PAPER, sheets)
            );
        }

        this.setupValidators();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        super.onUpdateClient();

        if (this.isAnalysing) {
            this.analyseProgress += 0.01F;

            if (this.analyseProgress >= 1) {
                this.isAnalysing = false;
                this.analyseProgress = 1;

                final ItemStack stack = this.getWindowInventory()
                        .getItem(INDIVIDUAL_SLOT);

                if (!stack.isEmpty()) {
                    this.sendClientAction("analyse", new CompoundTag());
                }

                this.refreshSpecies();
            }
        }

        this.glassVX += this.glassRand.nextFloat()
                - 2.5F
                - this.glassOffsetX;

        this.glassVY += this.glassRand.nextFloat()
                - 2.5F
                - this.glassOffsetY;

        this.glassOffsetX += this.glassVX;
        this.glassOffsetX *= 1 - this.analyseProgress;

        this.glassOffsetY += this.glassVY;
        this.glassOffsetY *= 1 - this.analyseProgress;

        this.glassControl.setOffset(
                new Point(
                        (int) this.glassOffsetX,
                        (int) this.glassOffsetY
                )
        );
    }

    private void refreshSpecies() {
        final ItemStack item = this.getWindowInventory()
                .getItem(INDIVIDUAL_SLOT);

        if (item.isEmpty()
                || !AlleleManager.alleleRegistry.isIndividual(item)) {
            return;
        }

        final IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(item);

        if (individual == null) {
            return;
        }

        final ISpeciesRoot root =
                AlleleManager.alleleRegistry.getSpeciesRoot(item);

        if (root == null) {
            return;
        }

        final ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        final IBreedingSystem system = genetics.getSystem(root);

        this.chromo.setSystem(system);

        final Random random = new Random();

        this.info.clear();

        for (final IChromosomeType type : root.getKaryotype()) {
        	if (genetics.isInvalidChromosome(type)) {
                continue;
            }

            final IAllele allele =
                    individual.getGenome().getActiveAllele(type);

            final List<String> descriptions = new ArrayList<>();

            final String prefix = root.getUID()
                    + ".fieldkit."
                    + type.getName().toLowerCase()
                    + '.';

            for (int i = 0; Translator.canTranslateToLocal(prefix + i); i++) {
                descriptions.add(Translator.translateToLocal(prefix + i));
            }

            String description = system.getAlleleName(type, allele);

            if (!descriptions.isEmpty()) {
                description = descriptions.get(
                        random.nextInt(descriptions.size())
                );
            }

            this.info.put(type, description);
        }
    }

    @Override
    public void onWindowInventoryChanged() {
        super.onWindowInventoryChanged();

        final WindowInventory inventory = this.getWindowInventory();

        if (this.isServer()) {
            final ItemStack kit = this.getPlayer().getMainHandItem();

            if (kit.isEmpty()
            		|| !kit.is(ItemRegistration.FIELD_KIT.get())) {
                return;
            }

            final ItemStack paper = inventory.getItem(PAPER_SLOT);

            final int sheets = 64 - kit.getDamageValue();
            final int size = paper.isEmpty() ? 0 : paper.getCount();

            if (sheets != size) {
                kit.setDamageValue(64 - size);
            }

            this.getPlayer().containerMenu.broadcastChanges();
        }

        if (this.isClient()) {
            final ItemStack item = inventory.getItem(INDIVIDUAL_SLOT);

            this.text.setValue("");

            if (!item.isEmpty() && !ManagerGenetics.isAnalysed(item)) {
                if (inventory.getItem(PAPER_SLOT).isEmpty()) {
                    this.text.setValue(
                    		Translator.translateToLocal("dragonshoard.arboretum.gui.fieldkit.paper.no")
                    );

                    this.isAnalysing = false;
                    this.analyseProgress = 1;
                } else {
                    this.startAnalysing();
                    this.chromo.setSystem(null);
                }
            } else if (!item.isEmpty()) {
                this.isAnalysing = false;
                this.analyseProgress = 1;
                this.refreshSpecies();
            } else {
                this.isAnalysing = false;
                this.analyseProgress = 1;
                this.chromo.setSystem(null);
            }
        }
    }

    private void startAnalysing() {
        this.glassVX = 0;
        this.glassVY = 0;

        this.glassOffsetX = 0;
        this.glassOffsetY = 0;

        this.isAnalysing = true;
        this.analyseProgress = 0;
    }

    @Override
    public boolean showHelpButton() {
        return true;
    }

    @Override
    public String showInfoButton() {
        return Translator.translateToLocal("dragonshoard.arboretum.gui.fieldkit.info");
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        super.receiveGuiNBTOnServer(player, name, nbt);

        if (name.equals("analyse")) {
            final WindowInventory inventory = this.getWindowInventory();

            final ItemStack individualStack =
                    inventory.getItem(INDIVIDUAL_SLOT);

            inventory.setItem(
                    INDIVIDUAL_SLOT,
                    ManagerGenetics.analyse(
                            individualStack,
                            this.getWorld(),
                            this.getUsername()
                    )
            );

            inventory.removeItem(PAPER_SLOT, 1);
        }
    }
}
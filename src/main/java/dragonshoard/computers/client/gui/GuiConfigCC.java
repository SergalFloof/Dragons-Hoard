package dragonshoard.computers.client.gui;

import dragonshoard.computers.ComputerCraftConfig;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class GuiConfigCC extends Screen
{
    private static final int FIELDS_PER_PAGE = 7;

    private final Screen parentScreen;
    private final List<ConfigEntry> entries = new ArrayList<>();
    private final List<EditBox> editBoxes = new ArrayList<>();

    private int currentPage = 0;

    private Button previousButton;
    private Button nextButton;

    private Component statusMessage = Component.empty();

    private static final class ConfigEntry
    {
        private final String name;
        private final Consumer<String> apply;
        private String value;

        private ConfigEntry(
            String name,
            String value,
            Consumer<String> apply
        )
        {
            this.name = name;
            this.value = value;
            this.apply = apply;
        }
    }

    public GuiConfigCC(Screen parentScreen)
    {
        super(Component.literal("ComputerCraft Configuration"));

        this.parentScreen = parentScreen;

        loadEntries();
    }

    private void loadEntries()
    {
        entries.clear();

        // HTTP settings

        entries.add(new ConfigEntry(
            "HTTP Enabled",
            String.valueOf(ComputerCraftConfig.HTTP_ENABLE.get()),
            value -> ComputerCraftConfig.HTTP_ENABLE.set(parseBoolean(value))
        ));

        entries.add(new ConfigEntry(
            "HTTP Whitelist",
            String.join("; ", ComputerCraftConfig.HTTP_WHITELIST.get()),
            value -> ComputerCraftConfig.HTTP_WHITELIST.set(parseList(value))
        ));

        entries.add(new ConfigEntry(
            "HTTP Blacklist",
            String.join("; ", ComputerCraftConfig.HTTP_BLACKLIST.get()),
            value -> ComputerCraftConfig.HTTP_BLACKLIST.set(parseList(value))
        ));

        // General computer settings

        entries.add(new ConfigEntry(
            "Disable Lua 5.1 Features",
            String.valueOf(ComputerCraftConfig.DISABLE_LUA51_FEATURES.get()),
            value -> ComputerCraftConfig.DISABLE_LUA51_FEATURES.set(parseBoolean(value))
        ));

        entries.add(new ConfigEntry(
            "Default Computer Settings",
            ComputerCraftConfig.DEFAULT_COMPUTER_SETTINGS.get(),
            value -> ComputerCraftConfig.DEFAULT_COMPUTER_SETTINGS.set(value)
        ));
        
        entries.add(new ConfigEntry(
        	    "Enable LAN sendFrom",
        	    String.valueOf(ComputerCraftConfig.ENABLE_LAN_SEND_FROM.get()),
        	    value -> ComputerCraftConfig.ENABLE_LAN_SEND_FROM.set(parseBoolean(value))
        	));

        entries.add(new ConfigEntry(
            "Log Peripheral Errors",
            String.valueOf(ComputerCraftConfig.LOG_PERIPHERAL_ERRORS.get()),
            value -> ComputerCraftConfig.LOG_PERIPHERAL_ERRORS.set(parseBoolean(value))
        ));

        // Command blocks

        entries.add(new ConfigEntry(
            "Enable Command Blocks",
            String.valueOf(ComputerCraftConfig.ENABLE_COMMAND_BLOCK.get()),
            value -> ComputerCraftConfig.ENABLE_COMMAND_BLOCK.set(parseBoolean(value))
        ));

        // Wireless modem settings

        entries.add(new ConfigEntry(
            "Modem Range",
            String.valueOf(ComputerCraftConfig.MODEM_RANGE.get()),
            value -> ComputerCraftConfig.MODEM_RANGE.set(Integer.parseInt(value))
        ));

        entries.add(new ConfigEntry(
            "Modem High Altitude Range",
            String.valueOf(ComputerCraftConfig.MODEM_HIGH_ALTITUDE_RANGE.get()),
            value -> ComputerCraftConfig.MODEM_HIGH_ALTITUDE_RANGE.set(Integer.parseInt(value))
        ));

        entries.add(new ConfigEntry(
            "Modem Range During Storm",
            String.valueOf(ComputerCraftConfig.MODEM_RANGE_DURING_STORM.get()),
            value -> ComputerCraftConfig.MODEM_RANGE_DURING_STORM.set(Integer.parseInt(value))
        ));

        entries.add(new ConfigEntry(
            "Modem High Altitude Range During Storm",
            String.valueOf(ComputerCraftConfig.MODEM_HIGH_ALTITUDE_RANGE_DURING_STORM.get()),
            value -> ComputerCraftConfig.MODEM_HIGH_ALTITUDE_RANGE_DURING_STORM.set(Integer.parseInt(value))
        ));

        // Storage settings

        entries.add(new ConfigEntry(
            "Computer Space Limit",
            String.valueOf(ComputerCraftConfig.COMPUTER_SPACE_LIMIT.get()),
            value -> ComputerCraftConfig.COMPUTER_SPACE_LIMIT.set(Integer.parseInt(value))
        ));

        entries.add(new ConfigEntry(
            "Floppy Space Limit",
            String.valueOf(ComputerCraftConfig.FLOPPY_SPACE_LIMIT.get()),
            value -> ComputerCraftConfig.FLOPPY_SPACE_LIMIT.set(Integer.parseInt(value))
        ));

        entries.add(new ConfigEntry(
            "Maximum Files Open",
            String.valueOf(ComputerCraftConfig.MAXIMUM_FILES_OPEN.get()),
            value -> ComputerCraftConfig.MAXIMUM_FILES_OPEN.set(Integer.parseInt(value))
        ));

        // Speaker settings

        entries.add(new ConfigEntry(
            "Maximum Notes Per Tick",
            String.valueOf(ComputerCraftConfig.MAX_NOTES_PER_TICK.get()),
            value -> ComputerCraftConfig.MAX_NOTES_PER_TICK.set(Integer.parseInt(value))
        ));
    }

    @Override
    protected void init()
    {
        editBoxes.clear();

        int firstEntry = currentPage * FIELDS_PER_PAGE;
        int lastEntry = Math.min(
            firstEntry + FIELDS_PER_PAGE,
            entries.size()
        );

        int labelWidth = Math.min(190, width / 2 - 20);
        int fieldWidth = Math.min(220, width / 2 - 20);

        int totalWidth = labelWidth + fieldWidth + 12;
        int startX = (width - totalWidth) / 2;

        for (int i = firstEntry; i < lastEntry; i++)
        {
            ConfigEntry entry = entries.get(i);

            int row = i - firstEntry;
            int y = 43 + row * 20;

            EditBox editBox = new EditBox(
                font,
                startX + labelWidth + 12,
                y,
                fieldWidth,
                18,
                Component.literal(entry.name)
            );

            editBox.setMaxLength(1024);
            editBox.setValue(entry.value);

            editBoxes.add(editBox);
            addRenderableWidget(editBox);
        }

        int buttonY = height - 30;

        previousButton = addRenderableWidget(Button.builder(
            Component.literal("< Previous"),
            button -> changePage(-1)
        ).bounds(
            width / 2 - 160,
            buttonY,
            100,
            20
        ).build());

        nextButton = addRenderableWidget(Button.builder(
            Component.literal("Next >"),
            button -> changePage(1)
        ).bounds(
            width / 2 - 50,
            buttonY,
            100,
            20
        ).build());

        addRenderableWidget(Button.builder(
            Component.literal("Apply"),
            button -> applyChanges()
        ).bounds(
            width / 2 + 60,
            buttonY,
            65,
            20
        ).build());

        addRenderableWidget(Button.builder(
            Component.literal("Done"),
            button -> {
                if (applyChanges())
                {
                    onClose();
                }
            }
        ).bounds(
            width / 2 + 135,
            buttonY,
            65,
            20
        ).build());

        updatePageButtons();
    }

    private void saveCurrentPage()
    {
        int firstEntry = currentPage * FIELDS_PER_PAGE;

        for (int i = 0; i < editBoxes.size(); i++)
        {
            int entryIndex = firstEntry + i;

            if (entryIndex < entries.size())
            {
                entries.get(entryIndex).value =
                    editBoxes.get(i).getValue().trim();
            }
        }
    }

    private void changePage(int direction)
    {
        int pageCount = (
            entries.size() + FIELDS_PER_PAGE - 1
        ) / FIELDS_PER_PAGE;

        int newPage = currentPage + direction;

        if (newPage < 0 || newPage >= pageCount)
        {
            return;
        }

        saveCurrentPage();

        currentPage = newPage;

        clearWidgets();
        init();
    }

    private void updatePageButtons()
    {
        int pageCount = (
            entries.size() + FIELDS_PER_PAGE - 1
        ) / FIELDS_PER_PAGE;

        previousButton.active = currentPage > 0;
        nextButton.active = currentPage < pageCount - 1;
    }

    private boolean applyChanges()
    {
        saveCurrentPage();

        try
        {
            for (ConfigEntry entry : entries)
            {
                entry.apply.accept(entry.value);
            }

            ComputerCraftConfig.SPEC.save();

            statusMessage = Component.literal(
                "Configuration saved."
            );

            return true;
        }
        catch (NumberFormatException exception)
        {
            statusMessage = Component.literal(
                "Invalid number. Check the numeric settings."
            );
        }
        catch (IllegalArgumentException exception)
        {
            statusMessage = Component.literal(
                "Invalid value. Check boolean and list settings."
            );
        }

        return false;
    }

    private static boolean parseBoolean(String value)
    {
        if ("true".equalsIgnoreCase(value))
        {
            return true;
        }

        if ("false".equalsIgnoreCase(value))
        {
            return false;
        }

        throw new IllegalArgumentException(
            "Expected true or false."
        );
    }

    private static List<String> parseList(String value)
    {
        if (value.isBlank())
        {
            return new ArrayList<>();
        }

        return Arrays.stream(value.split(";"))
            .map(String::trim)
            .filter(entry -> !entry.isEmpty())
            .toList();
    }

    @Override
    public void render(
        GuiGraphics guiGraphics,
        int mouseX,
        int mouseY,
        float partialTick
    )
    {
        renderBackground(guiGraphics);

        guiGraphics.drawCenteredString(
            font,
            title,
            width / 2,
            15,
            0xFFFFFF
        );

        int pageCount = (
            entries.size() + FIELDS_PER_PAGE - 1
        ) / FIELDS_PER_PAGE;

        guiGraphics.drawCenteredString(
            font,
            "Page " + (currentPage + 1) + " / " + pageCount,
            width / 2,
            29,
            0xAAAAAA
        );

        int firstEntry = currentPage * FIELDS_PER_PAGE;

        int labelWidth = Math.min(190, width / 2 - 20);
        int fieldWidth = Math.min(220, width / 2 - 20);

        int totalWidth = labelWidth + fieldWidth + 12;
        int startX = (width - totalWidth) / 2;

        for (int i = 0; i < editBoxes.size(); i++)
        {
            int entryIndex = firstEntry + i;
            int y = 48 + i * 20;

            guiGraphics.drawString(
                font,
                entries.get(entryIndex).name,
                startX,
                y + 5,
                0xFFFFFF
            );
        }

        super.render(
            guiGraphics,
            mouseX,
            mouseY,
            partialTick
        );

        if (!statusMessage.getString().isEmpty())
        {
            guiGraphics.drawCenteredString(
                font,
                statusMessage,
                width / 2,
                height - 45,
                0xFFFF55
            );
        }
    }

    @Override
    public void onClose()
    {
        minecraft.setScreen(parentScreen);
    }
}
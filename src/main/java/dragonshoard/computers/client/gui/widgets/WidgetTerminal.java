package dragonshoard.computers.client.gui.widgets;

import dragonshoard.computers.ComputerCraftUtil;
import dragonshoard.computers.client.gui.FixedWidthFontRenderer;
import dragonshoard.computers.core.terminal.Terminal;
import dragonshoard.computers.core.terminal.TextBuffer;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.util.InputDebugLog;
import dragonshoard.computers.shared.computer.core.IComputerContainer;
import dragonshoard.computers.shared.util.Palette;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;


import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class WidgetTerminal extends Widget
{
    private static final ResourceLocation BACKGROUND =
        new ResourceLocation("dragons_computers", "textures/gui/term_background.png");

    private static final float TERMINATE_TIME = 0.5f;

    private final IComputerContainer m_computer;

    private float m_terminateTimer;
    private float m_rebootTimer;
    private float m_shutdownTimer;

    private int m_lastClickButton;
    private int m_lastClickX;
    private int m_lastClickY;

    private boolean m_focus;
    private boolean m_allowFocusLoss;
    private boolean m_locked;

    private final int m_leftMargin;
    private final int m_rightMargin;
    private final int m_topMargin;
    private final int m_bottomMargin;

    private final Set<Integer> m_keysDown = new HashSet<>();
    // Track physical key press callbacks separately from the GLFW polling fallback.
    private final Set<Integer> m_chordKeysDown = new HashSet<>();

    public WidgetTerminal(
        int x,
        int y,
        int termWidth,
        int termHeight,
        IComputerContainer computer,
        int leftMargin,
        int rightMargin,
        int topMargin,
        int bottomMargin
    )
    {
        super(
            x,
            y,
            leftMargin + rightMargin + termWidth * FixedWidthFontRenderer.FONT_WIDTH,
            topMargin + bottomMargin + termHeight * FixedWidthFontRenderer.FONT_HEIGHT
        );

        m_computer = computer;

        m_terminateTimer = 0.0f;
        m_rebootTimer = 0.0f;
        m_shutdownTimer = 0.0f;

        m_lastClickButton = -1;
        m_lastClickX = -1;
        m_lastClickY = -1;

        m_focus = false;
        m_allowFocusLoss = true;
        m_locked = false;

        m_leftMargin = leftMargin;
        m_rightMargin = rightMargin;
        m_topMargin = topMargin;
        m_bottomMargin = bottomMargin;
    }

    public void setAllowFocusLoss(boolean allowFocusLoss)
    {
        m_allowFocusLoss = allowFocusLoss;
        m_focus = m_focus || !allowFocusLoss;
    }

    public void setLocked(boolean locked)
    {
        m_locked = locked;
    }

    @Override
    public void keyTyped(char ch, int key)
    {
        InputDebugLog.log("Terminal keyTyped key=" + key + ", char="
            + (int) ch + ", focused=" + m_focus + ", locked=" + m_locked);

        if (!m_focus || m_locked)
        {
            InputDebugLog.log("Terminal rejected input: focus/lock state");
            return;
        }

        // Record callback-driven key state for shortcut detection. GLFW polling
        // can miss keys after Minecraft has processed its input callbacks.
        if (key > 0)
        {
            m_chordKeysDown.add(key);
        }

        Minecraft mc = Minecraft.getInstance();
        long window = mc.getWindow().getWindow();

        boolean controlDown =
            GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS ||
            GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;

        // Ctrl+V: paste.
        if (ch == 22 || (key == GLFW.GLFW_KEY_V && controlDown))
        {
            pasteClipboard();
            return;
        }

        if (m_terminateTimer > 0.0f ||
            m_rebootTimer > 0.0f ||
            m_shutdownTimer > 0.0f)
        {
            return;
        }

        if (key > 0)
        {
            int computerCraftKey = toComputerCraftKey(key);

            if (computerCraftKey > 0)
            {
                InputDebugLog.log("Terminal mapped key=" + key
                    + " to ComputerCraft key=" + computerCraftKey);
                boolean repeat = !m_keysDown.add(key);

                queueEvent("key", new Object[]
                {
                    computerCraftKey,
                    repeat
                });
            }
        }

        if (SharedConstants.isAllowedChatCharacter(ch))
        {
            InputDebugLog.log("Terminal forwarding character=" + (int) ch);
            queueEvent("char", new Object[]
            {
                Character.toString(ch)
            });
        }
    }


    /**
     * Handle shortcut combinations directly from Minecraft's key callback.
     * This avoids relying on per-tick GLFW polling to catch a short key chord.
     */
    public void keyPressed(int key, int modifiers)
    {
        if (!m_focus || m_locked)
        {
            return;
        }

        boolean controlDown =
            (modifiers & GLFW.GLFW_MOD_CONTROL) != 0 ||
            m_chordKeysDown.contains(GLFW.GLFW_KEY_LEFT_CONTROL) ||
            m_chordKeysDown.contains(GLFW.GLFW_KEY_RIGHT_CONTROL);

        InputDebugLog.log("Terminal shortcut key=" + key
            + ", modifiers=" + modifiers + ", control=" + controlDown);

        if (controlDown && key == GLFW.GLFW_KEY_T)
        {
            // Mark the timer as complete so update() cannot send a duplicate.
            m_terminateTimer = TERMINATE_TIME;
            queueEvent("terminate");
            InputDebugLog.log("Terminal sent terminate event from Ctrl+T callback");
        }
    }

    /**
     * Convert GLFW key codes to the legacy key codes used by ComputerCraft's
     * keys API and Lua key events.
     */
    private static int toComputerCraftKey(int key)
    {
        return switch (key)
        {
            case GLFW.GLFW_KEY_1 -> 2;
            case GLFW.GLFW_KEY_2 -> 3;
            case GLFW.GLFW_KEY_3 -> 4;
            case GLFW.GLFW_KEY_4 -> 5;
            case GLFW.GLFW_KEY_5 -> 6;
            case GLFW.GLFW_KEY_6 -> 7;
            case GLFW.GLFW_KEY_7 -> 8;
            case GLFW.GLFW_KEY_8 -> 9;
            case GLFW.GLFW_KEY_9 -> 10;
            case GLFW.GLFW_KEY_0 -> 11;
            case GLFW.GLFW_KEY_MINUS -> 12;
            case GLFW.GLFW_KEY_EQUAL -> 13;
            case GLFW.GLFW_KEY_BACKSPACE -> 14;
            case GLFW.GLFW_KEY_TAB -> 15;
            case GLFW.GLFW_KEY_Q -> 16;
            case GLFW.GLFW_KEY_W -> 17;
            case GLFW.GLFW_KEY_E -> 18;
            case GLFW.GLFW_KEY_R -> 19;
            case GLFW.GLFW_KEY_T -> 20;
            case GLFW.GLFW_KEY_Y -> 21;
            case GLFW.GLFW_KEY_U -> 22;
            case GLFW.GLFW_KEY_I -> 23;
            case GLFW.GLFW_KEY_O -> 24;
            case GLFW.GLFW_KEY_P -> 25;
            case GLFW.GLFW_KEY_LEFT_BRACKET -> 26;
            case GLFW.GLFW_KEY_RIGHT_BRACKET -> 27;
            case GLFW.GLFW_KEY_ENTER -> 28;
            case GLFW.GLFW_KEY_LEFT_CONTROL -> 29;
            case GLFW.GLFW_KEY_A -> 30;
            case GLFW.GLFW_KEY_S -> 31;
            case GLFW.GLFW_KEY_D -> 32;
            case GLFW.GLFW_KEY_F -> 33;
            case GLFW.GLFW_KEY_G -> 34;
            case GLFW.GLFW_KEY_H -> 35;
            case GLFW.GLFW_KEY_J -> 36;
            case GLFW.GLFW_KEY_K -> 37;
            case GLFW.GLFW_KEY_L -> 38;
            case GLFW.GLFW_KEY_SEMICOLON -> 39;
            case GLFW.GLFW_KEY_APOSTROPHE -> 40;
            case GLFW.GLFW_KEY_GRAVE_ACCENT -> 41;
            case GLFW.GLFW_KEY_LEFT_SHIFT -> 42;
            case GLFW.GLFW_KEY_BACKSLASH -> 43;
            case GLFW.GLFW_KEY_Z -> 44;
            case GLFW.GLFW_KEY_X -> 45;
            case GLFW.GLFW_KEY_C -> 46;
            case GLFW.GLFW_KEY_V -> 47;
            case GLFW.GLFW_KEY_B -> 48;
            case GLFW.GLFW_KEY_N -> 49;
            case GLFW.GLFW_KEY_M -> 50;
            case GLFW.GLFW_KEY_COMMA -> 51;
            case GLFW.GLFW_KEY_PERIOD -> 52;
            case GLFW.GLFW_KEY_SLASH -> 53;
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> 54;
            case GLFW.GLFW_KEY_KP_MULTIPLY -> 55;
            case GLFW.GLFW_KEY_LEFT_ALT -> 56;
            case GLFW.GLFW_KEY_SPACE -> 57;
            case GLFW.GLFW_KEY_CAPS_LOCK -> 58;
            case GLFW.GLFW_KEY_F1 -> 59;
            case GLFW.GLFW_KEY_F2 -> 60;
            case GLFW.GLFW_KEY_F3 -> 61;
            case GLFW.GLFW_KEY_F4 -> 62;
            case GLFW.GLFW_KEY_F5 -> 63;
            case GLFW.GLFW_KEY_F6 -> 64;
            case GLFW.GLFW_KEY_F7 -> 65;
            case GLFW.GLFW_KEY_F8 -> 66;
            case GLFW.GLFW_KEY_F9 -> 67;
            case GLFW.GLFW_KEY_F10 -> 68;
            case GLFW.GLFW_KEY_NUM_LOCK -> 69;
            case GLFW.GLFW_KEY_SCROLL_LOCK -> 70;
            case GLFW.GLFW_KEY_KP_7 -> 71;
            case GLFW.GLFW_KEY_KP_8 -> 72;
            case GLFW.GLFW_KEY_KP_9 -> 73;
            case GLFW.GLFW_KEY_KP_SUBTRACT -> 74;
            case GLFW.GLFW_KEY_KP_4 -> 75;
            case GLFW.GLFW_KEY_KP_5 -> 76;
            case GLFW.GLFW_KEY_KP_6 -> 77;
            case GLFW.GLFW_KEY_KP_ADD -> 78;
            case GLFW.GLFW_KEY_KP_1 -> 79;
            case GLFW.GLFW_KEY_KP_2 -> 80;
            case GLFW.GLFW_KEY_KP_3 -> 81;
            case GLFW.GLFW_KEY_KP_0 -> 82;
            case GLFW.GLFW_KEY_KP_DECIMAL -> 83;
            case GLFW.GLFW_KEY_F11 -> 87;
            case GLFW.GLFW_KEY_F12 -> 88;
            case GLFW.GLFW_KEY_F13 -> 100;
            case GLFW.GLFW_KEY_F14 -> 101;
            case GLFW.GLFW_KEY_F15 -> 102;
            case GLFW.GLFW_KEY_KP_EQUAL -> 141;
            case GLFW.GLFW_KEY_KP_ENTER -> 156;
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> 157;
            case GLFW.GLFW_KEY_KP_DIVIDE -> 181;
            case GLFW.GLFW_KEY_RIGHT_ALT -> 184;
            case GLFW.GLFW_KEY_PAUSE -> 197;
            case GLFW.GLFW_KEY_HOME -> 199;
            case GLFW.GLFW_KEY_UP -> 200;
            case GLFW.GLFW_KEY_PAGE_UP -> 201;
            case GLFW.GLFW_KEY_LEFT -> 203;
            case GLFW.GLFW_KEY_RIGHT -> 205;
            case GLFW.GLFW_KEY_END -> 207;
            case GLFW.GLFW_KEY_DOWN -> 208;
            case GLFW.GLFW_KEY_PAGE_DOWN -> 209;
            case GLFW.GLFW_KEY_INSERT -> 210;
            case GLFW.GLFW_KEY_DELETE -> 211;
            default -> 0;
        };
    }

    private void pasteClipboard()
    {
        Minecraft mc = Minecraft.getInstance();
        String clipboard = mc.keyboardHandler.getClipboard();

        if (clipboard == null || clipboard.isEmpty())
        {
            return;
        }

        int carriageReturn = clipboard.indexOf('\r');
        int lineFeed = clipboard.indexOf('\n');

        if (carriageReturn >= 0 && lineFeed >= 0)
        {
            clipboard = clipboard.substring(0, Math.min(carriageReturn, lineFeed));
        }
        else if (carriageReturn >= 0)
        {
            clipboard = clipboard.substring(0, carriageReturn);
        }
        else if (lineFeed >= 0)
        {
            clipboard = clipboard.substring(0, lineFeed);
        }

        StringBuilder filteredClipboard = new StringBuilder();

        for (int i = 0; i < clipboard.length(); i++)
        {
            char character = clipboard.charAt(i);

            if (SharedConstants.isAllowedChatCharacter(character))
            {
                filteredClipboard.append(character);
            }
        }

        clipboard = filteredClipboard.toString();

        if (clipboard.isEmpty())
        {
            return;
        }

        if (clipboard.length() > 512)
        {
            clipboard = clipboard.substring(0, 512);
        }

        queueEvent("paste", new Object[]
        {
            clipboard
        });
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button)
    {
        boolean inside =
            mouseX >= getXPosition() &&
            mouseX < getXPosition() + getWidth() &&
            mouseY >= getYPosition() &&
            mouseY < getYPosition() + getHeight();

        if (inside)
        {
            if (!m_focus && button == 0)
            {
                m_focus = true;
            }

            if (m_focus)
            {
                IComputer computer = m_computer.getComputer();

                if (!m_locked &&
                    computer != null &&
                    computer.isColour() &&
                    button >= 0 &&
                    button <= 2)
                {
                    Terminal terminal = computer.getTerminal();

                    if (terminal != null)
                    {
                        int charX =
                            (mouseX - (getXPosition() + m_leftMargin)) /
                            FixedWidthFontRenderer.FONT_WIDTH;

                        int charY =
                            (mouseY - (getYPosition() + m_topMargin)) /
                            FixedWidthFontRenderer.FONT_HEIGHT;

                        charX = Math.min(Math.max(charX, 0), terminal.getWidth() - 1);
                        charY = Math.min(Math.max(charY, 0), terminal.getHeight() - 1);

                        computer.queueEvent("mouse_click", new Object[]
                        {
                            button + 1,
                            charX + 1,
                            charY + 1
                        });

                        m_lastClickButton = button;
                        m_lastClickX = charX;
                        m_lastClickY = charY;
                    }
                }
            }
        }
        else if (m_focus && button == 0 && m_allowFocusLoss)
        {
            m_focus = false;
        }
    }

    /**
     * Forward a key release immediately when the parent screen receives it.
     * The polling method below remains as a fallback for missed callbacks.
     */
    public void keyReleased(int key)
    {
        m_chordKeysDown.remove(key);

        if (!m_keysDown.remove(key))
        {
            return;
        }

        if (m_focus && !m_locked)
        {
            int computerCraftKey = toComputerCraftKey(key);

            if (computerCraftKey > 0)
            {
                queueEvent("key_up", new Object[]
                {
                    computerCraftKey
                });
            }
        }
    }

    @Override
    public void handleKeyboardInput()
    {
        if (m_keysDown.isEmpty())
        {
            return;
        }

        long window = Minecraft.getInstance().getWindow().getWindow();

        m_keysDown.removeIf(key ->
        {
            boolean released =
                GLFW.glfwGetKey(window, key) != GLFW.GLFW_PRESS;

            if (released && m_focus && !m_locked)
            {
                queueEvent("key_up", new Object[]
                {
                    toComputerCraftKey(key)
                });
            }

            return released;
        });
    }

    @Override
    public void handleMouseInput(int mouseX, int mouseY)
    {
        IComputer computer = m_computer.getComputer();

        if (mouseX < getXPosition() ||
            mouseX >= getXPosition() + getWidth() ||
            mouseY < getYPosition() ||
            mouseY >= getYPosition() + getHeight() ||
            computer == null ||
            !computer.isColour())
        {
            return;
        }

        Terminal terminal = computer.getTerminal();

        if (terminal == null)
        {
            return;
        }

        int charX =
            (mouseX - (getXPosition() + m_leftMargin)) /
            FixedWidthFontRenderer.FONT_WIDTH;

        int charY =
            (mouseY - (getYPosition() + m_topMargin)) /
            FixedWidthFontRenderer.FONT_HEIGHT;

        charX = Math.min(Math.max(charX, 0), terminal.getWidth() - 1);
        charY = Math.min(Math.max(charY, 0), terminal.getHeight() - 1);

        long window = Minecraft.getInstance().getWindow().getWindow();

        if (m_lastClickButton >= 0 &&
            GLFW.glfwGetMouseButton(window, m_lastClickButton) != GLFW.GLFW_PRESS)
        {
            if (m_focus && !m_locked)
            {
                computer.queueEvent("mouse_up", new Object[]
                {
                    m_lastClickButton + 1,
                    charX + 1,
                    charY + 1
                });
            }

            m_lastClickButton = -1;
        }

        if (m_focus && !m_locked &&
            m_lastClickButton >= 0 &&
            (charX != m_lastClickX || charY != m_lastClickY))
        {
            computer.queueEvent("mouse_drag", new Object[]
            {
                m_lastClickButton + 1,
                charX + 1,
                charY + 1
            });

            m_lastClickX = charX;
            m_lastClickY = charY;
        }
    }

    /**
     * Called by the parent screen when it receives a mouse-wheel event.
     * Mouse coordinates must be relative to this widget's parent.
     */
    public void mouseScrolled(double mouseX, double mouseY, double delta)
    {
        if (!m_focus || m_locked || delta == 0.0)
        {
            return;
        }

        IComputer computer = m_computer.getComputer();

        if (computer == null || !computer.isColour())
        {
            return;
        }

        if (mouseX < getXPosition() ||
            mouseX >= getXPosition() + getWidth() ||
            mouseY < getYPosition() ||
            mouseY >= getYPosition() + getHeight())
        {
            return;
        }

        Terminal terminal = computer.getTerminal();

        if (terminal == null)
        {
            return;
        }

        int charX =
            ((int) mouseX - (getXPosition() + m_leftMargin)) /
            FixedWidthFontRenderer.FONT_WIDTH;

        int charY =
            ((int) mouseY - (getYPosition() + m_topMargin)) /
            FixedWidthFontRenderer.FONT_HEIGHT;

        charX = Math.min(Math.max(charX, 0), terminal.getWidth() - 1);
        charY = Math.min(Math.max(charY, 0), terminal.getHeight() - 1);

        computer.queueEvent("mouse_scroll", new Object[]
        {
            delta < 0.0 ? 1 : -1,
            charX + 1,
            charY + 1
        });
    }

    @Override
    public void update()
    {
        if (!m_focus || m_locked)
        {
            m_terminateTimer = 0.0f;
            m_rebootTimer = 0.0f;
            m_shutdownTimer = 0.0f;
            return;
        }

        // Use the key press/release callbacks for shortcut state instead of
        // polling GLFW. The polling path can report a key as released before
        // the terminal widget processes the complete Ctrl+key combination.
        boolean controlDown =
            m_chordKeysDown.contains(GLFW.GLFW_KEY_LEFT_CONTROL) ||
            m_chordKeysDown.contains(GLFW.GLFW_KEY_RIGHT_CONTROL);

        if (!controlDown)
        {
            m_terminateTimer = 0.0f;
            m_rebootTimer = 0.0f;
            m_shutdownTimer = 0.0f;
            return;
        }

        // Ctrl+T: terminate.
        if (m_chordKeysDown.contains(GLFW.GLFW_KEY_T))
        {
            if (m_terminateTimer < TERMINATE_TIME)
            {
                m_terminateTimer += 0.05f;

                if (m_terminateTimer >= TERMINATE_TIME)
                {
                    queueEvent("terminate");
                }
            }
        }
        else
        {
            m_terminateTimer = 0.0f;
        }

        // Ctrl+R: reboot.
        if (m_chordKeysDown.contains(GLFW.GLFW_KEY_R))
        {
            if (m_rebootTimer < TERMINATE_TIME)
            {
                m_rebootTimer += 0.05f;

                if (m_rebootTimer >= TERMINATE_TIME)
                {
                    IComputer computer = m_computer.getComputer();

                    if (computer != null)
                    {
                        computer.reboot();
                    }
                }
            }
        }
        else
        {
            m_rebootTimer = 0.0f;
        }

        // Ctrl+S: shutdown.
        if (m_chordKeysDown.contains(GLFW.GLFW_KEY_S))
        {
            if (m_shutdownTimer < TERMINATE_TIME)
            {
                m_shutdownTimer += 0.05f;

                if (m_shutdownTimer >= TERMINATE_TIME)
                {
                    IComputer computer = m_computer.getComputer();

                    if (computer != null)
                    {
                        computer.shutdown();
                    }
                }
            }
        }
        else
        {
            m_shutdownTimer = 0.0f;
        }
    }

    @Override
    public void draw(
        Minecraft mc,
        GuiGraphics graphics,
        int xOrigin,
        int yOrigin,
        int mouseX,
        int mouseY
    )
    {
        int startX = xOrigin + getXPosition();
        int startY = yOrigin + getYPosition();

        synchronized (m_computer)
        {
            IComputer computer = m_computer.getComputer();
            Terminal terminal =
                computer != null ? computer.getTerminal() : null;

            if (terminal == null)
            {
                graphics.fill(
                    startX,
                    startY,
                    startX + getWidth(),
                    startY + getHeight(),
                    0xFF000000
                );

                return;
            }

            boolean greyscale = !computer.isColour();
            Palette palette = terminal.getPalette();

            FixedWidthFontRenderer fontRenderer =
                (FixedWidthFontRenderer) ComputerCraftUtil.getFixedWidthFontRenderer();

            boolean cursorBlink =
                m_focus &&
                terminal.getCursorBlink() &&
            	ComputerCraftUtil.getGlobalCursorBlink();

            int terminalWidth = terminal.getWidth();
            int terminalHeight = terminal.getHeight();

            int cursorX = terminal.getCursorX();
            int cursorY = terminal.getCursorY();

            int x = startX + m_leftMargin;
            int y = startY + m_topMargin;

            // Draw the top and bottom margins.
            TextBuffer emptyLine = new TextBuffer(' ', terminalWidth);

            if (m_topMargin > 0)
            {
                fontRenderer.drawString(
                    graphics,
                    emptyLine,
                    x,
                    startY,
                    terminal.getTextColourLine(0),
                    terminal.getBackgroundColourLine(0),
                    m_leftMargin,
                    m_rightMargin,
                    greyscale,
                    palette
                );
            }

            if (m_bottomMargin > 0)
            {
                fontRenderer.drawString(
                    graphics,
                    emptyLine,
                    x,
                    startY + 2 * m_bottomMargin +
                        (terminalHeight - 1) * FixedWidthFontRenderer.FONT_HEIGHT,
                    terminal.getTextColourLine(terminalHeight - 1),
                    terminal.getBackgroundColourLine(terminalHeight - 1),
                    m_leftMargin,
                    m_rightMargin,
                    greyscale,
                    palette
                );
            }

            // Draw terminal lines.
            for (int line = 0; line < terminalHeight; line++)
            {
                TextBuffer text = terminal.getLine(line);
                TextBuffer textColour = terminal.getTextColourLine(line);
                TextBuffer backgroundColour =
                    terminal.getBackgroundColourLine(line);

                fontRenderer.drawString(
                    graphics,
                    text,
                    x,
                    y,
                    textColour,
                    backgroundColour,
                    m_leftMargin,
                    m_rightMargin,
                    greyscale,
                    palette
                );

                y += FixedWidthFontRenderer.FONT_HEIGHT;
            }

            // Draw the cursor.
            if (cursorBlink &&
                cursorX >= 0 &&
                cursorY >= 0 &&
                cursorX < terminalWidth &&
                cursorY < terminalHeight)
            {
                TextBuffer cursor = new TextBuffer('_', 1);

                TextBuffer cursorColour = new TextBuffer(
                    "0123456789abcdef".charAt(terminal.getTextColour()),
                    1
                );

                fontRenderer.drawString(
                    graphics,
                    cursor,
                    x + FixedWidthFontRenderer.FONT_WIDTH * cursorX,
                    startY + m_topMargin +
                        FixedWidthFontRenderer.FONT_HEIGHT * cursorY,
                    cursorColour,
                    null,
                    0,
                    0,
                    greyscale,
                    palette
                );
            }
        }
    }

    @Override
    public boolean suppressKeyPress(char c, int key)
    {
        if (!m_focus)
        {
            return false;
        }

        return key != GLFW.GLFW_KEY_ESCAPE;
    }

    private void queueEvent(String event)
    {
        IComputer computer = m_computer.getComputer();

        if (computer != null)
        {
            computer.queueEvent(event);
        }
    }

    private void queueEvent(String event, Object[] args)
    {
        IComputer computer = m_computer.getComputer();

        if (computer != null)
        {
            computer.queueEvent(event, args);
        }
    }
}
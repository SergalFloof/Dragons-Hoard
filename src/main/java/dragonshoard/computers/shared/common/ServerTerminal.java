package dragonshoard.computers.shared.common;

import dragonshoard.computers.core.terminal.Terminal;

import net.minecraft.nbt.CompoundTag;

public class ServerTerminal implements ITerminal
{
    private final boolean m_colour;
    private Terminal m_terminal;
    private boolean m_terminalChanged;
    private boolean m_terminalChangedLastFrame;

    public ServerTerminal(boolean colour)
    {
        m_colour = colour;
        m_terminal = null;
        m_terminalChanged = false;
        m_terminalChangedLastFrame = false;
    }

    public ServerTerminal(boolean colour, int terminalWidth, int terminalHeight)
    {
        m_colour = colour;
        m_terminal = new Terminal(terminalWidth, terminalHeight);
        m_terminalChanged = false;
        m_terminalChangedLastFrame = false;
    }

    public void resize(int width, int height)
    {
        if (m_terminal == null)
        {
            m_terminal = new Terminal(width, height);
            m_terminalChanged = true;
        }
        else
        {
            m_terminal.resize(width, height);
        }
    }

    public void delete()
    {
        if (m_terminal != null)
        {
            m_terminal = null;
            m_terminalChanged = true;
        }
    }

    /**
     * Move this terminal's contents to the canonical monitor terminal.
     * This is used when a monitor becomes part of a multiblock after its
     * peripheral has already initialized a standalone terminal.
     */
    public void moveTo(ServerTerminal destination)
    {
        if (destination == this || m_terminal == null)
        {
            return;
        }

        if (destination.m_terminal == null)
        {
            destination.m_terminal = m_terminal;
            destination.m_terminalChanged = true;
            m_terminal = null;
            m_terminalChanged = true;
        }
    }

    public void update()
    {
        m_terminalChangedLastFrame =
            m_terminalChanged || (m_terminal != null && m_terminal.getChanged());

        if (m_terminal != null)
        {
            m_terminal.clearChanged();
        }

        m_terminalChanged = false;
    }

    public boolean hasTerminalChanged()
    {
        return m_terminalChangedLastFrame;
    }

    // ITerminal implementation

    @Override
    public Terminal getTerminal()
    {
        return m_terminal;
    }

    @Override
    public boolean isColour()
    {
        return m_colour;
    }

    // Networking

    public void writeDescription(CompoundTag tag)
    {
        tag.putBoolean("colour", m_colour);

        if (m_terminal != null)
        {
            CompoundTag terminal = new CompoundTag();

            terminal.putInt("term_width", m_terminal.getWidth());
            terminal.putInt("term_height", m_terminal.getHeight());

            m_terminal.writeToNBT(terminal);

            tag.put("terminal", terminal);
        }
    }
}
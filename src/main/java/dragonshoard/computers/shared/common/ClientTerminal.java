package dragonshoard.computers.shared.common;

import dragonshoard.computers.core.terminal.Terminal;

import net.minecraft.nbt.CompoundTag;

public class ClientTerminal implements ITerminal
{
    private boolean m_colour;
    private Terminal m_terminal;
    private boolean m_terminalChanged;
    private boolean m_terminalChangedLastFrame;

    public ClientTerminal(boolean colour)
    {
        m_colour = colour;
        m_terminal = null;
        m_terminalChanged = false;
        m_terminalChangedLastFrame = false;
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

    public void readDescription(CompoundTag tag)
    {
        m_colour = tag.getBoolean("colour");

        if (tag.contains("terminal", CompoundTag.TAG_COMPOUND))
        {
            CompoundTag terminalTag = tag.getCompound("terminal");

            resizeTerminal(
                terminalTag.getInt("term_width"),
                terminalTag.getInt("term_height")
            );

            m_terminal.readFromNBT(terminalTag);
        }
        else
        {
            deleteTerminal();
        }
    }

    private void resizeTerminal(int width, int height)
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

    private void deleteTerminal()
    {
        if (m_terminal != null)
        {
            m_terminal = null;
            m_terminalChanged = true;
        }
    }
}
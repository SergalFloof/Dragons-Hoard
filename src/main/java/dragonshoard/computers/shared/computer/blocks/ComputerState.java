package dragonshoard.computers.shared.computer.blocks;

import net.minecraft.util.StringRepresentable;

public enum ComputerState implements StringRepresentable
{
    Off("off"),
    On("on"),
    Blinking("blinking");

    private final String name;

    ComputerState(String name)
    {
        this.name = name;
    }

    @Override
    public String getSerializedName()
    {
        return name;
    }

    @Override
    public String toString()
    {
        return name;
    }
}
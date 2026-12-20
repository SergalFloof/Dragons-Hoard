package dragonshoard.computers.shared.computer.blocks;

import dragonshoard.computers.shared.common.ITerminalTile;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.IComputer;

public interface IComputerTile extends ITerminalTile
{
    void setComputerID( int id );
    void setLabel( String label );
    IComputer getComputer();
    IComputer createComputer();
    ComputerFamily getFamily();
}

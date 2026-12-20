package dragonshoard.computers.core.apis;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.core.computer.Computer;
import dragonshoard.computers.core.computer.IComputerEnvironment;
import dragonshoard.computers.core.filesystem.FileSystem;
import dragonshoard.computers.core.terminal.Terminal;

public interface IAPIEnvironment
{
    interface IPeripheralChangeListener
    {
        void onPeripheralChanged( int side, IPeripheral newPeripheral );
    }
    
    Computer getComputer();
    int getComputerID();
    IComputerEnvironment getComputerEnvironment();
    Terminal getTerminal();
    FileSystem getFileSystem();
    
    void shutdown();
    void reboot();
    void queueEvent( String event, Object[] args );

    void setOutput( int side, int output );
    int getOutput( int side );
    int getInput( int side );

    void setBundledOutput( int side, int output );
    int getBundledOutput( int side );
    int getBundledInput( int side );
    
    void setPeripheralChangeListener( IPeripheralChangeListener listener );
    IPeripheral getPeripheral( int side );

    String getLabel();
    void setLabel( String label );
}

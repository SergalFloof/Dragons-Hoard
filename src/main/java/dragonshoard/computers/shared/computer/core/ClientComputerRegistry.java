package dragonshoard.computers.shared.computer.core;

public class ClientComputerRegistry extends ComputerRegistry<ClientComputer>
{
    public ClientComputerRegistry()
    {
    }

    public void update()
    {
        for( ClientComputer computer : getComputers() )
        {
            computer.update();
        }
    }

    @Override
    public void add( int instanceID, ClientComputer computer )
    {
        //System.out.println( "ADD CLIENT COMPUTER " + instanceID );
        super.add( instanceID, computer );
        computer.requestState();
        //System.out.println( getComputers().size() + " CLIENT COMPUTERS" );
    }

    @Override
    public void remove( int instanceID )
    {
        //System.out.println( "REMOVE CLIENT COMPUTER " + instanceID );
        super.remove( instanceID );
        //System.out.println( getComputers().size() + " CLIENT COMPUTERS" );
    }

    @Override
    public void reset()
    {
        //System.out.println( "RESET CLIENT COMPUTERS" );
        super.reset();
        //System.out.println( getComputers().size() + " CLIENT COMPUTERS" );
    }
}

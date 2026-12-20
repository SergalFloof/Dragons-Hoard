package dragonshoard.computers.core.computer;

import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.filesystem.IWritableMount;

import java.io.InputStream;

public interface IComputerEnvironment
{
    int getDay();
    double getTimeOfDay();
    boolean isColour();
    long getComputerSpaceLimit();
    String getHostString();

    int assignNewID();
    IWritableMount createSaveDirMount( String subPath, long capacity );
    IMount createResourceMount( String domain, String subPath );
    InputStream createResourceFile( String domain, String subPath );
}

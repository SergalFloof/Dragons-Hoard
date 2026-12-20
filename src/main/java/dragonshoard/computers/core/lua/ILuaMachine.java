package dragonshoard.computers.core.lua;
import dragonshoard.computers.core.apis.ILuaAPI;

import java.io.InputStream;
import java.io.OutputStream;

public interface ILuaMachine
{
    void addAPI( ILuaAPI api );
    
    void loadBios( InputStream bios );
    void handleEvent( String eventName, Object[] arguments );
    void softAbort( String abortMessage );
    void hardAbort( String abortMessage );
    
    boolean saveState( OutputStream output );
    boolean restoreState( InputStream input );
    
    boolean isFinished();
    
    void unload();
}

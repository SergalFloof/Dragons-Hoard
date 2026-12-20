package dragonshoard.computers.core.apis;

import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;

import javax.annotation.Nonnull;

import static dragonshoard.computers.core.apis.ArgumentHelper.getInt;

// Contributed by Nia
// Based on LuaBit (http://luaforge.net/projects/bit)
 
public class BitAPI implements ILuaAPI
{
    private static final int BNOT                    = 0;
    private static final int BAND                    = 1;
    private static final int BOR                     = 2;
    private static final int BXOR                    = 3;
    private static final int BRSHIFT                  = 4;
    private static final int BLSHIFT                  = 5;
    private static final int BLOGIC_RSHIFT              = 6;
    
    public BitAPI( IAPIEnvironment _environment )
    {
    }
    
    @Override
    public String[] getNames()
    {
        return new String[] {
            "bit"
        };
    }

    @Override
    public void startup( )
    {
    }

    @Override
    public void advance( double _dt )
    {
    }
    
    @Override
    public void shutdown( )
    {
    }
    
    @Nonnull
    @Override
    public String[] getMethodNames() {
        return new String[] {
            "bnot", "band", "bor", "bxor",
            "brshift", "blshift", "blogic_rshift"
        };
    }
    
    @Override
    public Object[] callMethod( @Nonnull ILuaContext context, int method, @Nonnull Object[] args ) throws LuaException
    {
        int ret = 0;
        switch(method) {
            case BNOT:
                ret = ~getInt( args, 0 );
                break;
            case BAND:
                ret = getInt( args, 0 ) & getInt( args, 1 );
                break;
            case BOR:
                ret = getInt( args, 0 ) | getInt( args, 1 );
                break;
            case BXOR:
                ret = getInt( args, 0 ) ^ getInt( args, 1 );
                break;
            case BRSHIFT:
                ret = getInt( args, 0 ) >> getInt( args, 1 );
                break;
            case BLSHIFT:
                ret = getInt( args, 0 ) << getInt( args, 1 );
                break;
            case BLOGIC_RSHIFT:
                ret = getInt( args, 0 ) >>> getInt( args, 1 );
                break;
        }
        
        return new Object[]{ ret&0xFFFFFFFFL };
    }
}

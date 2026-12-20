package dragonshoard.computers.core.apis.handles;

import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.core.apis.ArgumentHelper;
import dragonshoard.computers.shared.util.StringUtil;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.io.OutputStream;

public class BinaryOutputHandle extends HandleGeneric
{
    private final OutputStream m_writer;

    public BinaryOutputHandle( OutputStream writer )
    {
        super( writer );
        this.m_writer = writer;
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
        return new String[] {
            "write",
            "flush",
            "close",
        };
    }

    @Override
    public Object[] callMethod( @Nonnull ILuaContext context, int method, @Nonnull Object[] args ) throws LuaException
    {
        switch( method )
        {
            case 0:
                // write
                checkOpen();
                try
                {
                    if( args.length > 0 && args[ 0 ] instanceof Number )
                    {
                        int number = ((Number) args[ 0 ]).intValue();
                        m_writer.write( number );
                    }
                    else if( args.length > 0 && args[ 0 ] instanceof String )
                    {
                        String value = (String) args[ 0 ];
                        m_writer.write( StringUtil.encodeString( value ) );
                    }
                    else
                    {
                        throw ArgumentHelper.badArgument( 0, "string or number", args.length > 0 ? args[ 0 ] : null );
                    }
                    return null;
                }
                catch( IOException e )
                {
                    throw new LuaException( e.getMessage() );
                }
            case 1:
                // flush
                checkOpen();
                try
                {
                    m_writer.flush();
                    return null;
                }
                catch( IOException e )
                {
                    return null;
                }
            case 2:
                //close
                close();
                return null;
            default:
                return null;
        }
    }
}

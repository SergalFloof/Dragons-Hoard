package dragonshoard.computers.api.lua;

import javax.annotation.Nullable;

/**
 * An exception representing an error in Lua, like that raised by the {@code error()} function.
 */
public class LuaException extends Exception
{
    private static final long serialVersionUID = -6136063076818512651L;
    private final int m_level;

    public LuaException()
    {
        this( "error", 1 );
    }

    public LuaException( @Nullable String message )
    {
        this( message, 1 );
    }

    public LuaException( @Nullable String message, int level )
    {
        super( message );
        m_level = level;
    }

    /**
     * The level this error is raised at. Level 1 is the function's caller, level 2 is that function's caller, and so
     * on.
     *
     * @return The level to raise the error at.
     */
    public int getLevel()
    {
        return m_level;
    }
}

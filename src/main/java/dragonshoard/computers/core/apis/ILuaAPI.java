package dragonshoard.computers.core.apis;

import dragonshoard.computers.api.lua.ILuaObject;

public interface ILuaAPI extends ILuaObject
{
    String[] getNames();

    void startup(); // LT
    void advance( double _dt ); // MT
    void shutdown(); // LT
}

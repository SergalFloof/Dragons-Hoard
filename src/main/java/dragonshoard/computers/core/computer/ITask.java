package dragonshoard.computers.core.computer;

public interface ITask
{
    Computer getOwner();
    void execute();
}

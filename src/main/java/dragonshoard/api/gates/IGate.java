package dragonshoard.api.gates;

import java.util.List;

import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.StatementSlot;
import dragonshoard.api.statements.containers.ISidedStatementContainer;

public interface IGate extends ISidedStatementContainer {
  IPipeHolder getPipeHolder();
  
  List<IStatement> getTriggers();
  
  List<IStatement> getActions();
  
  List<StatementSlot> getActiveActions();
  
  List<IStatementParameter> getTriggerParameters(int paramInt);
  
  List<IStatementParameter> getActionParameters(int paramInt);
}

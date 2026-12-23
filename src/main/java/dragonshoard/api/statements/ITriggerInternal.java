package dragonshoard.api.statements;

public interface ITriggerInternal extends ITrigger {
  boolean isTriggerActive(IStatementContainer paramIStatementContainer, IStatementParameter[] paramArrayOfIStatementParameter);
}

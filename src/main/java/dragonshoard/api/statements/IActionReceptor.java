package dragonshoard.api.statements;

public interface IActionReceptor {
  void actionActivated(IStatement paramIStatement, IStatementParameter[] paramArrayOfIStatementParameter);
}

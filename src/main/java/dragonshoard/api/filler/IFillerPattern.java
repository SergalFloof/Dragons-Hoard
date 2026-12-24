package dragonshoard.api.filler;


import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.containers.IFillerStatementContainer;

import javax.annotation.Nullable;

public interface IFillerPattern extends IStatement {
  @Nullable
  IFilledTemplate createTemplate(IFillerStatementContainer paramIFillerStatementContainer, IStatementParameter[] paramArrayOfIStatementParameter);
  
  IFillerPattern[] getPossible();
  
  ISprite getSprite();
}

package dragonshoard.core.expression.info;

import dragonshoard.core.expression.api.IDependancyVisitor;
import dragonshoard.core.expression.api.IDependantNode;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.IConstantNode;

public abstract class DependencyVisitorRouting implements IDependancyVisitor {
  private boolean openForVisiting = true;

  protected void reopen() {
    this.openForVisiting = true;
  }

  protected void close() {
    this.openForVisiting = false;
  }

  public boolean isOpenForVisiting() {
    return this.openForVisiting;
  }

  protected abstract boolean visit(IExpressionNode node);

  private boolean visitPotentialDependantNode(IExpressionNode node) {
    if (node instanceof IDependantNode) {
      dependOn((IDependantNode)node);
      return isOpenForVisiting();
    }
    return visit(node);
  }

  public void dependOnExplictly(IExpressionNode node) {
    visit(node);
  }

  public void dependOn(IExpressionNode node) {
    if (!isOpenForVisiting()) {
      return;
    }
    visitPotentialDependantNode(node);
  }

  public void dependOn(IExpressionNode... nodes) {
    if (isOpenForVisiting()) {
      for (IExpressionNode node : nodes) {
        if (!visitPotentialDependantNode(node)) {
          close();
          return;
        }
      }
    }
  }

  public void dependOnNodes(Iterable<? extends IExpressionNode> nodes) {
    if (isOpenForVisiting()) {
      for (IExpressionNode node : nodes) {
        if (!visitPotentialDependantNode(node)) {
          close();
          return;
        }
      }
    }
  }

  private boolean visit(IDependantNode child) {
    child.visitDependants(this);
    return isOpenForVisiting();
  }

  public void dependOn(IDependantNode child) {
    visit(child);
  }

  public void dependOn(IDependantNode... children) {
    if (isOpenForVisiting()) {
      for (IDependantNode child : children) {
        if (!visit(child)) {
          return;
        }
      }
    }
  }

  public void dependOnChildren(Iterable<? extends IDependantNode> children) {
    if (isOpenForVisiting()) {
      for (IDependantNode child : children) {
        if (!visit(child)) {
          return;
        }
      }
    }
  }
}

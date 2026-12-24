package dragonshoard.core.expression.info;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.node.value.NodeVariableBoolean;
import dragonshoard.core.expression.node.value.NodeVariableDouble;
import dragonshoard.core.expression.node.value.NodeVariableLong;
import dragonshoard.core.expression.node.value.NodeVariableObject;
import java.util.HashMap;
import java.util.Map;

public class ContextInfo
{
  public final FunctionContext fnCtx;
  public final Map<String, VariableInfo<?>> variables = new HashMap<>();

  public ContextInfo(FunctionContext fnCtx) {
    this.fnCtx = fnCtx;
  }

  public <T> VariableInfo.VariableInfoObject<T> createInfoObject(NodeVariableObject<T> node) {
    VariableInfo.VariableInfoObject<T> info = new VariableInfo.VariableInfoObject<>(node);
    this.variables.put(node.name, info);
    return info;
  }

  public VariableInfo.VariableInfoObject<?> getInfoObject(String name) {
    VariableInfo<?> info = this.variables.get(name);
    if (info instanceof VariableInfo.VariableInfoObject) {
      return (VariableInfo.VariableInfoObject)info;
    }
    return null;
  }

  public VariableInfo.VariableInfoDouble createInfoDouble(NodeVariableDouble node) {
    VariableInfo.VariableInfoDouble info = new VariableInfo.VariableInfoDouble(node);
    this.variables.put(node.name, info);
    return info;
  }

  public VariableInfo.VariableInfoDouble getInfoDouble(String name) {
    VariableInfo<?> info = this.variables.get(name);
    if (info instanceof VariableInfo.VariableInfoDouble) {
      return (VariableInfo.VariableInfoDouble)info;
    }
    return null;
  }

  public VariableInfo.VariableInfoLong createInfoLong(NodeVariableLong node) {
    VariableInfo.VariableInfoLong info = new VariableInfo.VariableInfoLong(node);
    this.variables.put(node.name, info);
    return info;
  }

  public VariableInfo.VariableInfoLong getInfoLong(String name) {
    VariableInfo<?> info = this.variables.get(name);
    if (info instanceof VariableInfo.VariableInfoLong) {
      return (VariableInfo.VariableInfoLong)info;
    }
    return null;
  }

  public VariableInfo.VariableInfoBoolean createInfoBoolean(NodeVariableBoolean node) {
    VariableInfo.VariableInfoBoolean info = new VariableInfo.VariableInfoBoolean(node);
    this.variables.put(node.name, info);
    return info;
  }

  public VariableInfo.VariableInfoBoolean getInfoBoolean(String name) {
    VariableInfo<?> info = this.variables.get(name);
    if (info instanceof VariableInfo.VariableInfoBoolean) {
      return (VariableInfo.VariableInfoBoolean)info;
    }
    return null;
  }
}

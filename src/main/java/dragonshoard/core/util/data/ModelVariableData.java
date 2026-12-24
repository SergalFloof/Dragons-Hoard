
package dragonshoard.core.util.data;



import java.util.Arrays;
import java.util.List;

import dragonshoard.core.expression.node.value.ITickableNode;
import dragonshoard.core.expression.node.value.NodeStateful;
import dragonshoard.core.expression.node.value.NodeUpdatable;

public class ModelVariableData {

    private static int currentBakeId = 0;

    private int bakeId = -1;
    private ITickableNode[] tickableNodes;

    public static void onModelBake() {
        currentBakeId++;
    }

    public boolean hasNoNodes() {
        return tickableNodes == null;
    }

    public void setNodes(ITickableNode[] nodes) {
        bakeId = currentBakeId;
        tickableNodes = nodes;
    }

    public void addNodes(ITickableNode[] additional) {
        int originalLength = tickableNodes.length;
        tickableNodes = Arrays.copyOf(tickableNodes, originalLength + additional.length);
        System.arraycopy(additional, 0, tickableNodes, originalLength, additional.length);
    }

    private boolean checkModelBake() {
        if (tickableNodes == null) {
            return false;
        }

        if (currentBakeId == bakeId) {
            return true;
        }

        tickableNodes = null;
        return false;
    }

    public void refresh() {
        if (checkModelBake()) {
            for (ITickableNode node : tickableNodes) {
                node.refresh();
            }
        }
    }

    public void tick() {
        if (checkModelBake()) {
            for (ITickableNode node : tickableNodes) {
                node.tick();
            }
        }
    }

    public void addDebugInfo(List<String> to) {
        if (tickableNodes == null) {
            return;
        }

        for (ITickableNode node : tickableNodes) {
            if (node instanceof NodeUpdatable updatable) {
                to.add("  " + updatable.name + " = " + updatable.variable.evaluateAsString());
            } else if (node instanceof NodeStateful.Instance stateful) {
                to.add("  " + stateful.getContainer().name + " = " + stateful.storedVar.evaluateAsString());
            }
        }
    }
}

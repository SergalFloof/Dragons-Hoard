package dragonshoard.forestry.core.utils.datastructures;

import com.google.common.base.Preconditions;

import java.util.Collection;
import java.util.Deque;
import java.util.LinkedList;

/**
 * @param <T>
 */
public class RevolvingList<T> {

	private final Deque<T> list = new LinkedList<>();

	public RevolvingList(Collection<? extends T> collection) {
		Preconditions.checkArgument(!collection.isEmpty());
		for (T object : collection) {
			Preconditions.checkNotNull(object);
			list.add(object);
		}
	}

	public void rotateLeft() {
		list.addFirst(list.removeLast());
	}

	public void rotateRight() {
		list.addLast(list.removeFirst());
	}

	public T getCurrent() {
		return list.getFirst();
	}

	public void setCurrent(T e) {
		if (!list.contains(e)) {
			return;
		}

		while (!getCurrent().equals(e)) {
			rotateRight();
		}
	}

}

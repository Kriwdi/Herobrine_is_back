package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Egyszerű késleltetett feladatok (léptek, kopogások egymás után).
 */
public final class Scheduler {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Scheduler::clear);
	}

	private static final List<Task> TASKS = new ArrayList<>();
	private static final List<Task> PENDING = new ArrayList<>();

	public static void later(int ticks, Runnable action) {
		PENDING.add(new Task(Math.max(1, ticks), action));
	}

	public static void tick() {
		if (!PENDING.isEmpty()) {
			TASKS.addAll(PENDING);
			PENDING.clear();
		}
		Iterator<Task> it = TASKS.iterator();
		while (it.hasNext()) {
			Task task = it.next();
			if (--task.ticks <= 0) {
				it.remove();
				try {
					task.action.run();
				} catch (Exception e) {
					HerobrineMod.LOGGER.error("Error in a Herobrine event", e);
				}
			}
		}
	}

	public static void clear() {
		TASKS.clear();
		PENDING.clear();
	}

	private static final class Task {
		int ticks;
		final Runnable action;

		Task(int ticks, Runnable action) {
			this.ticks = ticks;
			this.action = action;
		}
	}

	private Scheduler() {
	}
}

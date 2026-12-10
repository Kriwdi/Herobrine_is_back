package hu.kriwdi.herobrine.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Több tickre szétosztott építés. A nagy, futás közben épülő dolgok (álom- és tükörvilág-másolat, labirintus,
 * Null-aréna) nem egy tickben rakják le a több tízezer blokkot, hanem tickenként legfeljebb ~6 ms-nyit.
 * A feladatok egymás után, a beküldés sorrendjében futnak; a végén a "kész" visszahívás fut le.
 */
public final class BuildQueue {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(BuildQueue::reset);
	}

	/** Tickenkénti időkeret nanoszekundumban. */
	private static final long BUDGET = 6_000_000L;
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	private static final List<Job> JOBS = new ArrayList<>();

	/** Blokk lerakása: közvetlenül, vagy egy építési feladatba. */
	public interface Placer {
		void set(BlockPos pos, BlockState state);

		/** Egy lépés, ami a már lerakott blokkokra épít (pl. tábla szövege). */
		void then(Runnable step);
	}

	private record Put(long pos, BlockState state) {
	}

	public static final class Job implements Placer {
		private final ServerLevel level;
		private final ArrayDeque<Object> ops = new ArrayDeque<>();
		private Runnable done;

		private Job(ServerLevel level) {
			this.level = level;
		}

		@Override
		public void set(BlockPos pos, BlockState state) {
			ops.add(new Put(pos.asLong(), state));
		}

		@Override
		public void then(Runnable step) {
			ops.add(step);
		}

		/** Beküldés; a kész-visszahívás akkor fut, amikor minden blokk a helyén van. */
		public void submit(Runnable onDone) {
			this.done = onDone;
			JOBS.add(this);
		}

		public int size() {
			return ops.size();
		}
	}

	public static Job begin(ServerLevel level) {
		return new Job(level);
	}

	/** Azonnali lerakás (kis építéshez, vagy ha nem kell várni). */
	public static Placer direct(ServerLevel level) {
		return new Placer() {
			@Override
			public void set(BlockPos pos, BlockState state) {
				level.setBlock(pos, state, FLAGS);
			}

			@Override
			public void then(Runnable step) {
				step.run();
			}
		};
	}

	public static boolean busy() {
		return !JOBS.isEmpty();
	}

	public static void reset() {
		JOBS.clear();
	}

	/** Minden tickben. */
	public static void tick(MinecraftServer server) {
		if (JOBS.isEmpty()) return;
		long start = System.nanoTime();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		while (!JOBS.isEmpty()) {
			Job job = JOBS.get(0);
			int n = 0;
			while (!job.ops.isEmpty()) {
				Object op = job.ops.poll();
				if (op instanceof Put put) {
					pos.set(put.pos);
					job.level.setBlock(pos, put.state, FLAGS);
				} else if (op instanceof Runnable step) {
					step.run();
				}
				if ((++n & 255) == 0 && System.nanoTime() - start > BUDGET) return;
			}
			JOBS.remove(0);
			// A visszahívás új feladatot is beküldhet (a lista végére kerül).
			if (job.done != null) job.done.run();
			if (System.nanoTime() - start > BUDGET) return;
		}
	}

	private BuildQueue() {
	}
}

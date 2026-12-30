package io.github.velcheor137.legacyrandomfix;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import org.junit.jupiter.api.Test;

/** java.util.Random uses the same algorithm, so it serves as the reference sequence. */
class LegacyRandomSourceTest {
	private static final long SEED = 12345L;
	private static final int THREADS = 4;
	private static final int CALLS = 500_000;

	@Test
	void singleThreadSequenceIsUnchanged() {
		LegacyRandomSource random = new LegacyRandomSource(SEED);
		Random reference = new Random(SEED);
		for (int i = 0; i < 10_000; i++) {
			assertEquals(reference.nextInt(), random.nextInt());
		}
		random.setSeed(-1L);
		reference.setSeed(-1L);
		assertEquals(reference.nextInt(), random.nextInt());
	}

	@Test
	void concurrentCallsNeitherThrowNorLoseValues() throws Exception {
		LegacyRandomSource random = new LegacyRandomSource(SEED);
		List<int[]> results = runConcurrently(() -> {
			int[] values = new int[CALLS];
			for (int i = 0; i < CALLS; i++) {
				values[i] = random.nextInt();
			}
			return values;
		});

		int[] actual = results.stream().flatMapToInt(Arrays::stream).sorted().toArray();
		int[] expected = new Random(SEED).ints((long) THREADS * CALLS).sorted().toArray();
		assertArrayEquals(expected, actual);
	}

	@Test
	void concurrentSetSeedDoesNotThrow() throws Exception {
		LegacyRandomSource random = new LegacyRandomSource(SEED);
		runConcurrently(() -> {
			for (int i = 0; i < CALLS; i++) {
				random.setSeed(i);
				random.nextInt();
			}
			return null;
		});

		random.setSeed(SEED);
		assertEquals(new Random(SEED).nextInt(), random.nextInt());
	}

	private static <T> List<T> runConcurrently(Callable<T> task) throws Exception {
		CyclicBarrier start = new CyclicBarrier(THREADS);
		try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
			List<Future<T>> futures = new ArrayList<>();
			for (int i = 0; i < THREADS; i++) {
				futures.add(executor.submit(() -> {
					start.await();
					return task.call();
				}));
			}
			List<T> results = new ArrayList<>();
			for (Future<T> future : futures) {
				results.add(future.get());
			}
			return results;
		}
	}
}

package io.github.velcheor137.legacyrandomfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Vanilla throws when compareAndSet fails, i.e. when another thread changed the seed in between.
 * Here the update is retried instead. Without contention the generated sequence is unchanged.
 */
@Mixin(LegacyRandomSource.class)
abstract class LegacyRandomSourceMixin {
	private static final String COMPARE_AND_SET = "Ljava/util/concurrent/atomic/AtomicLong;compareAndSet(JJ)Z";
	private static final long MULTIPLIER = 25214903917L;
	private static final long INCREMENT = 11L;
	private static final long MODULUS_MASK = (1L << 48) - 1;

	@Shadow
	@Final
	private AtomicLong seed;

	@ModifyExpressionValue(method = "next", at = @At(value = "INVOKE", target = COMPARE_AND_SET))
	private boolean retryNext(boolean updated, @Local(ordinal = 1) LocalLongRef nextSeed) {
		if (!updated) {
			nextSeed.set(this.seed.updateAndGet(current -> current * MULTIPLIER + INCREMENT & MODULUS_MASK));
		}
		return true;
	}

	@ModifyExpressionValue(method = "setSeed", at = @At(value = "INVOKE", target = COMPARE_AND_SET))
	private boolean retrySetSeed(boolean updated, @Local(argsOnly = true) long newSeed) {
		if (!updated) {
			this.seed.set((newSeed ^ MULTIPLIER) & MODULUS_MASK);
		}
		return true;
	}
}

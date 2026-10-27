package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * A Fehér erdőben nem élnek állatok: aki fehér betonporra lép (ez a blokk természetesen sehol máshol nem keletkezik),
 * az egy fehér pöffenéssel eltűnik. A megszelídített, elnevezett vagy megőrzött állatokat békén hagyja.
 */
public final class WhiteForest {
	private static Block powder;

	/** Másodpercenként hívódik, 5 másodpercenként dolgozik. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 0) return;
		if (powder == null) powder = Compat.vanillaBlock("white_concrete_powder");
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.level().dimension() != Level.OVERWORLD || !(player.level() instanceof ServerLevel level)) continue;
			if (onPowder(level, player.blockPosition())) Achievements.award(player, "white_silence");
			List<Animal> animals = level.getEntitiesOfClass(Animal.class, player.getBoundingBox().inflate(40.0, 16.0, 40.0),
					animal -> !(animal instanceof TamableAnimal) && !animal.hasCustomName() && !animal.isPersistenceRequired());
			for (Animal animal : animals) {
				if (!onPowder(level, animal.blockPosition())) continue;
				level.sendParticles(ParticleTypes.POOF, animal.getX(), animal.getY() + 0.5, animal.getZ(), 14, 0.3, 0.4, 0.3, 0.02);
				level.sendParticles(ParticleTypes.WHITE_ASH, animal.getX(), animal.getY() + 0.5, animal.getZ(), 20, 0.5, 0.5, 0.5, 0.0);
				animal.discard();
			}
		}
	}

	private static boolean onPowder(ServerLevel level, BlockPos pos) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dy = -2; dy <= 0; dy++) {
					if (level.getBlockState(pos.offset(dx, dy, dz)).is(powder)) return true;
				}
			}
		}
		return false;
	}

	private WhiteForest() {
	}
}

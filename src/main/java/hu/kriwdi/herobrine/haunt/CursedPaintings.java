package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.phys.Vec3;

/** Az elátkozott festmények: éjjel a rajtuk lévő alak szeme néha felvillan, és suttogás hallatszik. */
public final class CursedPaintings {

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 0) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!(player.level() instanceof ServerLevel level) || !Compat.isDark(level) && level.getMaxLocalRawBrightness(player.blockPosition()) > 6) continue;
			for (Painting painting : level.getEntitiesOfClass(Painting.class, player.getBoundingBox().inflate(12.0), CursedPaintings::isCursed)) {
				if (player.getRandom().nextInt(5) != 0) continue;
				Vec3 c = painting.position().add(new Vec3(painting.getDirection().getStepX(), 0, painting.getDirection().getStepZ()).scale(0.08));
				Vec3 side = new Vec3(painting.getDirection().getClockWise().getStepX(), 0, painting.getDirection().getClockWise().getStepZ());
				for (int i = -1; i <= 1; i += 2) {
					Vec3 eye = c.add(side.scale(0.12 * i)).add(0, 0.18, 0);
					level.sendParticles(ParticleTypes.END_ROD, eye.x, eye.y, eye.z, 1, 0, 0, 0, 0.0);
				}
				level.playSound(null, painting.blockPosition(), ModSounds.WHISPER, SoundSource.AMBIENT, 0.3F, 1.3F);
			}
		}
	}

	public static boolean isCursed(Painting painting) {
		return painting.getVariant().getRegisteredName().startsWith(HerobrineMod.MOD_ID + ":");
	}

	private CursedPaintings() {
	}
}

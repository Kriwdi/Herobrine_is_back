package hu.kriwdi.herobrine.haunt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Segédfüggvények: helykeresés, hang lejátszása egyetlen játékosnak.
 */
public final class WorldUtil {

	/** Hang, amit csak az adott játékos hall, a megadott helyről. */
	public static void playTo(ServerPlayer player, SoundEvent sound, double x, double y, double z, float volume, float pitch) {
		player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
				SoundSource.HOSTILE, x, y, z, volume, pitch, player.getRandom().nextLong()));
	}

	/** Hang, amit csak az adott játékos hall, közvetlenül a feje mellől. */
	public static void playTo(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
		playTo(player, sound, player.getX(), player.getEyeY(), player.getZ(), volume, pitch);
	}

	/** Hang a játékos mögül, adott távolságból. */
	public static void playBehind(ServerPlayer player, SoundEvent sound, double distance, float volume, float pitch) {
		Vec3 look = player.getLookAngle();
		Vec3 flat = new Vec3(look.x, 0, look.z);
		if (flat.lengthSqr() < 1.0E-4) {
			flat = new Vec3(0, 0, 1);
		}
		flat = flat.normalize();
		playTo(player, sound, player.getX() - flat.x * distance, player.getEyeY(), player.getZ() - flat.z * distance, volume, pitch);
	}

	/**
	 * Álló hely keresése a játékos körül.
	 *
	 * @param inView    a látótér szélén legyen (nem pont előtte, nem mögötte)
	 * @param preferDark sötét helyet keres (barlangban csak a szeme látszik)
	 */
	public static BlockPos findStandPos(ServerLevel level, ServerPlayer player, double minDist, double maxDist,
										boolean inView, boolean preferDark) {
		RandomSource random = level.getRandom();
		BlockPos fallback = null;
		for (int i = 0; i < 48; i++) {
			double offset = inView
					? (random.nextBoolean() ? 1 : -1) * (15.0 + random.nextDouble() * 45.0)
					: random.nextDouble() * 360.0;
			double angle = Math.toRadians(player.getYRot() + offset);
			double dist = minDist + random.nextDouble() * (maxDist - minDist);
			int x = Mth.floor(player.getX() - Math.sin(angle) * dist);
			int z = Mth.floor(player.getZ() + Math.cos(angle) * dist);
			BlockPos pos = findGround(level, x, Mth.floor(player.getY()), z, 10);
			if (pos == null) {
				continue;
			}
			if (preferDark && level.getMaxLocalRawBrightness(pos) > 6) {
				if (fallback == null) {
					fallback = pos;
				}
				continue;
			}
			return pos;
		}
		return fallback;
	}

	/** Közvetlenül a játékos mögötti álló hely. */
	public static BlockPos behind(ServerLevel level, ServerPlayer player, double distance) {
		Vec3 look = player.getLookAngle();
		Vec3 flat = new Vec3(look.x, 0, look.z);
		if (flat.lengthSqr() < 1.0E-4) {
			flat = new Vec3(0, 0, 1);
		}
		flat = flat.normalize();
		int x = Mth.floor(player.getX() - flat.x * distance);
		int z = Mth.floor(player.getZ() - flat.z * distance);
		return findGround(level, x, Mth.floor(player.getY()), z, 3);
	}

	/** Közvetlenül a játékos előtti álló hely. */
	public static BlockPos inFront(ServerLevel level, ServerPlayer player, double distance) {
		Vec3 look = player.getLookAngle();
		Vec3 flat = new Vec3(look.x, 0, look.z);
		if (flat.lengthSqr() < 1.0E-4) {
			flat = new Vec3(0, 0, 1);
		}
		flat = flat.normalize();
		int x = Mth.floor(player.getX() + flat.x * distance);
		int z = Mth.floor(player.getZ() + flat.z * distance);
		return findGround(level, x, Mth.floor(player.getY()), z, 2);
	}

	public static BlockPos findGround(ServerLevel level, int x, int startY, int z, int range) {
		for (int dy = 0; dy <= range; dy++) {
			for (int sign = -1; sign <= 1; sign += 2) {
				if (dy == 0 && sign == 1) {
					continue;
				}
				BlockPos pos = new BlockPos(x, startY + dy * sign, z);
				if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos)) {
					continue;
				}
				if (level.dimension() == Level.NETHER && pos.getY() >= 127) {
					continue;
				}
				if (canStand(level, pos)) {
					return pos;
				}
			}
		}
		return null;
	}

	public static boolean canStand(ServerLevel level, BlockPos pos) {
		BlockPos belowPos = pos.below();
		BlockState below = level.getBlockState(belowPos);
		return below.isFaceSturdy(level, belowPos, Direction.UP)
				&& below.getFluidState().isEmpty()
				&& isFree(level, pos)
				&& isFree(level, pos.above());
	}

	public static boolean isFree(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty();
	}

	/** Igaz, ha a játékos föld alatt, sötétben van. */
	public static boolean isInCave(ServerLevel level, ServerPlayer player) {
		BlockPos pos = player.blockPosition();
		return !level.canSeeSky(pos) && level.getMaxLocalRawBrightness(pos) <= 7;
	}

	private WorldUtil() {
	}
}

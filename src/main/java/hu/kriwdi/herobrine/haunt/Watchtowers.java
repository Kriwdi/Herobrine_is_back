package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Az őrtorony éjjel: aki felmászik a tetejére, egy rövid pillanatra látja, merre van Herobrine
 * (ha épp a világban jár, felé; különben a legközelebbi szentélye felé). Lélekláng-csík és égtáj a kijelzőn.
 */
public final class Watchtowers {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Watchtowers::reset);
	}

	private static final String ID = HerobrineMod.MOD_ID + ":watchtower";
	private static final TagKey<Structure> SHRINES = TagKey.create(Registries.STRUCTURE, HerobrineMod.id("lairs"));
	private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 40 != 0) return;
		ServerLevel level = server.overworld();
		if (!Compat.isDark(level)) return;
		long now = server.getTickCount();
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator() || !level.canSeeSky(player.blockPosition().above())) continue;
			Long next = COOLDOWN.get(player.getUUID());
			if (next != null && now < next) continue;
			if (!onTop(level, player)) continue;
			COOLDOWN.put(player.getUUID(), now + 20L * 120);
			reveal(server, level, player);
		}
	}

	/** A torony területén és jó magasan (legalább 10 blokkal a struktúra alja fölött). */
	private static boolean onTop(ServerLevel level, ServerPlayer player) {
		BlockPos pos = player.blockPosition();
		var registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		for (Structure structure : level.structureManager().getAllStructuresAt(pos).keySet()) {
			var key = registry.getKey(structure);
			if (key == null || !ID.equals(key.toString())) continue;
			var start = level.structureManager().getStructureAt(pos, structure);
			if (start.isValid() && pos.getY() >= start.getBoundingBox().minY() + 14) return true;
		}
		return false;
	}

	private static void reveal(MinecraftServer server, ServerLevel level, ServerPlayer player) {
		Vec3 target = null;
		Entity active = HauntDirector.getActive(server);
		if (active != null && active.level() == level) target = active.position();
		if (target == null) {
			BlockPos shrine = level.findNearestMapStructure(SHRINES, player.blockPosition(), 64, false);
			if (shrine != null) target = Vec3.atCenterOf(shrine);
		}
		if (target == null) return;
		Vec3 dir = target.subtract(player.position()).multiply(1, 0, 1);
		double dist = dir.length();
		if (dist < 8) return;
		dir = dir.normalize();
		// Csík a levegőben, csak neki
		for (int i = 2; i <= 24; i++) {
			Vec3 p = player.getEyePosition().add(dir.scale(i)).add(0, -0.3 + i * 0.04, 0);
			level.sendParticles(player, ParticleTypes.SOUL_FIRE_FLAME, true, true, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
		}
		String compass = compass(dir);
		Compat.actionBar(player, Component.translatable("watchtower.herobrine.direction",
				Component.translatable("watchtower.herobrine.dir." + compass), (int) Math.round(dist / 10) * 10)
				.withStyle(ChatFormatting.AQUA));
		WorldUtil.playTo(player, hu.kriwdi.herobrine.ModSounds.WHISPER, 0.4F, 1.2F);
	}

	private static String compass(Vec3 dir) {
		// Minecraft: -Z észak, +X kelet
		double angle = Math.toDegrees(Math.atan2(dir.x, -dir.z));
		if (angle < 0) angle += 360;
		String[] names = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
		return names[(int) Math.round(angle / 45.0) % 8];
	}

	public static void reset() {
		COOLDOWN.clear();
	}

	private Watchtowers() {
	}
}

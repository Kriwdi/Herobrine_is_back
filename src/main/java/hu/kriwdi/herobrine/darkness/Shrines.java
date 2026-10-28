package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * Az őrzők ébredése: ha egy játékos a szentély pecsétjének közelébe lép, a pecsét megtörik, és felkel az őrző.
 * Hogy melyik, azt a szentély biomja dönti el.
 */
public final class Shrines {
	private static final int RANGE = 8;

	public static void tick(ServerPlayer player) {
		if (player.isSpectator() || player.isCreative()) return;
		ServerLevel level = (ServerLevel) player.level();
		BlockPos me = player.blockPosition();
		for (BlockPos p : BlockPos.betweenClosed(me.offset(-RANGE, -4, -RANGE), me.offset(RANGE, 4, RANGE))) {
			if (level.getBlockState(p).is(DarkBlocks.GUARDIAN_SEAL)) {
				awaken(level, p.immutable(), player);
				return;
			}
		}
	}

	static EntityType<? extends Mob> guardianFor(ServerLevel level, BlockPos pos) {
		String biome = level.getBiome(pos).unwrapKey().map(k -> Compat.keyPath(k)).orElse("");
		return switch (biome) {
			case "field_of_eyes" -> ModEntities.THOUSAND_EYED;
			case "glass_spikes" -> ModEntities.GLASS_COLOSSUS;
			case "heartbeat_swamp" -> ModEntities.BEATING_HEART;
			case "ruin_city" -> ModEntities.LAST_KING;
			case "bone_desert" -> ModEntities.BONE_WORM;
			case "black_ocean" -> ModEntities.ABYSSAL;
			case "silence_zone" -> ModEntities.SILENT_ONE;
			default -> ModEntities.ASH_SHEPHERD;
		};
	}

	public static void awaken(ServerLevel level, BlockPos seal, ServerPlayer player) {
		level.setBlock(seal, DarkBlocks.BROKEN_SEAL.defaultBlockState(), 3);
		EntityType<? extends Mob> type = guardianFor(level, seal);
		Mob guardian = Compat.create(type, level);
		if (guardian == null) return;
		Compat.snap(guardian, seal.getX() + 0.5, seal.getY() + 1, seal.getZ() + 4.5, 180F, 0F);
		guardian.setTarget(player);
		level.addFreshEntity(guardian);
		level.sendParticles(ParticleTypes.SOUL, seal.getX() + 0.5, seal.getY() + 1, seal.getZ() + 0.5, 80, 1.5, 2, 1.5, 0.05);
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(guardian) > 64 * 64) continue;
			p.connection.send(new ClientboundSetTitleTextPacket(guardian.getType().getDescription().copy().withStyle(ChatFormatting.DARK_RED)));
			p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("guardian.herobrine.awakens").withStyle(ChatFormatting.GRAY)));
			WorldUtil.playTo(p, ModSounds.BOSS_ROAR, 1.0F, 0.6F);
		}
	}

	private Shrines() {
	}
}

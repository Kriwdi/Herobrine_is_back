package hu.kriwdi.herobrine.haunt;

import net.minecraft.world.entity.EntityTypes;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.entity.HerobrineBossEntity;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Az oltár: 8 aranyblokk egy síkban, középen netherrack, a 4 oldalon
 * redstone fáklya (az aranyblokk tetején, vagy közvetlenül mellette kívül).
 * A netherrack meggyújtásával Herobrine villámmal megjelenik.
 */
public final class Altar {

	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || hit.getDirection() != Direction.UP) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
			return InteractionResult.PASS;
		}
		BlockPos center = hit.getBlockPos();
		if (!isAltar(level, center)) {
			return InteractionResult.PASS;
		}
		ServerLevel serverLevel = (ServerLevel) level;
		// Pár tick múlva ellenőrizzük, hogy tényleg ég-e (a vanilla gyújtás után).
		Scheduler.later(10, () -> activate(serverLevel, center, serverPlayer));
		return InteractionResult.PASS;
	}

	public static boolean isAltar(Level level, BlockPos center) {
		if (!level.getBlockState(center).is(Blocks.NETHERRACK)) {
			return false;
		}
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				if (!level.getBlockState(center.offset(dx, 0, dz)).is(Blocks.GOLD_BLOCK)) {
					return false;
				}
			}
		}
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			boolean outside = isRedstoneTorch(level.getBlockState(center.relative(dir, 2)));
			boolean onTop = isRedstoneTorch(level.getBlockState(center.relative(dir).above()));
			if (!outside && !onTop) {
				return false;
			}
		}
		return true;
	}

	private static boolean isRedstoneTorch(BlockState state) {
		return state.is(Blocks.REDSTONE_TORCH) || state.is(Blocks.REDSTONE_WALL_TORCH);
	}

	private static void activate(ServerLevel level, BlockPos center, ServerPlayer player) {
		if (!isAltar(level, center) || !level.getBlockState(center.above()).is(BlockTags.FIRE)) {
			return;
		}
		if (level.dimension() == Level.END) {
			// Az Endben nincs hatalma: a tűz kialszik.
			level.removeBlock(center.above(), false);
			level.playSound(null, center, ModSounds.VANISH, SoundSource.BLOCKS, 1.0F, 1.4F);
			return;
		}

		Achievements.award(player, "gold_and_fire");
		if (HauntData.get(level.getServer()).bossKills > 0) {
			Achievements.award(player, "eternal_return");
		}
		// Oltárgyújtás: a kiengesztelés azonnal megszűnik.
		Appeasement.offend(player, true);

		// Az aréna oltára a bosst hívja elő.
		HauntData arenaData = HauntData.get(level.getServer());
		if (level.dimension() == Level.NETHER && arenaData.hasArena && arenaData.arenaBuilt
				&& center.distSqr(hu.kriwdi.herobrine.world.Arena.center(arenaData)) <= 9) {
			if (!HerobrineBossEntity.summon(level, center)) {
				level.removeBlock(center.above(), false);
			}
			return;
		}

		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
		if (bolt != null) {
			bolt.snapTo(Vec3.atBottomCenterOf(center.above()));
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
		}
		level.playSound(null, center, ModSounds.ALTAR, SoundSource.HOSTILE, 2.0F, 1.0F);

		HauntData data = HauntData.get(level.getServer());
		data.bossDefeated = false; // ha korábban legyőzték, az oltár visszahozza
		PlayerHaunt haunt = data.player(player.getUUID());
		haunt.angry = true;
		HauntLog.change(player, haunt, 35.0F, "altar");
		for (ServerPlayer other : level.players()) {
			// Csak aki közvetlenül mellette áll (8 blokk), az kap belőle; a gyújtó viseli a teljes haragot.
			if (other != player && other.distanceToSqr(Vec3.atCenterOf(center)) < 8 * 8) {
				HauntLog.change(other, data.player(other.getUUID()), 10.0F, "altar_near");
			}
		}
		data.setDirty();
		HauntDirector.forceTarget(level.getServer(), player);

		// Rövid csend után megjelenik, és figyel.
		Scheduler.later(50, () -> {
			if (player.isRemoved() || player.level() != level) return;
			Phase phase = haunt.phase();
			BlockPos pos = WorldUtil.findStandPos(level, player, 7, 14, true, false);
			if (pos == null) {
				pos = WorldUtil.findGround(level, center.getX() + 3, center.getY() + 1, center.getZ() + 3, 6);
			}
			if (pos != null) {
				HerobrineEntity.Mode mode = phase.atLeast(Phase.HOSTILE) ? HerobrineEntity.Mode.ATTACK : HerobrineEntity.Mode.STALK;
				HauntDirector.spawnAt(level, player, pos, mode, phase, 20 * 45);
				haunt.lastAppearTick = level.getServer().getTickCount();
			}
		});
	}

	private Altar() {
	}
}

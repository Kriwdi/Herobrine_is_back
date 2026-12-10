package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Herobrine kútja: ami az akna síró obszidián aljára esik, azt a kút elnyeli. Pár másodperc múlva
 * vagy semmi sem történik, vagy valami mást dob vissza helyette, vagy visszaadja, vagy (ritkán) megduplázza.
 */
public final class Wells {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Wells::reset);
	}

	private static final String TAG = "hb_well";
	private static final long DOUBLE_COOLDOWN = 20L * 60 * 10;
	private static final Map<UUID, Long> LAST_DOUBLE = new HashMap<>();

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.level().dimension() != Level.OVERWORLD || !(player.level() instanceof ServerLevel level)) continue;
			List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(14.0, 60.0, 14.0),
					item -> item.isAlive() && item.onGround() && !Compat.tags(item).contains(TAG));
			for (ItemEntity item : items) {
				BlockPos pos = item.blockPosition();
				if (isWellBottom(level, pos)) swallow(level, item, pos, player);
			}
		}
	}

	private static boolean isWellBottom(ServerLevel level, BlockPos pos) {
		BlockPos floor = pos.below();
		if (!level.getBlockState(floor).is(Blocks.CRYING_OBSIDIAN)) return false;
		int crying = 0;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (level.getBlockState(floor.offset(dx, 0, dz)).is(Blocks.CRYING_OBSIDIAN)) crying++;
			}
		}
		if (crying < 4) return false;
		for (int h = 1; h <= 10; h++) {
			if (!level.isEmptyBlock(pos.above(h))) return false;
		}
		return true;
	}

	private static void swallow(ServerLevel level, ItemEntity item, BlockPos pos, ServerPlayer thrower) {
		ItemStack stack = item.getItem().copy();
		item.addTag(TAG);
		item.discard();
		level.sendParticles(ParticleTypes.SQUID_INK, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 12, 0.4, 0.2, 0.4, 0.02);
		// A kút szája: felfelé, amíg tetőt vagy szilárd blokkot nem ér az akna
		BlockPos.MutableBlockPos top = pos.mutable();
		for (int i = 0; i < 70 && level.isEmptyBlock(top.above()); i++) top.move(0, 1, 0);
		BlockPos mouth = top.below(2).immutable();
		RandomSource random = level.getRandom();
		HauntLog.change(thrower, HauntData.get(level.getServer()).player(thrower.getUUID()), 0.5F, "well");
		Achievements.award(thrower, "wishing_well");
		Scheduler.later(40 + random.nextInt(60), () -> outcome(level, mouth, stack, thrower, random));
	}

	private static void outcome(ServerLevel level, BlockPos mouth, ItemStack stack, ServerPlayer thrower, RandomSource random) {
		float roll = random.nextFloat();
		long now = level.getGameTime();
		String key;
		ItemStack back = null;
		if (roll < 0.38F) {
			key = "swallowed";
		} else if (roll < 0.73F) {
			back = gift(random, thrower);
			key = "changed";
		} else if (roll < 0.88F) {
			back = stack;
			key = "returned";
		} else if (stack.getMaxStackSize() > 1 && now - LAST_DOUBLE.getOrDefault(thrower.getUUID(), -DOUBLE_COOLDOWN) >= DOUBLE_COOLDOWN) {
			back = stack.copyWithCount(Math.min(stack.getMaxStackSize(), stack.getCount() * 2));
			LAST_DOUBLE.put(thrower.getUUID(), now);
			key = "doubled";
		} else {
			back = gift(random, thrower);
			key = "changed";
		}
		double x = mouth.getX() + 0.5, y = mouth.getY() + 0.2, z = mouth.getZ() + 0.5;
		if (back != null && !back.isEmpty()) {
			ItemEntity entity = new ItemEntity(level, x, y, z, back);
			double angle = random.nextDouble() * Math.PI * 2;
			entity.setDeltaMovement(Math.cos(angle) * 0.25, 0.45, Math.sin(angle) * 0.25);
			entity.setDefaultPickUpDelay();
			entity.addTag(TAG);
			level.addFreshEntity(entity);
			level.sendParticles(ParticleTypes.SOUL, x, y, z, 10, 0.3, 0.3, 0.3, 0.02);
		}
		if (thrower.isAlive() && thrower.level() == level && thrower.distanceToSqr(x, y, z) < 48 * 48) {
			WorldUtil.playTo(thrower, ModSounds.WHISPER, x, y, z, 0.8F, 0.6F + random.nextFloat() * 0.2F);
			Compat.actionBar(thrower, Component.translatable("well.herobrine." + key).withStyle(ChatFormatting.DARK_GRAY));
		}
	}

	/** Amit a kút "cserébe" ad: többnyire szemét, néha valami értékes. */
	private static ItemStack gift(RandomSource random, ServerPlayer player) {
		int roll = random.nextInt(100);
		if (roll < 14) return new ItemStack(Items.ROTTEN_FLESH, 1 + random.nextInt(3));
		if (roll < 26) return new ItemStack(Items.BONE, 1 + random.nextInt(3));
		if (roll < 34) return new ItemStack(Items.STRING, 2 + random.nextInt(3));
		if (roll < 40) return new ItemStack(Items.SPIDER_EYE);
		if (roll < 50) return new ItemStack(Items.GOLD_NUGGET, 3 + random.nextInt(6));
		if (roll < 58) return new ItemStack(Items.IRON_NUGGET, 4 + random.nextInt(8));
		if (roll < 64) return new ItemStack(Items.REDSTONE_TORCH);
		if (roll < 70) return new ItemStack(Items.LAPIS_LAZULI, 2 + random.nextInt(5));
		if (roll < 76) return new ItemStack(Items.ENDER_PEARL);
		if (roll < 82) return new ItemStack(Items.EMERALD, 1 + random.nextInt(2));
		if (roll < 87) return new ItemStack(Items.SKELETON_SKULL);
		if (roll < 92) return Books.create(player, random);
		if (roll < 96) return new ItemStack(Items.GOLDEN_APPLE);
		if (roll < 99) return new ItemStack(Items.DIAMOND);
		return new ItemStack(Items.ECHO_SHARD);
	}

	public static void reset() {
		LAST_DOUBLE.clear();
	}

	private Wells() {
	}
}

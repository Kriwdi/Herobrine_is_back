package hu.kriwdi.herobrine.entity.mob;

import hu.kriwdi.herobrine.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Elit szolgák: ritka, erősebb változatok színes aurával és saját zsákmánnyal.
 * - Vérvörös: nagyot üt.        - Azúr: gyors.
 * - Ibolya: szívós, regenerál.  - Arany: páncélos, aranyat és ritka szilánkot ejt.
 * Entitás-címkével jelölve ("hb_elite_N"), így mentéskor megmarad.
 */
public final class Elites {
	public enum Kind {
		CRIMSON(0xC81E1E), AZURE(0x2E8BFF), VIOLET(0x9A3CFF), GOLD(0xF2C230);

		final int color;

		Kind(int color) {
			this.color = color;
		}

		String tag() {
			return "hb_elite_" + ordinal();
		}
	}

	public static Kind of(Mob mob) {
		for (Kind kind : Kind.values()) {
			if (mob.entityTags().contains(kind.tag())) return kind;
		}
		return null;
	}

	/** Természetes vagy építmény-beli spawnoláskor kis eséllyel elit lesz. */
	public static void roll(Mob mob, EntitySpawnReason reason, RandomSource random) {
		if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.STRUCTURE && reason != EntitySpawnReason.CHUNK_GENERATION) return;
		if (random.nextFloat() >= 0.06F) return;
		make(mob, Kind.values()[random.nextInt(Kind.values().length)]);
	}

	public static void make(Mob mob, Kind kind) {
		mob.addTag(kind.tag());
		scale(mob.getAttribute(Attributes.MAX_HEALTH), kind == Kind.VIOLET ? 2.2 : 1.6);
		switch (kind) {
			case CRIMSON -> scale(mob.getAttribute(Attributes.ATTACK_DAMAGE), 1.7);
			case AZURE -> scale(mob.getAttribute(Attributes.MOVEMENT_SPEED), 1.3);
			case GOLD -> {
				AttributeInstance armor = mob.getAttribute(Attributes.ARMOR);
				if (armor != null) armor.setBaseValue(armor.getBaseValue() + 8);
			}
			default -> {
			}
		}
		mob.setHealth(mob.getMaxHealth());
		mob.setCustomName(Component.translatable("entity.herobrine.elite." + kind.name().toLowerCase(java.util.Locale.ROOT),
				mob.getType().getDescription()));
		mob.setCustomNameVisible(false);
		mob.setPersistenceRequired();
	}

	private static void scale(AttributeInstance attribute, double factor) {
		if (attribute != null) attribute.setBaseValue(attribute.getBaseValue() * factor);
	}

	/** Aura és (ibolyánál) regeneráció; aiStep-ből. */
	public static void tick(Mob mob) {
		if (!(mob.level() instanceof ServerLevel level) || mob.tickCount % 8 != 0) return;
		Kind kind = of(mob);
		if (kind == null) return;
		level.sendParticles(new DustParticleOptions(kind.color, 1.3F), mob.getX(), mob.getY() + mob.getBbHeight() * 0.5,
				mob.getZ(), 3, mob.getBbWidth() * 0.5, mob.getBbHeight() * 0.4, mob.getBbWidth() * 0.5, 0.0);
		if (kind == Kind.VIOLET && mob.tickCount % 40 == 0 && mob.getHealth() < mob.getMaxHealth()) mob.heal(1F);
	}

	public static void drops(Mob mob, ServerLevel level) {
		Kind kind = of(mob);
		if (kind == null) return;
		RandomSource random = mob.getRandom();
		mob.spawnAtLocation(level, new ItemStack(ModItems.SHADOWITE_SHARD, 1 + random.nextInt(2)));
		switch (kind) {
			case CRIMSON -> mob.spawnAtLocation(level, new ItemStack(Items.REDSTONE_BLOCK));
			case AZURE -> mob.spawnAtLocation(level, new ItemStack(Items.LAPIS_LAZULI, 6 + random.nextInt(6)));
			case VIOLET -> mob.spawnAtLocation(level, new ItemStack(ModItems.SOUL_CRYSTAL, 1 + random.nextInt(2)));
			case GOLD -> {
				mob.spawnAtLocation(level, new ItemStack(Items.GOLD_INGOT, 3 + random.nextInt(4)));
				if (random.nextFloat() < 0.25F) mob.spawnAtLocation(level, new ItemStack(ModItems.NULL_SHARD));
			}
		}
		if (random.nextFloat() < 0.3F) mob.spawnAtLocation(level, new ItemStack(ModItems.LOST_PAGE));
	}

	private Elites() {
	}
}

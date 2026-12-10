package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Áldozati kút: egy 2x2-es lyuk, körülötte 12 aranyblokk (vagy aranyozott feketekő / nyers arany blokk).
 * A bedobott tárgyakat Herobrine elveszi. Minél értékesebb, annál jobban lecsillapodik.
 * Az értéktelen szemét viszont felbosszantja.
 */
public final class Offerings {
	private static final Map<Item, Float> VALUES = new HashMap<>();

	static {
		VALUES.put(Items.NETHER_STAR, 80F);
		VALUES.put(hu.kriwdi.herobrine.ModItems.BLOOD_SHARD, 15F);
		VALUES.put(Items.BEACON, 90F);
		VALUES.put(Items.ELYTRA, 60F);
		VALUES.put(Items.NETHERITE_BLOCK, 360F);
		VALUES.put(Items.NETHERITE_INGOT, 40F);
		VALUES.put(Items.NETHERITE_SCRAP, 10F);
		VALUES.put(Items.ANCIENT_DEBRIS, 12F);
		VALUES.put(Items.TOTEM_OF_UNDYING, 30F);
		VALUES.put(Items.HEART_OF_THE_SEA, 25F);
		VALUES.put(Items.TRIDENT, 25F);
		VALUES.put(Items.DRAGON_HEAD, 30F);
		VALUES.put(Items.WITHER_SKELETON_SKULL, 15F);
		VALUES.put(Items.DIAMOND_BLOCK, 72F);
		VALUES.put(Items.DIAMOND, 8F);
		VALUES.put(Items.EMERALD_BLOCK, 36F);
		VALUES.put(Items.EMERALD, 4F);
		VALUES.put(Items.GOLD_BLOCK, 13F);
		VALUES.put(Items.GOLD_INGOT, 1.5F);
		VALUES.put(Items.RAW_GOLD, 1F);
		VALUES.put(Items.GOLD_NUGGET, 0.15F);
		VALUES.put(Items.GOLDEN_APPLE, 6F);
		VALUES.put(Items.IRON_BLOCK, 4.5F);
		VALUES.put(Items.IRON_INGOT, 0.5F);
		VALUES.put(Items.LAPIS_BLOCK, 2F);
		VALUES.put(Items.LAPIS_LAZULI, 0.2F);
		VALUES.put(Items.REDSTONE_BLOCK, 1F);
		VALUES.put(Items.AMETHYST_SHARD, 0.3F);
		VALUES.put(Items.ECHO_SHARD, 4F);
		VALUES.put(Items.ENDER_PEARL, 1F);
		VALUES.put(Items.BLAZE_ROD, 1F);
		VALUES.put(Items.GHAST_TEAR, 3F);
		VALUES.put(Items.SHULKER_SHELL, 6F);
		VALUES.put(Items.EXPERIENCE_BOTTLE, 2F);
	}

	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ServerLevel level = player.level();
			List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(20.0, 12.0, 20.0),
					item -> item.isAlive() && item.tickCount > 10);
			for (ItemEntity item : items) {
				int kind = pitKind(level, item.blockPosition());
				if (kind != NONE) {
					offer(level, item, player, kind);
				}
			}
		}
	}

	/** Áldozókút-változatok: arany (bárhol), ősi törmelék / netherit (Nether), purpur (End). */
	public static final int NONE = 0, GOLD = 1, NETHER = 2, END = 3;

	/** Milyen áldozati kút lyukában van a tárgy (legfeljebb 8 blokk mélyen); NONE, ha egyikben sem. */
	private static int pitKind(ServerLevel level, BlockPos start) {
		for (int dy = 0; dy <= 8; dy++) {
			BlockPos cell = start.above(dy);
			if (!isOpen(level, cell)) {
				return NONE;
			}
			int kind = pitTop(level, cell);
			if (kind != NONE) {
				return kind;
			}
		}
		return NONE;
	}

	private static int pitTop(ServerLevel level, BlockPos cell) {
		for (int ox = -1; ox <= 0; ox++) {
			for (int oz = -1; oz <= 0; oz++) {
				int kind = pitAt(level, cell.offset(ox, 0, oz));
				if (kind != NONE) {
					return kind;
				}
			}
		}
		return NONE;
	}

	/** corner: a 2x2 lyuk északnyugati cellája. A keret minden blokkja ugyanabból a változatból kell legyen. */
	private static int pitAt(ServerLevel level, BlockPos corner) {
		int kind = NONE;
		for (int dx = -1; dx <= 2; dx++) {
			for (int dz = -1; dz <= 2; dz++) {
				BlockPos pos = corner.offset(dx, 0, dz);
				boolean inner = dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1;
				if (inner) {
					if (!isOpen(level, pos)) return NONE;
					continue;
				}
				int frame = frameKind(level, level.getBlockState(pos));
				if (frame == NONE || (kind != NONE && frame != kind)) return NONE;
				kind = frame;
			}
		}
		return kind;
	}

	private static boolean isOpen(ServerLevel level, BlockPos pos) {
		return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	private static int frameKind(ServerLevel level, BlockState state) {
		if (state.is(Blocks.GOLD_BLOCK) || state.is(Blocks.RAW_GOLD_BLOCK) || state.is(Blocks.GILDED_BLACKSTONE)) return GOLD;
		if (level.dimension() == Level.NETHER && (state.is(Blocks.ANCIENT_DEBRIS) || state.is(Blocks.NETHERITE_BLOCK))) return NETHER;
		if (level.dimension() == Level.END && (state.is(Blocks.PURPUR_BLOCK) || state.is(Blocks.PURPUR_PILLAR))) return END;
		return NONE;
	}

	private static void offer(ServerLevel level, ItemEntity item, ServerPlayer nearest, int kind) {
		ItemStack stack = item.getItem();
		float value = value(stack);
		Entity owner = item.getOwner();
		// Mindig a dobó kapja a hatást. Dobó nélküli tárgyat (tölcsér, szétesett láda) csak 8 blokkon belül álló játékosnak számolunk.
		ServerPlayer player = owner instanceof ServerPlayer thrower ? thrower
				: nearest.distanceToSqr(item) < 8 * 8 ? nearest : null;
		if (player == null) return;

		level.sendParticles(ParticleTypes.SOUL, item.getX(), item.getY() + 0.3, item.getZ(), 8, 0.3, 0.3, 0.3, 0.03);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, item.getX(), item.getY() + 0.3, item.getZ(), 6, 0.2, 0.2, 0.2, 0.01);
		item.discard();

		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());

		// Árulás: egy másik játékos nevére átnevezett névcédula.
		if (Social.onOffering(level, item, stack, player)) {
			return;
		}

		// Megbocsátási próba, illetve egy Herobrine-kérés teljesítése
		if (Forgiveness.onOffering(level, stack, player, haunt) || Quests.onOffering(level, stack, player, haunt)) {
			data.setDirty();
			return;
		}

		// Az enchantolt aranyalma teljesen kiengeszteli.
		if (stack.is(Items.ENCHANTED_GOLDEN_APPLE) || stack.is(Items.TOTEM_OF_UNDYING)) {
			level.sendParticles(ParticleTypes.END_ROD, item.getX(), item.getY() + 0.5, item.getZ(), 40, 0.5, 1.0, 0.5, 0.05);
			Appeasement.appease(player);
			return;
		}

		if (value <= 0.05F) {
			if (haunt.appeased) {
				Appeasement.offend(player, false);
				return;
			}
			// Szemetet dobtál neki.
			HauntLog.change(player, haunt, 0.5F, "junk");
			data.setDirty();
			level.playSound(null, item.getX(), item.getY(), item.getZ(), ModSounds.STATIC, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.7F);
			player.sendOverlayMessage(Component.translatable("offering.herobrine.insult").withStyle(ChatFormatting.DARK_RED));
			return;
		}

		// Viszonzott ajándék (barátként): gyorsabban mélyül a kötelék.
		FriendStory.onReturnGift(level, player, haunt, value);

		// Csökkenő hozam: egy dobás legfeljebb ~25 szintet ér, és ha sokat adtál mostanában, kevesebbet.
		float reduction = 25F * (1F - (float) Math.exp(-value / 40F));
		reduction /= 1F + haunt.offered / 40F;
		if (haunt.angry) {
			reduction *= 0.6F;
		}
		// Kooperatív rituálé: többen egyszerre.
		reduction *= Social.coop(level, item.blockPosition(), player);
		// Változat-bónuszok: a Nether-kút erősebb és tűzállóságot ad, az End-kút lassú esést és több megnyugvást.
		if (kind == NETHER) {
			reduction *= 1.5F;
			player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 20 * 180, 0));
		} else if (kind == END) {
			reduction *= 1.25F;
			player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 20 * 60, 0));
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, item.getX(), item.getY() + 0.5, item.getZ(), 30, 0.5, 0.8, 0.5, 0.05);
		}
		haunt.offered += value;
		float before = haunt.level();
		if (before > 0F) {
			haunt.setLevel(Math.max(1F, before - reduction));
			HauntLog.note(player, haunt.level() - before, "offering");
		}

		String key = "offering.herobrine.accepted";
		if (value >= 40F) {
			key = "offering.herobrine.pleased";
			if (haunt.angry && level.getRandom().nextFloat() < 0.35F) {
				haunt.angry = false;
				key = "offering.herobrine.forgiven";
			}
		}
		data.setDirty();
		Achievements.award(player, "offering");
		level.playSound(null, item.getX(), item.getY(), item.getZ(), ModSounds.CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.8F);
		player.sendOverlayMessage(Component.translatable(key).withStyle(ChatFormatting.GOLD));
	}

	public static float value(ItemStack stack) {
		Item item = stack.getItem();
		Float known = VALUES.get(item);
		float value;
		if (known != null) {
			value = known;
		} else {
			String id = BuiltInRegistries.ITEM.getKey(item).getPath();
			if (id.contains("netherite")) value = 40F;
			else if (id.contains("diamond")) value = 12F;
			else if (id.contains("emerald")) value = 4F;
			else if (id.contains("golden") || id.contains("gold")) value = 2F;
			else if (id.contains("iron")) value = 0.6F;
			else if (stack.has(DataComponents.JUKEBOX_PLAYABLE)) value = 8F;
			else value = 0F;
		}
		value += enchantValue(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
		value += enchantValue(stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
		return value * stack.getCount();
	}

	private static float enchantValue(ItemEnchantments enchantments) {
		float total = 0F;
		for (var entry : enchantments.entrySet()) {
			total += entry.getIntValue() * 3F;
		}
		return total;
	}

	private Offerings() {
	}
}

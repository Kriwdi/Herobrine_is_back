package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.NullMeter;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * A mod ételei. A Sötétség ételei az egyetlenek, amiktől ott újra töltődik az életerő ("táplált"),
 * és csökkentik a Sötétség-mérőt; a felszíni és a Nether/End ételeknek saját hatásuk van.
 */
public class HerobrineFoodItem extends Item {
	private final String kind;

	public HerobrineFoodItem(Properties properties, String kind) {
		super(properties);
		this.kind = kind;
	}

	private boolean bowl() {
		return kind.equals("glowcap_soup") || kind.equals("sacrificial_feast");
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		ItemStack result = super.finishUsingItem(stack, level, entity);
		if (level instanceof ServerLevel server) effects(server, entity);
		if (bowl() && entity instanceof Player player && !player.getAbilities().instabuild) {
			ItemStack empty = new ItemStack(Items.BOWL);
			if (result.isEmpty()) return empty;
			if (!player.getInventory().add(empty)) Compat.drop(player, empty);
		}
		return result;
	}

	private void effects(ServerLevel level, LivingEntity entity) {
		ServerPlayer player = entity instanceof ServerPlayer sp ? sp : null;
		PlayerHaunt haunt = player == null ? null : HauntData.get(level.getServer()).player(player.getUUID());
		switch (kind) {
			case "glowcap_soup" -> {
				entity.heal(2.0F);
				if (player != null) {
					DarkStruggle.nourish(player, 60);
					haunt.darkness = Math.max(0, haunt.darkness - 40);
				}
			}
			case "lantern_fish_fillet" -> {
				if (entity.getRandom().nextFloat() < 0.3F) entity.addEffect(new MobEffectInstance(Compat.NAUSEA, 200, 0));
				if (player != null) DarkStruggle.nourish(player, 10);
			}
			case "cooked_lantern_fish" -> {
				entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 20, 0));
				if (player != null) DarkStruggle.nourish(player, 45);
			}
			case "heartstone_pie" -> {
				entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 10, 1));
				if (player != null) {
					DarkStruggle.nourish(player, 120);
					haunt.darkness = Math.max(0, haunt.darkness - 80);
				}
			}
			case "crystal_tonic" -> {
				entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 180, 0));
				level.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + 1, entity.getZ(), 20, 0.4, 0.6, 0.4, 0.02);
				if (player != null) {
					DarkStruggle.nourish(player, 30);
					haunt.darkness = 0;
				}
			}
			case "white_fruit" -> {
				// Fehér, mint az ő szeme: egy ideig látsz a sötétben, de ő is észrevesz.
				entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 30, 0));
				if (haunt != null && !haunt.appeased) haunt.add(1.0F);
			}
			case "blessed_bread" -> {
				entity.heal(2.0F);
				// Három percig nem jelenhet meg a közeledben.
				if (haunt != null) haunt.lastAppearTick = level.getServer().getTickCount() + 20L * 180;
				level.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + 1.2, entity.getZ(), 10, 0.3, 0.4, 0.3, 0.01);
			}
			case "sacrificial_feast" -> {
				entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 5, 0));
				if (haunt != null) haunt.add(-5.0F);
			}
			case "ashen_roast" -> {
				entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 30, 0));
				entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 20, 0));
			}
			case "void_fruit" -> {
				if (player != null) {
					NullMeter.add(player, 4.0F);
					for (int i = 0; i < 12; i++) {
						int x = player.getBlockX() + player.getRandom().nextInt(17) - 8, z = player.getBlockZ() + player.getRandom().nextInt(17) - 8;
						BlockPos to = WorldUtil.findGround(level, x, player.getBlockY() + 4, z, 8);
						if (to == null) continue;
						level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 30, 0.3, 0.8, 0.3, 0.1);
						Compat.teleport(player, level, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, player.getYRot(), player.getXRot());
						level.playSound(null, to, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.5F);
						break;
					}
				}
			}
			default -> {
			}
		}
		if (haunt != null) HauntData.get(level.getServer()).setDirty();
	}
}

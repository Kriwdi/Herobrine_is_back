package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import hu.kriwdi.herobrine.network.DarknessSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.LightLayer;

/**
 * A Sötétség-mérő: teljes sötétben másodpercenként telik, fényben lassan ürül.
 * Először lassít és gyengít, aztán a sötétség elnyelni kezd (sebez).
 */
public final class DarknessMeter {
	/** Ennyi blokkfény alatt "teljes sötét". */
	public static final int DARK = 3;
	/** Ennyitől már ürül a mérő. */
	public static final int LIT = 8;

	public static int slowAt() {
		return Math.max(5, Math.round(HerobrineConfig.get().darknessSlowSeconds * HerobrineConfig.get().presetDarkness()));
	}

	public static int damageAt() {
		return Math.max(slowAt() + 5, Math.round(HerobrineConfig.get().darknessDamageSeconds * HerobrineConfig.get().presetDarkness()));
	}

	public static void tick(ServerPlayer player, PlayerHaunt haunt) {
		boolean inside = Darkness.isIn(player.level()) && player.isAlive() && !player.isCreative() && !player.isSpectator();
		if (!inside) {
			if (haunt.darkness != 0 || haunt.darknessShown) {
				haunt.darkness = player.isAlive() ? Math.max(0, haunt.darkness - 10) : 0;
				haunt.darknessShown = Darkness.isIn(player.level());
				sync(player, Darkness.isIn(player.level()) ? haunt.darkness : -1, false);
			}
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		int light = level.getBrightness(LightLayer.BLOCK, BlockPos.containing(player.getEyePosition()));
		light = Math.max(light, level.getBrightness(LightLayer.BLOCK, player.blockPosition()));
		if (player.getMainHandItem().is(Darkness.HANDHELD_LIGHTS) || player.getOffhandItem().is(Darkness.HANDHELD_LIGHTS)
				|| !hu.kriwdi.herobrine.item.SoulLightLanternItem.litLantern(player).isEmpty()) {
			light = Math.max(light, 10);
		}
		int slow = slowAt(), damage = damageAt();
		int before = haunt.darkness;
		boolean armored = NightstoneArmor.fullSet(player);
		if (light <= DARK) {
			if ((!armored || player.tickCount % 40 < 20) && player.getRandom().nextInt(5) >= Enchants.innerLight(player)
					&& player.getRandom().nextFloat() >= SideQuests.resist(haunt)) haunt.darkness = Math.min(damage + 60, haunt.darkness + 1);
		} else if (light >= LIT) {
			haunt.darkness = Math.max(0, haunt.darkness - 2);
		} else if (player.tickCount % 40 < 20) {
			haunt.darkness = Math.max(0, haunt.darkness - 1);
		}
		int value = haunt.darkness;
		if (value >= slow) {
			boolean deep = value >= (slow + damage) / 2;
			player.addEffect(new MobEffectInstance(Compat.SLOWNESS, 50, deep ? 1 : 0, true, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0, true, false, true));
			if (deep) player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false, false));
			if (before < slow) WorldUtil.playTo(player, ModSounds.WHISPER, 0.7F, 0.6F);
		}
		if (value >= damage) {
			if (value % 2 == 0) Compat.hurt(player, Compat.darknessDamage(level), 2.0F);
			if (value % 6 == 0) WorldUtil.playTo(player, ModSounds.HEARTBEAT, 0.8F, 0.7F);
		}
		haunt.darknessShown = true;
		sync(player, value, light >= LIT);
	}

	private static void sync(ServerPlayer player, int value, boolean lit) {
		if (ServerPlayNetworking.canSend(player, DarknessSyncPayload.TYPE)) {
			ServerPlayNetworking.send(player, new DarknessSyncPayload(value, slowAt(), damageAt(), lit));
		}
	}

	private DarknessMeter() {
	}
}

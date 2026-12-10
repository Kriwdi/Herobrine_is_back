package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.haunt.Achievements;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Optional;

/**
 * Sápadt kereskedő: fehér szemű vándorkereskedő, csak éjjel. Elveszett lapokat, sablonokat és ritka holmikat árul,
 * de minden vásárlás után Herobrine haragja nő. Hajnalban szó nélkül eltűnik.
 */
public class PaleTraderEntity extends WanderingTrader {
	public PaleTraderEntity(EntityType<? extends WanderingTrader> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		// Nem iszik láthatatlansági italt: éjjel is látni kell, hogy fehér a szeme.
		this.goalSelector.removeAllGoals(goal -> goal instanceof net.minecraft.world.entity.ai.goal.UseItemGoal);
	}

	/** Megjelenés egy véletlen játékos közelében (ha még nincs kereskedő). */
	public static void trySpawn(ServerLevel level) {
		if (level.players().isEmpty()) return;
		ServerPlayer player = level.players().get(level.getRandom().nextInt(level.players().size()));
		if (player.isSpectator() || !level.getEntitiesOfClass(PaleTraderEntity.class, player.getBoundingBox().inflate(256.0)).isEmpty()) return;
		double a = level.getRandom().nextDouble() * Math.PI * 2, r = 20 + level.getRandom().nextDouble() * 16;
		int x = (int) (player.getX() + Math.cos(a) * r), z = (int) (player.getZ() + Math.sin(a) * r);
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		BlockPos pos = new BlockPos(x, y, z);
		if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above()) || !level.getFluidState(pos.below()).isEmpty()) return;
		spawnAt(level, pos);
	}

	public static PaleTraderEntity spawnAt(ServerLevel level, BlockPos pos) {
		PaleTraderEntity trader = Compat.create(ModEntities.PALE_TRADER, level);
		if (trader == null) return null;
		Compat.snap(trader, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360F, 0F);
		trader.setDespawnDelay(20 * 60 * 6);
		level.addFreshEntity(trader);
		level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 20, 0.3, 0.6, 0.3, 0.02);
		return trader;
	}

	/** A kínálat: emeraldért és lélekkristályért. */
	protected void fillOffers() {
		MerchantOffers offers = this.getOffers();
		offers.clear();
		offers.add(offer(new ItemCost(Items.EMERALD, 6), null, new ItemStack(ModItems.LOST_PAGE), 3));
		offers.add(offer(new ItemCost(Items.EMERALD, 12), new ItemCost(ModItems.SOUL_CRYSTAL, 2), new ItemStack(ModItems.SOUL_LIGHT_LANTERN), 1));
		offers.add(offer(new ItemCost(Items.EMERALD, 4), null, new ItemStack(ModItems.SOUL_CRYSTAL, 2), 4));
		offers.add(offer(new ItemCost(Items.EMERALD, 8), null, new ItemStack(ModItems.SHADOWITE_SHARD, 2), 3));
		offers.add(offer(new ItemCost(Items.EMERALD, 10), null, new ItemStack(ModItems.WHITE_EYE), 1));
		offers.add(offer(new ItemCost(Items.EMERALD, 32), new ItemCost(ModItems.SOUL_CRYSTAL, 8), new ItemStack(ModItems.NULLITE_UPGRADE_SMITHING_TEMPLATE), 1));
		offers.add(offer(new ItemCost(Items.EMERALD, 24), new ItemCost(Items.ENDER_EYE, 4), new ItemStack(DarkBlocks.DARKNESS_KEY), 1));
		offers.add(offer(new ItemCost(Items.EMERALD, 16), null, new ItemStack(ModItems.FORGOTTEN_MAP), 1));
	}

	private static MerchantOffer offer(ItemCost cost, ItemCost second, ItemStack result, int uses) {
		return new MerchantOffer(cost, Optional.ofNullable(second), result, 0, uses, 0, 0.05F);
	}

	@Override
	protected void updateTrades(ServerLevel level) {
		fillOffers();
	}

	/** Minden vásárlás haragot szít. */
	@Override
	protected void rewardTradeXp(MerchantOffer offer) {
		Player customer = this.getTradingPlayer();
		if (customer instanceof ServerPlayer player && this.level() instanceof ServerLevel level) {
			PlayerHaunt haunt = HauntData.get(level.getServer()).player(player.getUUID());
			hu.kriwdi.herobrine.haunt.HauntLog.change(player, haunt, 4.0F, "trader");
			HauntData.get(level.getServer()).setDirty();
			Compat.actionBar(player, Component.translatable("entity.herobrine.pale_trader.deal").withStyle(ChatFormatting.DARK_RED));
			Achievements.award(player, "bad_bargain");
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level && this.tickCount % 20 == 0) {
			long t = Compat.dayTime(level) % 24000L;
			if (t < 13000 || t > 23000) {
				level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1, this.getZ(), 25, 0.3, 0.7, 0.3, 0.02);
				this.discard();
			}
		}
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 128.0 * 128.0;
	}
}

package hu.kriwdi.herobrine;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.command.HerobrineCommand;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.Altar;
import hu.kriwdi.herobrine.haunt.HauntDirector;
import hu.kriwdi.herobrine.haunt.Scheduler;
import hu.kriwdi.herobrine.world.ModFeatures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HerobrineMod implements ModInitializer {
	public static final String MOD_ID = "herobrine";
	public static final Logger LOGGER = LoggerFactory.getLogger("Herobrine");

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		HerobrineConfig.load();
		ModSounds.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModFeatures.init();
		hu.kriwdi.herobrine.world.ModSpawns.init();
		Corruption.init();
		hu.kriwdi.herobrine.corruption.Exorcism.init();
		hu.kriwdi.herobrine.darkness.SideQuests.init();
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(
				hu.kriwdi.herobrine.network.HauntSyncPayload.TYPE, hu.kriwdi.herobrine.network.HauntSyncPayload.CODEC);
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(
				hu.kriwdi.herobrine.network.StarePayload.TYPE, hu.kriwdi.herobrine.network.StarePayload.CODEC);
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(
				hu.kriwdi.herobrine.network.JournalPayload.TYPE, hu.kriwdi.herobrine.network.JournalPayload.CODEC);
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(
				hu.kriwdi.herobrine.network.WatcherPayload.TYPE, hu.kriwdi.herobrine.network.WatcherPayload.CODEC);
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(
				hu.kriwdi.herobrine.network.HauntLogPayload.TYPE, hu.kriwdi.herobrine.network.HauntLogPayload.CODEC);
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(
				hu.kriwdi.herobrine.network.DarknessSyncPayload.TYPE, hu.kriwdi.herobrine.network.DarknessSyncPayload.CODEC);
		hu.kriwdi.herobrine.darkness.Darkness.init();
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, srv) -> {
			hu.kriwdi.herobrine.darkness.NightstoneArmor.forget(handler.player);
			hu.kriwdi.herobrine.darkness.Darkness.forget(handler.player);
		});

		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.OldWorld::onUseBlock);
		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.MirrorWorld::onUseBlock);
		UseBlockCallback.EVENT.register(Altar::onUseBlock);
		// Az álomban nem lehet építeni és bontani; aki ott "meghalna", felriad.
		UseBlockCallback.EVENT.register((player, world, hand, hit) ->
				hu.kriwdi.herobrine.haunt.Dreams.isIn(world) && !player.isCreative() && player.getItemInHand(hand).getItem() instanceof net.minecraft.world.item.BlockItem
						? net.minecraft.world.InteractionResult.FAIL : net.minecraft.world.InteractionResult.PASS);
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
				!hu.kriwdi.herobrine.haunt.Dreams.isIn(world) || player.isCreative());
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (entity instanceof net.minecraft.server.level.ServerPlayer sp && hu.kriwdi.herobrine.haunt.Dreams.isIn(sp.level())) {
				sp.setHealth(2.0F);
				hu.kriwdi.herobrine.haunt.Dreams.wake(sp, false);
				return false;
			}
			return true;
		});
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, srv) ->
				{ hu.kriwdi.herobrine.haunt.Dreams.onJoin(handler.player); hu.kriwdi.herobrine.haunt.OldWorld.onJoin(handler.player); hu.kriwdi.herobrine.haunt.MirrorWorld.onJoin(handler.player); });
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
			if (blockEntity instanceof hu.kriwdi.herobrine.block.ShadowChestBlockEntity chest && !chest.canBreak(player)) {
				if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
					hu.kriwdi.herobrine.compat.Compat.actionBar(sp, net.minecraft.network.chat.Component.translatable("block.herobrine.shadow_chest.locked", chest.ownerName())
							.withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
				}
				return false;
			}
			return true;
		});
		hu.kriwdi.herobrine.world.BiomeBlocks.init();
		hu.kriwdi.herobrine.world.HerobrineBiomes.init();
		hu.kriwdi.herobrine.world.HeroStructures.init();
		hu.kriwdi.herobrine.world.MegaStructures.init();
		hu.kriwdi.herobrine.world.feature.darkness.Blueprints.init();
		// Az Üvegkolosszus visszaveri a lövedékeket.
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) ->
				!(entity instanceof hu.kriwdi.herobrine.entity.dark.TheDarkness darkness && darkness.tryDespair()));
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity instanceof hu.kriwdi.herobrine.entity.dark.Guardians.GlassColossus colossus && colossus.reflect(source))
				&& !(entity instanceof hu.kriwdi.herobrine.entity.dark.TheDarkness darkness && !darkness.vulnerable(source)));
		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.NullAltar::onUseBlock);
		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.Rituals::onUseBlock);
		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.item.NulliteTools::onUseBlock);
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register(hu.kriwdi.herobrine.item.NulliteTools::beforeBreak);
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register(hu.kriwdi.herobrine.item.NulliteTools::afterBreak);
		hu.kriwdi.herobrine.haunt.Rituals.companionHook = hu.kriwdi.herobrine.entity.SoulCompanionEntity::summon;
		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.Phenomena::onUseBlock);
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) ->
				hu.kriwdi.herobrine.haunt.Phenomena.onBlockBreak(world, player, pos, state));
		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.Lurkers::onUseBlock);
		net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.Lurkers::onAttackBlock);
		UseBlockCallback.EVENT.register(hu.kriwdi.herobrine.haunt.LootWatcher::onUseBlock);
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			hu.kriwdi.herobrine.haunt.Friendship.onWolfDeath(entity);
			if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
				hu.kriwdi.herobrine.entity.HerobrineBossEntity.onPlayerDeath(player);
				hu.kriwdi.herobrine.haunt.Social.onDeath(player);
				hu.kriwdi.herobrine.haunt.Forgiveness.onDeath(player);
				hu.kriwdi.herobrine.haunt.Siege.onDeath(player);
				hu.kriwdi.herobrine.haunt.Lurkers.onPlayerDeath(player);
				hu.kriwdi.herobrine.haunt.Standing.onDeath(player);
			}
			if ((entity instanceof hu.kriwdi.herobrine.entity.HeroMob || Corruption.hasWhiteEyes(entity))
					&& source.getEntity() instanceof net.minecraft.server.level.ServerPlayer killer) {
				if (hu.kriwdi.herobrine.haunt.Appeasement.isAppeased(killer)) {
					if (!hu.kriwdi.herobrine.haunt.Quests.excuses(killer, entity)) hu.kriwdi.herobrine.haunt.Appeasement.offend(killer, false);
				} else if (!entity.entityTags().contains(Corruption.TAG_POSSESSED)) {
					// A szolgái megölése feldühíti (a megszállt mob kiűzése viszont csillapít).
					hu.kriwdi.herobrine.haunt.HauntData data = hu.kriwdi.herobrine.haunt.HauntData.get(killer.level().getServer());
					if (killer.level().dimension() == net.minecraft.world.level.Level.END) hu.kriwdi.herobrine.haunt.NullMeter.add(killer, 1.5F);
					else if (!hu.kriwdi.herobrine.darkness.Darkness.clean(killer.level())) hu.kriwdi.herobrine.haunt.HauntLog.change(killer, data.player(killer.getUUID()), 1.0F, "kill");
					data.setDirty();
				}
			}
		});
		// Enchantok és az éjkő képességei
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			hu.kriwdi.herobrine.darkness.Enchants.onHit(entity, source);
			return !(entity instanceof net.minecraft.server.level.ServerPlayer sp && hu.kriwdi.herobrine.darkness.NightstonePowers.dodge(sp, source));
		});
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) ->
				!(entity instanceof net.minecraft.server.level.ServerPlayer sp && hu.kriwdi.herobrine.darkness.NightstonePowers.secondLife(sp)));
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register(hu.kriwdi.herobrine.darkness.Enchants::onKill);
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register(hu.kriwdi.herobrine.haunt.BloodMoon::onDeath);
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> hu.kriwdi.herobrine.haunt.Lurkers.onCopyDeath(entity));
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) ->
				hu.kriwdi.herobrine.darkness.NightstonePowers.afterBreak(world, player, pos, state));
		net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, world, hand) -> hu.kriwdi.herobrine.darkness.NightstonePowers.useItem(player, hand)
				? net.minecraft.world.InteractionResult.SUCCESS : net.minecraft.world.InteractionResult.PASS);
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> hand == net.minecraft.world.InteractionHand.MAIN_HAND
				&& hu.kriwdi.herobrine.darkness.NightstonePowers.till(player, world, hit.getBlockPos())
				? net.minecraft.world.InteractionResult.SUCCESS : net.minecraft.world.InteractionResult.PASS);
		ServerTickEvents.END_SERVER_TICK.register(hu.kriwdi.herobrine.darkness.LightArrowItem::tick);
		ServerTickEvents.END_SERVER_TICK.register(HauntDirector::tick);
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer killer && !(entity instanceof net.minecraft.server.level.ServerPlayer)) {
				hu.kriwdi.herobrine.haunt.Quests.onKill(entity, killer);
				hu.kriwdi.herobrine.haunt.Lurkers.onKill(entity, killer);
				hu.kriwdi.herobrine.haunt.Standing.onKill(entity, killer);
				hu.kriwdi.herobrine.haunt.Lurkers.onCollectorDeath(entity, killer);
				if (hu.kriwdi.herobrine.compat.Compat.tags(entity).contains(hu.kriwdi.herobrine.entity.mob.GateWarden.TAG)) {
					hu.kriwdi.herobrine.haunt.Achievements.award(killer, "gatebreaker");
				}
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(hu.kriwdi.herobrine.world.Arena::serverTick);
		ServerTickEvents.END_SERVER_TICK.register(hu.kriwdi.herobrine.haunt.Phenomena::tick);
		ServerTickEvents.END_SERVER_TICK.register(hu.kriwdi.herobrine.haunt.Friendship::tick);
		ServerTickEvents.END_SERVER_TICK.register(hu.kriwdi.herobrine.haunt.Whispers::tick);
		net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents.START_SLEEPING.register(hu.kriwdi.herobrine.haunt.Nightmares::onSleep);
		net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents.STOP_SLEEPING.register(hu.kriwdi.herobrine.haunt.Nightmares::onWake);
		ServerLifecycleEvents.SERVER_STARTING.register(NamespaceMigration::migrateWorld);
		hu.kriwdi.herobrine.haunt.EchoChat.init();
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			Scheduler.clear();
			HauntDirector.reset();
			Corruption.reset();
			hu.kriwdi.herobrine.haunt.FriendStory.reset();
			hu.kriwdi.herobrine.haunt.VoidFishing.reset();
			hu.kriwdi.herobrine.haunt.Seasons.reset();
			hu.kriwdi.herobrine.haunt.Lurkers.reset();
			hu.kriwdi.herobrine.haunt.OldWorld.reset();
			hu.kriwdi.herobrine.haunt.Standing.reset();
			hu.kriwdi.herobrine.haunt.MirrorWorld.reset();
			hu.kriwdi.herobrine.haunt.FogWalkers.reset();
			hu.kriwdi.herobrine.corruption.Exorcism.reset();
			hu.kriwdi.herobrine.entity.HerobrineBossEntity.reset();
			hu.kriwdi.herobrine.world.Arena.reset();
			hu.kriwdi.herobrine.haunt.Phenomena.reset();
			hu.kriwdi.herobrine.haunt.Friendship.reset();
			hu.kriwdi.herobrine.haunt.Nightmares.reset();
			hu.kriwdi.herobrine.haunt.Wells.reset();
			hu.kriwdi.herobrine.haunt.Forgiveness.reset();
			hu.kriwdi.herobrine.haunt.Siege.reset();
			hu.kriwdi.herobrine.haunt.NullPresence.reset();
			hu.kriwdi.herobrine.darkness.DarkStruggle.reset();
			hu.kriwdi.herobrine.haunt.NullFight.reset();
			hu.kriwdi.herobrine.haunt.BloodMoon.reset();
			hu.kriwdi.herobrine.haunt.Omens.reset();
			hu.kriwdi.herobrine.haunt.Dreams.reset();
			hu.kriwdi.herobrine.entity.NullBossEntity.reset();
			hu.kriwdi.herobrine.haunt.Whispers.reset();
			hu.kriwdi.herobrine.haunt.Memory.reset();
			hu.kriwdi.herobrine.haunt.Social.reset();
			hu.kriwdi.herobrine.haunt.Tension.reset();
			hu.kriwdi.herobrine.haunt.Moods.reset();
			hu.kriwdi.herobrine.haunt.Reactions.reset();
			hu.kriwdi.herobrine.haunt.SkyTricks.reset();
			hu.kriwdi.herobrine.haunt.Deserter.reset();
			hu.kriwdi.herobrine.command.CrowMail.reset();
			hu.kriwdi.herobrine.haunt.Watchtowers.reset();
			hu.kriwdi.herobrine.haunt.Labyrinths.reset();
			hu.kriwdi.herobrine.haunt.CandleCircles.reset();
			hu.kriwdi.herobrine.haunt.CursedItems.reset();
			hu.kriwdi.herobrine.darkness.Darkness.reset();
			hu.kriwdi.herobrine.darkness.NightstonePowers.reset();
			hu.kriwdi.herobrine.entity.mob.GateWarden.reset();
		});
		SmokeTest.init();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				{
					HerobrineCommand.register(dispatcher);
					hu.kriwdi.herobrine.command.CrowMail.register(dispatcher);
				});

		LOGGER.info("Herobrine has returned.");
	}
}

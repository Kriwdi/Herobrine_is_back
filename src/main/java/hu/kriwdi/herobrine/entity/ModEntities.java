package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.mob.CrawlerEntity;
import hu.kriwdi.herobrine.entity.mob.ExecutionerEntity;
import hu.kriwdi.herobrine.entity.mob.HauntedMinerEntity;
import hu.kriwdi.herobrine.entity.mob.KnightEntity;
import hu.kriwdi.herobrine.entity.mob.LostSoulEntity;
import hu.kriwdi.herobrine.entity.mob.ShadeEntity;
import hu.kriwdi.herobrine.entity.mob.StalkerEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final EntityType<HerobrineEntity> HEROBRINE = register("herobrine",
			EntityType.Builder.of(HerobrineEntity::new, MobCategory.MONSTER)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.fireImmune()
					.clientTrackingRange(16));

	public static final EntityType<CultistEntity> CULTIST = register("cultist",
			EntityType.Builder.of(CultistEntity::new, MobCategory.MONSTER)
					.sized(0.6F, 1.95F)
					.eyeHeight(1.62F)
					.clientTrackingRange(8));

	public static final EntityType<HerobrineBossEntity> HEROBRINE_BOSS = register("herobrine_boss",
			EntityType.Builder.of(HerobrineBossEntity::new, MobCategory.MONSTER)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.fireImmune()
					.clientTrackingRange(16));

	// --- Herobrine szolgái (gyengétől az erősig) ---
	public static final EntityType<ShadeEntity> SHADE = register("shade",
			EntityType.Builder.of(ShadeEntity::new, MobCategory.MONSTER).sized(0.4F, 1.1F).eyeHeight(0.95F).clientTrackingRange(8));
	public static final EntityType<CrawlerEntity> CRAWLER = register("crawler",
			EntityType.Builder.of(CrawlerEntity::new, MobCategory.MONSTER).sized(0.9F, 0.6F).eyeHeight(0.4F).clientTrackingRange(8));
	public static final EntityType<HauntedMinerEntity> HAUNTED_MINER = register("haunted_miner",
			EntityType.Builder.of(HauntedMinerEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(8));
	public static final EntityType<KnightEntity> KNIGHT = register("knight",
			EntityType.Builder.of(KnightEntity::new, MobCategory.MONSTER).sized(0.7F, 2.1F).eyeHeight(1.8F).fireImmune().clientTrackingRange(10));
	public static final EntityType<ExecutionerEntity> EXECUTIONER = register("executioner",
			EntityType.Builder.of(ExecutionerEntity::new, MobCategory.MONSTER).sized(1.1F, 3.3F).eyeHeight(2.9F).fireImmune().clientTrackingRange(12));
	public static final EntityType<StalkerEntity> STALKER = register("stalker",
			EntityType.Builder.of(StalkerEntity::new, MobCategory.MONSTER).sized(0.55F, 2.5F).eyeHeight(2.3F).clientTrackingRange(10));
	public static final EntityType<LostSoulEntity> LOST_SOUL = register("lost_soul",
			EntityType.Builder.of(LostSoulEntity::new, MobCategory.AMBIENT).sized(0.45F, 1.3F).eyeHeight(1.1F).clientTrackingRange(8));

	// --- Csak a Netherben élő szolgák ---
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.nether.CinderWraithEntity> CINDER_WRAITH = register("cinder_wraith",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.nether.CinderWraithEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).eyeHeight(1.6F).fireImmune().clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.nether.AshCrawlerEntity> ASH_CRAWLER = register("ash_crawler",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.nether.AshCrawlerEntity::new, MobCategory.MONSTER).sized(0.9F, 0.6F).eyeHeight(0.4F).fireImmune().clientTrackingRange(8));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.nether.BoneRiderEntity> BONE_RIDER = register("bone_rider",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.nether.BoneRiderEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.62F).fireImmune().clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.nether.BasaltGolemEntity> BASALT_GOLEM = register("basalt_golem",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.nether.BasaltGolemEntity::new, MobCategory.MONSTER).sized(1.2F, 3.1F).eyeHeight(2.7F).fireImmune().clientTrackingRange(10));

	public static final EntityType<hu.kriwdi.herobrine.entity.mob.BoneCollectorEntity> BONE_COLLECTOR = register("bone_collector",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.BoneCollectorEntity::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(10));

	// --- Csak az Endben (Null ébredése után) ---
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.end.NullEntity> NULL = register("null",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.end.NullEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(16));
	public static final EntityType<NullBossEntity> NULL_BOSS = register("null_boss",
			EntityType.Builder.of(NullBossEntity::new, MobCategory.MONSTER).sized(0.7F, 2.4F).eyeHeight(2.1F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.end.GlitchEntity> GLITCH = register("glitch",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.end.GlitchEntity::new, MobCategory.MONSTER).sized(0.4F, 1.0F).eyeHeight(0.85F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.end.DeletedEntity> DELETED = register("deleted",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.end.DeletedEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).eyeHeight(1.6F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.end.VoidWalkerEntity> VOID_WALKER = register("void_walker",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.end.VoidWalkerEntity::new, MobCategory.MONSTER).sized(0.6F, 2.8F).eyeHeight(2.5F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.end.FragmentEntity> FRAGMENT = register("fragment",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.end.FragmentEntity::new, MobCategory.MONSTER).sized(0.5F, 1.3F).eyeHeight(1.0F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.mob.end.SentinelEntity> NULL_SENTINEL = register("null_sentinel",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.mob.end.SentinelEntity::new, MobCategory.MONSTER).sized(0.9F, 2.9F).eyeHeight(2.6F).clientTrackingRange(10));

	public static final EntityType<ShadowCrowEntity> SHADOW_CROW = register("shadow_crow",
			EntityType.Builder.of(ShadowCrowEntity::new, MobCategory.CREATURE).sized(0.5F, 0.55F).eyeHeight(0.45F).clientTrackingRange(10));
	public static final EntityType<TwistedVillagerEntity> TWISTED_VILLAGER = register("twisted_villager",
			EntityType.Builder.of(TwistedVillagerEntity::new, MobCategory.MISC).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));
	public static final EntityType<PaleTraderEntity> PALE_TRADER = register("pale_trader",
			EntityType.Builder.of(PaleTraderEntity::new, MobCategory.MISC).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightMoth> LIGHT_MOTH = register("light_moth",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightMoth::new, MobCategory.AMBIENT).sized(0.6F, 0.4F).eyeHeight(0.2F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.LanternFish> LANTERN_FISH = register("lantern_fish",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.LanternFish::new, MobCategory.WATER_AMBIENT).sized(0.6F, 0.6F).eyeHeight(0.3F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.ShadowWolf> SHADOW_WOLF = register("shadow_wolf",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.ShadowWolf::new, MobCategory.MONSTER).sized(0.9F, 1.15F).eyeHeight(0.9F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.WatchingEye> WATCHING_EYE = register("watching_eye",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.WatchingEye::new, MobCategory.MONSTER).sized(0.9F, 1.6F).eyeHeight(1.2F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.AshWanderer> ASH_WANDERER = register("ash_wanderer",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.AshWanderer::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.7F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.GlassSpider> GLASS_SPIDER = register("glass_spider",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.GlassSpider::new, MobCategory.MONSTER).sized(1.3F, 0.8F).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.HeartLeech> HEART_LEECH = register("heart_leech",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.HeartLeech::new, MobCategory.MONSTER).sized(0.5F, 0.4F).eyeHeight(0.2F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.GhostCitizen> GHOST_CITIZEN = register("ghost_citizen",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.GhostCitizen::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.7F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.BoneScorpion> BONE_SCORPION = register("bone_scorpion",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.BoneScorpion::new, MobCategory.MONSTER).sized(1.2F, 0.8F).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.AbyssEel> ABYSS_EEL = register("abyss_eel",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.AbyssEel::new, MobCategory.MONSTER).sized(0.6F, 0.5F).eyeHeight(0.3F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.Mute> MUTE = register("mute",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.Mute::new, MobCategory.MONSTER).sized(0.7F, 2.9F).eyeHeight(2.7F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.Barkguard> BARKGUARD = register("barkguard",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.Barkguard::new, MobCategory.MONSTER).sized(1.3F, 3.2F).eyeHeight(2.6F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.SpikedFloater> SPIKED_FLOATER = register("spiked_floater",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.SpikedFloater::new, MobCategory.MONSTER).sized(1.0F, 1.0F).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightEater> LIGHT_EATER = register("light_eater",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightEater::new, MobCategory.CREATURE).sized(0.8F, 0.6F).eyeHeight(0.4F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightHunter> LIGHT_HUNTER = register("light_hunter",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightHunter::new, MobCategory.MONSTER).sized(0.8F, 1.6F).eyeHeight(1.3F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.Echo> ECHO = register("echo",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.Echo::new, MobCategory.MONSTER).sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.DarkCreatures.NightStrider> NIGHT_STRIDER = register("night_strider",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.DarkCreatures.NightStrider::new, MobCategory.CREATURE).sized(1.4F, 2.5F).eyeHeight(2.2F).clientTrackingRange(10));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.AshShepherd> ASH_SHEPHERD = register("ash_shepherd",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.AshShepherd::new, MobCategory.MONSTER).sized(1.25F, 4.25F).eyeHeight(3.75F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.ThousandEyed> THOUSAND_EYED = register("thousand_eyed",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.ThousandEyed::new, MobCategory.MONSTER).sized(3.06F, 3.06F).eyeHeight(1.53F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.GlassColossus> GLASS_COLOSSUS = register("glass_colossus",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.GlassColossus::new, MobCategory.MONSTER).sized(2.70F, 5.13F).eyeHeight(4.46F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.BeatingHeart> BEATING_HEART = register("beating_heart",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.BeatingHeart::new, MobCategory.MONSTER).sized(3.00F, 3.60F).eyeHeight(1.80F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.LastKing> LAST_KING = register("last_king",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.LastKing::new, MobCategory.MONSTER).sized(1.12F, 3.12F).eyeHeight(2.75F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.BoneWorm> BONE_WORM = register("bone_worm",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.BoneWorm::new, MobCategory.MONSTER).sized(2.88F, 2.34F).eyeHeight(1.44F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.Abyssal> ABYSSAL = register("abyssal",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.Abyssal::new, MobCategory.MONSTER).sized(3.84F, 2.88F).eyeHeight(1.60F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.Guardians.SilentOne> SILENT_ONE = register("silent_one",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.Guardians.SilentOne::new, MobCategory.MONSTER).sized(0.8F, 3.3F).eyeHeight(3.0F).fireImmune().clientTrackingRange(16));
	public static final EntityType<hu.kriwdi.herobrine.entity.dark.TheDarkness> THE_DARKNESS = register("the_darkness",
			EntityType.Builder.of(hu.kriwdi.herobrine.entity.dark.TheDarkness::new, MobCategory.MONSTER).sized(3.0F, 8.0F).eyeHeight(7.0F).fireImmune().clientTrackingRange(16));
	public static final EntityType<SoulOwlEntity> SOUL_OWL = register("soul_owl",
			EntityType.Builder.of(SoulOwlEntity::new, MobCategory.CREATURE).sized(0.5F, 0.8F).eyeHeight(0.65F).clientTrackingRange(10));
	public static final EntityType<SoulCompanionEntity> SOUL_COMPANION = register("soul_companion",
			EntityType.Builder.of(SoulCompanionEntity::new, MobCategory.MISC).sized(0.5F, 0.8F).eyeHeight(0.6F).fireImmune().clientTrackingRange(10));
	public static final EntityType<HolyArrowEntity> HOLY_ARROW = register("holy_arrow",
			EntityType.Builder.<HolyArrowEntity>of(HolyArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));
	public static final EntityType<HolyWaterEntity> HOLY_WATER = register("holy_water",
			EntityType.Builder.<HolyWaterEntity>of(HolyWaterEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10));

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		Identifier id = HerobrineMod.id(name);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, id)));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(HEROBRINE, HerobrineEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CULTIST, CultistEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(HEROBRINE_BOSS, HerobrineBossEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SHADE, ShadeEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRAWLER, CrawlerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(HAUNTED_MINER, HauntedMinerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(KNIGHT, KnightEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(EXECUTIONER, ExecutionerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(STALKER, StalkerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LOST_SOUL, LostSoulEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CINDER_WRAITH, hu.kriwdi.herobrine.entity.mob.nether.CinderWraithEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ASH_CRAWLER, hu.kriwdi.herobrine.entity.mob.nether.AshCrawlerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(BONE_RIDER, hu.kriwdi.herobrine.entity.mob.nether.BoneRiderEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(BASALT_GOLEM, hu.kriwdi.herobrine.entity.mob.nether.BasaltGolemEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(NULL, hu.kriwdi.herobrine.entity.mob.end.NullEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SHADOW_CROW, ShadowCrowEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SOUL_COMPANION, SoulCompanionEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SOUL_OWL, SoulOwlEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(THE_DARKNESS, hu.kriwdi.herobrine.entity.dark.TheDarkness.createAttributes());
		FabricDefaultAttributeRegistry.register(ASH_SHEPHERD, hu.kriwdi.herobrine.entity.dark.Guardians.AshShepherd.createAttributes());
		FabricDefaultAttributeRegistry.register(THOUSAND_EYED, hu.kriwdi.herobrine.entity.dark.Guardians.ThousandEyed.createAttributes());
		FabricDefaultAttributeRegistry.register(GLASS_COLOSSUS, hu.kriwdi.herobrine.entity.dark.Guardians.GlassColossus.createAttributes());
		FabricDefaultAttributeRegistry.register(BEATING_HEART, hu.kriwdi.herobrine.entity.dark.Guardians.BeatingHeart.createAttributes());
		FabricDefaultAttributeRegistry.register(LAST_KING, hu.kriwdi.herobrine.entity.dark.Guardians.LastKing.createAttributes());
		FabricDefaultAttributeRegistry.register(BONE_WORM, hu.kriwdi.herobrine.entity.dark.Guardians.BoneWorm.createAttributes());
		FabricDefaultAttributeRegistry.register(ABYSSAL, hu.kriwdi.herobrine.entity.dark.Guardians.Abyssal.createAttributes());
		FabricDefaultAttributeRegistry.register(SILENT_ONE, hu.kriwdi.herobrine.entity.dark.Guardians.SilentOne.createAttributes());
		FabricDefaultAttributeRegistry.register(TWISTED_VILLAGER, net.minecraft.world.entity.Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.5));
		FabricDefaultAttributeRegistry.register(LIGHT_MOTH, hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightMoth.createAttributes());
		FabricDefaultAttributeRegistry.register(LANTERN_FISH, hu.kriwdi.herobrine.entity.dark.DarkCreatures.LanternFish.createAttributes());
		FabricDefaultAttributeRegistry.register(SHADOW_WOLF, hu.kriwdi.herobrine.entity.dark.DarkCreatures.ShadowWolf.createAttributes());
		FabricDefaultAttributeRegistry.register(WATCHING_EYE, hu.kriwdi.herobrine.entity.dark.DarkCreatures.WatchingEye.createAttributes());
		FabricDefaultAttributeRegistry.register(ASH_WANDERER, hu.kriwdi.herobrine.entity.dark.DarkCreatures.AshWanderer.createAttributes());
		FabricDefaultAttributeRegistry.register(GLASS_SPIDER, hu.kriwdi.herobrine.entity.dark.DarkCreatures.GlassSpider.createAttributes());
		FabricDefaultAttributeRegistry.register(HEART_LEECH, hu.kriwdi.herobrine.entity.dark.DarkCreatures.HeartLeech.createAttributes());
		FabricDefaultAttributeRegistry.register(GHOST_CITIZEN, hu.kriwdi.herobrine.entity.dark.DarkCreatures.GhostCitizen.createAttributes());
		FabricDefaultAttributeRegistry.register(BONE_SCORPION, hu.kriwdi.herobrine.entity.dark.DarkCreatures.BoneScorpion.createAttributes());
		FabricDefaultAttributeRegistry.register(ABYSS_EEL, hu.kriwdi.herobrine.entity.dark.DarkCreatures.AbyssEel.createAttributes());
		FabricDefaultAttributeRegistry.register(MUTE, hu.kriwdi.herobrine.entity.dark.DarkCreatures.Mute.createAttributes());
		FabricDefaultAttributeRegistry.register(BARKGUARD, hu.kriwdi.herobrine.entity.dark.DarkCreatures.Barkguard.createAttributes());
		FabricDefaultAttributeRegistry.register(SPIKED_FLOATER, hu.kriwdi.herobrine.entity.dark.DarkCreatures.SpikedFloater.createAttributes());
		FabricDefaultAttributeRegistry.register(LIGHT_EATER, hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightEater.createAttributes());
		FabricDefaultAttributeRegistry.register(LIGHT_HUNTER, hu.kriwdi.herobrine.entity.dark.DarkCreatures.LightHunter.createAttributes());
		FabricDefaultAttributeRegistry.register(ECHO, hu.kriwdi.herobrine.entity.dark.DarkCreatures.Echo.createAttributes());
		FabricDefaultAttributeRegistry.register(NIGHT_STRIDER, hu.kriwdi.herobrine.entity.dark.DarkCreatures.NightStrider.createAttributes());
		FabricDefaultAttributeRegistry.register(PALE_TRADER, net.minecraft.world.entity.Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.5));
		FabricDefaultAttributeRegistry.register(NULL_BOSS, NullBossEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(BONE_COLLECTOR, hu.kriwdi.herobrine.entity.mob.BoneCollectorEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DELETED, hu.kriwdi.herobrine.entity.mob.end.DeletedEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GLITCH, hu.kriwdi.herobrine.entity.mob.end.GlitchEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(VOID_WALKER, hu.kriwdi.herobrine.entity.mob.end.VoidWalkerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(FRAGMENT, hu.kriwdi.herobrine.entity.mob.end.FragmentEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(NULL_SENTINEL, hu.kriwdi.herobrine.entity.mob.end.SentinelEntity.createAttributes());
	}

	private ModEntities() {
	}
}

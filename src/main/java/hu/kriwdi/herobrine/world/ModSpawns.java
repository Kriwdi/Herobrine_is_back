package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.Phase;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Természetes megjelenés. Herobrine szolgái csak akkor jönnek, ha a közeli játékos
 * kísértése elért egy fázist (a Netherben a gyengébbek mindig).
 */
public final class ModSpawns {

	public static void init() {
		SpawnPlacements.register(ModEntities.SHADE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
						&& (inNether(level) || phaseNear(level, pos, reason).atLeast(Phase.WATCHING)));
		SpawnPlacements.register(ModEntities.CRAWLER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
						&& pos.getY() < 50 && !level.canSeeSky(pos) && phaseNear(level, pos, reason).atLeast(Phase.WATCHING));
		SpawnPlacements.register(ModEntities.HAUNTED_MINER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
						&& pos.getY() < 40 && !level.canSeeSky(pos) && phaseNear(level, pos, reason).atLeast(Phase.MISCHIEF));
		SpawnPlacements.register(ModEntities.CULTIST, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
						&& (inNether(level) || phaseNear(level, pos, reason).atLeast(Phase.MISCHIEF)));
		SpawnPlacements.register(ModEntities.STALKER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
						&& level.canSeeSky(pos) && phaseNear(level, pos, reason).atLeast(Phase.WATCHING));
		SpawnPlacements.register(ModEntities.KNIGHT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
						&& phaseNear(level, pos, reason).atLeast(inNether(level) ? Phase.WATCHING : Phase.HOSTILE));
		SpawnPlacements.register(ModEntities.EXECUTIONER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random)
						&& inNether(level) && phaseNear(level, pos, reason).atLeast(Phase.HUNT));
		// Csak a Netherben: a hamvadt lélek és a hamu-mászó mindig, a lovas és a kolosszus a dühtől függően.
		SpawnPlacements.register(ModEntities.CINDER_WRAITH, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && inNether(level));
		SpawnPlacements.register(ModEntities.ASH_CRAWLER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && inNether(level));
		SpawnPlacements.register(ModEntities.BONE_RIDER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random)
						&& inNether(level) && phaseNear(level, pos, reason).atLeast(Phase.MISCHIEF));
		SpawnPlacements.register(ModEntities.BASALT_GOLEM, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random)
						&& inNether(level) && phaseNear(level, pos, reason).atLeast(Phase.HOSTILE));
		SpawnPlacements.register(ModEntities.LOST_SOUL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				Mob::checkMobSpawnRules);

		// Csak a külső End-szigeteken, és csak miután Null felébredt
		SpawnPlacements.register(ModEntities.GLITCH, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && nullAwake(level));
		SpawnPlacements.register(ModEntities.DELETED, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && nullAwake(level));
		SpawnPlacements.register(ModEntities.VOID_WALKER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && nullAwake(level));
		SpawnPlacements.register(ModEntities.FRAGMENT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && nullAwake(level));
		SpawnPlacements.register(ModEntities.NULL_SENTINEL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && nullAwake(level));
		SpawnPlacements.register(ModEntities.SHADOW_CROW, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.tag(biomeTag("spawns_shadow_crow")),
				MobCategory.CREATURE, ModEntities.SHADOW_CROW, 8, 2, 4);
		SpawnPlacements.register(ModEntities.SOUL_OWL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.tag(biomeTag("spawns_soul_owl")),
				MobCategory.CREATURE, ModEntities.SOUL_OWL, 3, 1, 1);
		SpawnPlacements.register(ModEntities.LIGHT_MOTH, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.LANTERN_FISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, (type, level, reason, pos, random) -> level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER));
		SpawnPlacements.register(ModEntities.SHADOW_WOLF, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.WATCHING_EYE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.ASH_WANDERER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.GLASS_SPIDER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.HEART_LEECH, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.GHOST_CITIZEN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.BONE_SCORPION, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.ABYSS_EEL, SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, (type, level, reason, pos, random) -> level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER));
		SpawnPlacements.register(ModEntities.MUTE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.BARKGUARD, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.SPIKED_FLOATER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.LIGHT_EATER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.LIGHT_HUNTER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.ECHO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		SpawnPlacements.register(ModEntities.NIGHT_STRIDER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		var outerEnd = BiomeSelectors.tag(biomeTag("outer_end"));
		BiomeModifications.addSpawn(outerEnd, MobCategory.MONSTER, ModEntities.GLITCH, 20, 1, 3);
		BiomeModifications.addSpawn(outerEnd, MobCategory.MONSTER, ModEntities.VOID_WALKER, 10, 1, 1);
		BiomeModifications.addSpawn(outerEnd, MobCategory.MONSTER, ModEntities.FRAGMENT, 12, 1, 2);
		BiomeModifications.addSpawn(outerEnd, MobCategory.MONSTER, ModEntities.NULL_SENTINEL, 3, 1, 1);
		BiomeModifications.addSpawn(outerEnd, MobCategory.MONSTER, ModEntities.DELETED, 6, 1, 1);
		var overworld = BiomeSelectors.foundInOverworld();
		var nether = BiomeSelectors.foundInTheNether();
		BiomeModifications.addSpawn(overworld, MobCategory.MONSTER, ModEntities.SHADE, 25, 1, 3);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.SHADE, 20, 1, 3);
		BiomeModifications.addSpawn(overworld, MobCategory.MONSTER, ModEntities.CRAWLER, 18, 1, 2);
		BiomeModifications.addSpawn(overworld, MobCategory.MONSTER, ModEntities.HAUNTED_MINER, 15, 1, 2);
		BiomeModifications.addSpawn(overworld, MobCategory.MONSTER, ModEntities.CULTIST, 6, 1, 2);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.CULTIST, 12, 1, 3);
		BiomeModifications.addSpawn(overworld, MobCategory.MONSTER, ModEntities.STALKER, 6, 1, 1);
		BiomeModifications.addSpawn(overworld, MobCategory.MONSTER, ModEntities.KNIGHT, 3, 1, 1);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.KNIGHT, 6, 1, 2);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.EXECUTIONER, 1, 1, 1);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.CINDER_WRAITH, 8, 1, 2);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.ASH_CRAWLER, 10, 1, 3);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.BONE_RIDER, 4, 1, 1);
		BiomeModifications.addSpawn(nether, MobCategory.MONSTER, ModEntities.BASALT_GOLEM, 2, 1, 1);
		BiomeModifications.addSpawn(BiomeSelectors.tag(biomeTag("spawns_lost_soul")), MobCategory.AMBIENT,
				ModEntities.LOST_SOUL, 20, 1, 3);
	}

	/**
	 * Adatvezérelt biom-tag: a vanilla biomok mellett opcionálisan (required: false) a közös "c:" tageket is tartalmazza,
	 * így más biom-modok (pl. új erdők, End-szigetek) kemény függőség nélkül is kapnak spawnokat.
	 */
	public static net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> biomeTag(String name) {
		return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, hu.kriwdi.herobrine.HerobrineMod.id(name));
	}

	private static boolean nullAwake(ServerLevelAccessor level) {
		return level.getLevel().dimension() == Level.END && HauntData.get(level.getLevel().getServer()).nullAwakened
				&& !HauntData.get(level.getLevel().getServer()).nullBanished;
	}

	private static boolean inNether(ServerLevelAccessor level) {
		return level.getLevel().dimension() == Level.NETHER;
	}

	/** A legközelebbi játékos fázisa. Nem természetes megjelenésnél (tojás, spawner, parancs) mindig engedi. */
	private static Phase phaseNear(ServerLevelAccessor level, BlockPos pos, EntitySpawnReason reason) {
		if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION) {
			return Phase.HUNT;
		}
		ServerLevel server = level.getLevel();
		Player player = server.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 128.0, false);
		if (player == null) {
			return Phase.NONE;
		}
		return HauntData.get(server.getServer()).player(player.getUUID()).phase();
	}

	@SuppressWarnings("unused")
	private static boolean isType(EntityType<?> a, EntityType<?> b) {
		return a == b;
	}

	private ModSpawns() {
	}
}

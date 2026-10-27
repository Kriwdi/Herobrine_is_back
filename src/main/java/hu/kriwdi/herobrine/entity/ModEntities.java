package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.HerobrineMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
					.sized(0.9F, 2.7F)
					.eyeHeight(2.43F)
					.fireImmune()
					.clientTrackingRange(16));

	public static final EntityType<HolyWaterEntity> HOLY_WATER = register("holy_water",
			EntityType.Builder.<HolyWaterEntity>of(HolyWaterEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10));

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceLocation id = HerobrineMod.id(name);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(id.toString()));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(HEROBRINE, HerobrineEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CULTIST, CultistEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(HEROBRINE_BOSS, HerobrineBossEntity.createAttributes());
	}

	private ModEntities() {
	}
}

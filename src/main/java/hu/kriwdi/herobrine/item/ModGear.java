package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/** Az új eszközök és a páncél anyagai (1.21.1). */
public final class ModGear {
	public static final Tier SHADOWITE = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1800, 8.5F, 3.5F, 14, () -> Ingredient.of(ModItems.SHADOWITE_SHARD));
	public static final Tier BLESSED = tier(BlockTags.INCORRECT_FOR_IRON_TOOL, 900, 7.0F, 2.5F, 22, () -> Ingredient.of(ModItems.SOUL_CRYSTAL));
	public static final Tier NULL = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1600, 9.0F, 3.0F, 18, () -> Ingredient.of(ModItems.NULL_SHARD));
	/** Nullit: gyorsasága egy Efficiency II-es netherite eszközé (9 + 5), nem bűvölhető. */
	public static final Tier NULLITE = tier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 10000, 14.0F, 5.0F, 0, () -> Ingredient.of(ModItems.NULLITE_INGOT));
	public static final Holder<ArmorMaterial> SHADOWITE_ARMOR = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, HerobrineMod.id("shadowite"),
			new ArmorMaterial(defense(), 14, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(ModItems.SHADOWITE_SHARD),
					List.of(new ArmorMaterial.Layer(HerobrineMod.id("shadowite"))), 2.5F, 0.05F));

	private static EnumMap<ArmorItem.Type, Integer> defense() {
		EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
		map.put(ArmorItem.Type.BOOTS, 3);
		map.put(ArmorItem.Type.LEGGINGS, 6);
		map.put(ArmorItem.Type.CHESTPLATE, 8);
		map.put(ArmorItem.Type.HELMET, 3);
		map.put(ArmorItem.Type.BODY, 11);
		return map;
	}

	private static Tier tier(TagKey<Block> incorrect, int uses, float speed, float damage, int enchant, Supplier<Ingredient> repair) {
		return new Tier() {
			@Override
			public int getUses() {
				return uses;
			}

			@Override
			public float getSpeed() {
				return speed;
			}

			@Override
			public float getAttackDamageBonus() {
				return damage;
			}

			@Override
			public TagKey<Block> getIncorrectBlocksForDrops() {
				return incorrect;
			}

			@Override
			public int getEnchantmentValue() {
				return enchant;
			}

			@Override
			public Ingredient getRepairIngredient() {
				return repair.get();
			}
		};
	}

	private ModGear() {
	}
}

package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

/** Éjkő: a nullit feletti szint. Erősebb a netheritnél; a páncél a Sötétségben különleges képességeket ad. */
public final class DarkGear {
	public static final ToolMaterial NIGHTSTONE = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3200, 11.0F, 5.0F, 18, tag("ingots/nightstone"));
	public static final ArmorMaterial NIGHTSTONE_ARMOR = new ArmorMaterial(45, defense(), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.15F,
			tag("ingots/nightstone"), ResourceKey.create(EquipmentAssets.ROOT_ID, HerobrineMod.id("nightstone")));
	public static final FoodProperties TONIC = new FoodProperties.Builder().nutrition(4).saturationModifier(1.0F).alwaysEdible().build();

	public static final Item ASHCOAL = DarkBlocks.item("ashcoal", Item::new, new Item.Properties()
			.cookingFuel(ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, HerobrineMod.id("cooking/time_ashcoal"))));
	public static final Item HEARTSTONE_TONIC = DarkBlocks.item("heartstone_tonic", HeartstoneTonicItem::new, new Item.Properties().food(TONIC).stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item NIGHTSTONE_SWORD = DarkBlocks.item("nightstone_sword", Item::new, new Item.Properties().sword(NIGHTSTONE, 3.0F, -2.4F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_PICKAXE = DarkBlocks.item("nightstone_pickaxe", Item::new, new Item.Properties().pickaxe(NIGHTSTONE, 1.0F, -2.8F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_AXE = DarkBlocks.item("nightstone_axe", Item::new, new Item.Properties().axe(NIGHTSTONE, 5.0F, -3.0F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_SHOVEL = DarkBlocks.item("nightstone_shovel", Item::new, new Item.Properties().shovel(NIGHTSTONE, 1.5F, -3.0F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_HOE = DarkBlocks.item("nightstone_hoe", Item::new, new Item.Properties().hoe(NIGHTSTONE, -5.0F, 0.0F).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_HELMET = DarkBlocks.item("nightstone_helmet", Item::new, new Item.Properties().humanoidArmor(NIGHTSTONE_ARMOR, ArmorType.HELMET).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_CHESTPLATE = DarkBlocks.item("nightstone_chestplate", Item::new, new Item.Properties().humanoidArmor(NIGHTSTONE_ARMOR, ArmorType.CHESTPLATE).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_LEGGINGS = DarkBlocks.item("nightstone_leggings", Item::new, new Item.Properties().humanoidArmor(NIGHTSTONE_ARMOR, ArmorType.LEGGINGS).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_BOOTS = DarkBlocks.item("nightstone_boots", Item::new, new Item.Properties().humanoidArmor(NIGHTSTONE_ARMOR, ArmorType.BOOTS).fireResistant().rarity(Rarity.EPIC));

	private static Map<ArmorType, Integer> defense() {
		Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
		map.put(ArmorType.BOOTS, 4);
		map.put(ArmorType.LEGGINGS, 7);
		map.put(ArmorType.CHESTPLATE, 9);
		map.put(ArmorType.HELMET, 4);
		map.put(ArmorType.BODY, 13);
		return map;
	}

	private static TagKey<Item> tag(String path) {
		return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
	}

	public static void init() {
	}

	private DarkGear() {
	}
}

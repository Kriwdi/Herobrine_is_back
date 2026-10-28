package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.List;

/** Éjkő: a nullit feletti szint. Erősebb a netheritnél; a páncél a Sötétségben különleges képességeket ad. */
public final class DarkGear {
	public static final Tier NIGHTSTONE = new Tier() {
		@Override
		public int getUses() {
			return 12000;
		}

		@Override
		public float getSpeed() {
			return 15.0F;
		}

		@Override
		public float getAttackDamageBonus() {
			return 6.0F;
		}

		@Override
		public TagKey<Block> getIncorrectBlocksForDrops() {
			return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
		}

		@Override
		public int getEnchantmentValue() {
			return 18;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.of(DarkBlocks.NIGHTSTONE_INGOT);
		}
	};
	public static final Holder<ArmorMaterial> NIGHTSTONE_ARMOR = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, HerobrineMod.id("nightstone"),
			new ArmorMaterial(defense(), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(DarkBlocks.NIGHTSTONE_INGOT),
					List.of(new ArmorMaterial.Layer(HerobrineMod.id("nightstone"))), 4.0F, 0.15F));
	public static final FoodProperties TONIC = new FoodProperties.Builder().nutrition(4).saturationModifier(1.0F).alwaysEdible().build();

	public static final Item ASHCOAL = DarkBlocks.item("ashcoal", Item::new, new Item.Properties());
	public static final Item HEARTSTONE_TONIC = DarkBlocks.item("heartstone_tonic", HeartstoneTonicItem::new, new Item.Properties().food(TONIC).stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item NIGHTSTONE_SWORD = DarkBlocks.item("nightstone_sword", p -> new SwordItem(NIGHTSTONE, p), new Item.Properties().attributes(SwordItem.createAttributes(NIGHTSTONE, 3, -2.4F)).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_PICKAXE = DarkBlocks.item("nightstone_pickaxe", p -> new PickaxeItem(NIGHTSTONE, p), new Item.Properties().attributes(DiggerItem.createAttributes(NIGHTSTONE, 1.0F, -2.8F)).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_AXE = DarkBlocks.item("nightstone_axe", p -> new AxeItem(NIGHTSTONE, p), new Item.Properties().attributes(DiggerItem.createAttributes(NIGHTSTONE, 5.0F, -3.0F)).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_SHOVEL = DarkBlocks.item("nightstone_shovel", p -> new ShovelItem(NIGHTSTONE, p), new Item.Properties().attributes(DiggerItem.createAttributes(NIGHTSTONE, 1.5F, -3.0F)).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_HOE = DarkBlocks.item("nightstone_hoe", p -> new HoeItem(NIGHTSTONE, p), new Item.Properties().attributes(DiggerItem.createAttributes(NIGHTSTONE, -5.0F, 0.0F)).fireResistant().rarity(Rarity.EPIC));
	public static final Item NIGHTSTONE_HELMET = armor("nightstone_helmet", ArmorItem.Type.HELMET);
	public static final Item NIGHTSTONE_CHESTPLATE = armor("nightstone_chestplate", ArmorItem.Type.CHESTPLATE);
	public static final Item NIGHTSTONE_LEGGINGS = armor("nightstone_leggings", ArmorItem.Type.LEGGINGS);
	public static final Item NIGHTSTONE_BOOTS = armor("nightstone_boots", ArmorItem.Type.BOOTS);

	private static Item armor(String name, ArmorItem.Type type) {
		return DarkBlocks.item(name, p -> new ArmorItem(NIGHTSTONE_ARMOR, type, p), new Item.Properties().durability(type.getDurability(45)).fireResistant().rarity(Rarity.EPIC));
	}

	private static EnumMap<ArmorItem.Type, Integer> defense() {
		EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
		map.put(ArmorItem.Type.BOOTS, 4);
		map.put(ArmorItem.Type.LEGGINGS, 7);
		map.put(ArmorItem.Type.CHESTPLATE, 9);
		map.put(ArmorItem.Type.HELMET, 4);
		map.put(ArmorItem.Type.BODY, 13);
		return map;
	}

	// ---- Ételek (4. kör) ----
	public static final Item GLOWCAP_SOUP = DarkBlocks.item("glowcap_soup", p -> new HerobrineFoodItem(p, "glowcap_soup"), new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()).stacksTo(16));
	public static final Item LANTERN_FISH_FILLET = DarkBlocks.item("lantern_fish_fillet", p -> new HerobrineFoodItem(p, "lantern_fish_fillet"), new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build()).stacksTo(64));
	public static final Item COOKED_LANTERN_FISH = DarkBlocks.item("cooked_lantern_fish", p -> new HerobrineFoodItem(p, "cooked_lantern_fish"), new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build()).stacksTo(64));
	public static final Item HEARTSTONE_PIE = DarkBlocks.item("heartstone_pie", p -> new HerobrineFoodItem(p, "heartstone_pie"), new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()).stacksTo(64).rarity(Rarity.UNCOMMON));
	public static final Item CRYSTAL_TONIC = DarkBlocks.item("crystal_tonic", p -> new HerobrineFoodItem(p, "crystal_tonic"), new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).alwaysEdible().build()).stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item WHITE_FRUIT = DarkBlocks.item("white_fruit", p -> new HerobrineFoodItem(p, "white_fruit"), new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()).stacksTo(64));
	public static final Item BLESSED_BREAD = DarkBlocks.item("blessed_bread", p -> new HerobrineFoodItem(p, "blessed_bread"), new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()).stacksTo(64).rarity(Rarity.UNCOMMON));
	public static final Item SACRIFICIAL_FEAST = DarkBlocks.item("sacrificial_feast", p -> new HerobrineFoodItem(p, "sacrificial_feast"), new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(1.0F).build()).stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item ASHEN_ROAST = DarkBlocks.item("ashen_roast", p -> new HerobrineFoodItem(p, "ashen_roast"), new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8F).build()).stacksTo(64));
	public static final Item VOID_FRUIT = DarkBlocks.item("void_fruit", p -> new HerobrineFoodItem(p, "void_fruit"), new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).alwaysEdible().build()).stacksTo(64).rarity(Rarity.UNCOMMON));
	public static final Item LIGHT_CRYSTAL_ARROW = DarkBlocks.item("light_crystal_arrow", LightArrowItem::new, new Item.Properties());

	public static void init() {
		net.fabricmc.fabric.api.registry.FuelRegistry.INSTANCE.add(ASHCOAL, 2400);
		net.fabricmc.fabric.api.registry.FuelRegistry.INSTANCE.add(DarkBlocks.ASHCOAL_BLOCK, 24000);
	}

	private DarkGear() {
	}
}

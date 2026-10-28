package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

/** Az új eszközök és a páncél anyagai (26.x). */
public final class ModGear {
	public static final ToolMaterial SHADOWITE = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1800, 8.5F, 3.5F, 14, tag("gems/shadowite"));
	public static final ToolMaterial BLESSED = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 900, 7.0F, 2.5F, 22, tag("gems/soul_crystal"));
	public static final ToolMaterial NULL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1600, 9.0F, 3.0F, 18, tag("gems/null_shard"));
	/** Nullit: gyorsasága egy Efficiency II-es netherite eszközé (9 + 5), nem bűvölhető. */
	public static final ToolMaterial NULLITE = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 10000, 14.0F, 5.0F, 1, tag("ingots/nullite"));
	public static final ArmorMaterial SHADOWITE_ARMOR = new ArmorMaterial(35, defense(), 14, SoundEvents.ARMOR_EQUIP_NETHERITE, 2.5F, 0.05F,
			tag("gems/shadowite"), ResourceKey.create(EquipmentAssets.ROOT_ID, HerobrineMod.id("shadowite")));

	private static Map<ArmorType, Integer> defense() {
		Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
		map.put(ArmorType.BOOTS, 3);
		map.put(ArmorType.LEGGINGS, 6);
		map.put(ArmorType.CHESTPLATE, 8);
		map.put(ArmorType.HELMET, 3);
		map.put(ArmorType.BODY, 11);
		return map;
	}

	private static TagKey<Item> tag(String path) {
		return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
	}

	private ModGear() {
	}
}

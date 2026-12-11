package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.world.Shapes.L;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootTable;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Favázas házikó (a falvakhoz): kő lábazat, sötét gerendaváz kitöltéssel, kiugró ereszű nyeregtető,
 * kémény, spalettás ablakok párkánnyal, fedett bejárat lépcsővel és lámpással, berendezett belső
 * (ágy, asztal székkel, hordó, kemence, polc, szőnyeg). A "torz" változat ferde, sápadt nyírfából épül,
 * vörös üvegű ablakokkal, és a teteje elcsúszott.
 */
public final class Cottages {
	public enum Style { VILLAGE, TWISTED }

	/** A ház közepe base, az ajtó a front irányba néz. Belső: x -2..2, z -2..2. Igaz, ha lerakta a ládát. */
	public static boolean build(WorldGenLevel level, BlockPos base, Direction front, RandomSource random, Style style,
			ResourceKey<LootTable> loot, float chestChance) {
		Shapes.Frame f = new Shapes.Frame(level, base, front, random);
		boolean twisted = style == Style.TWISTED;
		Block post = twisted ? Blocks.PALE_OAK_LOG : Blocks.DARK_OAK_LOG;
		BlockState infill = twisted ? s(Blocks.PALE_OAK_PLANKS) : s(Blocks.OAK_PLANKS);
		Block roof = twisted ? Blocks.DEEPSLATE_TILE_STAIRS : Blocks.SPRUCE_STAIRS;
		Block roofSlab = twisted ? Blocks.DEEPSLATE_TILE_SLAB : Blocks.SPRUCE_SLAB;
		BlockState pane = twisted ? Build.id("red_stained_glass_pane") : s(Blocks.GLASS_PANE);
		int lean = twisted ? (random.nextBoolean() ? 1 : -1) : 0;
		boolean wide = !twisted && random.nextBoolean();
		int hx = wide ? 4 : 3, hz = 3;

		// Lábazat és padló
		for (int x = -hx - 1; x <= hx + 1; x++)
			for (int z = -hz - 1; z <= hz + 2; z++) {
				Build.foundation(level, f.at(x, -1, z), s(Blocks.COBBLESTONE));
				f.clear(x, 0, z, x, 11, z);
			}
		f.fill(-hx, -1, -hz, hx, -1, hz, () -> Build.cobble(random));
		f.fill(-hx + 1, -1, -hz + 1, hx - 1, -1, hz - 1, () -> s(Blocks.SPRUCE_PLANKS));
		f.walls(-hx, 0, -hz, hx, 0, hz, () -> Build.cobble(random));

		// Favázas falak (y 1..3), a torz háznál a felső sor elcsúszik
		for (int y = 1; y <= 3; y++) {
			int sh = y >= 2 && twisted ? lean : 0;
			for (int x = -hx; x <= hx; x++)
				for (int z = -hz; z <= hz; z++) {
					boolean edgeX = Math.abs(x) == hx, edgeZ = Math.abs(z) == hz;
					if (!edgeX && !edgeZ) continue;
					boolean postHere = (edgeX && edgeZ) || (edgeZ && Math.abs(x) == 1 && z == hz) || (edgeZ && x == 0 && z == -hz);
					BlockState st;
					if (postHere) st = f.log(post, 'y');
					else if (y == 3) st = f.log(post, edgeZ ? 'x' : 'z');
					else st = infill;
					f.set(x + sh, y, z, st);
				}
		}
		// Ablakok: oldalfalakon és hátul, spalettával és párkánnyal
		Block shutter = twisted ? Blocks.PALE_OAK_TRAPDOOR : Blocks.SPRUCE_TRAPDOOR;
		f.window(hx, 2, 0, L.RIGHT, false, pane, Blocks.COBBLESTONE_STAIRS, shutter);
		f.window(-hx, 2, 0, L.LEFT, false, pane, Blocks.COBBLESTONE_STAIRS, shutter);
		f.window(2, 2, -hz, L.BACK, false, pane, Blocks.COBBLESTONE_STAIRS, null);
		f.window(-2, 2, -hz, L.BACK, false, pane, Blocks.COBBLESTONE_STAIRS, null);
		f.window(-2, 2, hz, L.FRONT, false, pane, Blocks.COBBLESTONE_STAIRS, shutter);
		if (wide) f.window(2, 2, hz, L.FRONT, false, pane, Blocks.COBBLESTONE_STAIRS, shutter);

		// Tető: nyeregtető az x tengely mentén lejt (a gerinc előre-hátra fut), oromfalak fával
		int ridge = f.gableRoof(-hx + lean, hx + lean, -hz, hz, 4, true, roof, roofSlab, infill, 1);
		if (twisted) {
			// néhány hiányzó cserép
			for (int i = 0; i < 7; i++) {
				int x = random.nextInt(2 * hx + 1) - hx + lean, z = random.nextInt(2 * hz + 1) - hz;
				for (int y = 4; y <= ridge; y++) if (!f.air(x, y, z) && f.air(x, y + 1, z)) { f.set(x, y, z, s(Blocks.AIR)); break; }
			}
		}
		// Oromfal: gerenda és kerek ablak az ajtó fölött
		for (int x = -hx + 1; x <= hx - 1; x++) f.set(x + lean, 4, hz, f.log(post, 'x'));
		f.set(lean, 5, hz, twisted ? s(Blocks.REDSTONE_LAMP).setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, false) : pane);
		f.set(lean, 5, -hz, pane);
		if (twisted) {
			// Sápadt moha csüng az ereszről, a lábazaton fehér moha
			for (int x = -hx - 1; x <= hx + 1; x++) {
				if (random.nextInt(3) == 0 && f.air(x + lean, 3, hz + 1)) f.set(x + lean, 3, hz + 1, s(Blocks.PALE_HANGING_MOSS));
				if (random.nextInt(3) == 0 && f.air(x + lean, 3, -hz - 1)) f.set(x + lean, 3, -hz - 1, s(Blocks.PALE_HANGING_MOSS));
			}
			for (int i = 0; i < 6; i++) {
				int x = random.nextInt(2 * hx + 3) - hx - 1, z = random.nextInt(2 * hz + 3) - hz - 1;
				if (f.air(x, 0, z) && !f.air(x, -1, z)) f.set(x, 0, z, s(Blocks.PALE_MOSS_CARPET));
			}
		}
		// Kémény a hátsó sarokban
		int cx = -hx + 1, cz = -hz;
		for (int y = 0; y <= ridge + 1; y++) f.set(cx, y, cz - 1, y <= 1 ? s(Blocks.STONE_BRICKS) : Build.cobble(random));
		f.set(cx, ridge + 2, cz - 1, Build.campfire(false, !twisted && random.nextBoolean()));
		f.set(cx, 0, cz, s(Blocks.FURNACE).setValue(net.minecraft.world.level.block.FurnaceBlock.FACING, f.dir(L.FRONT)));
		f.set(cx, 1, cz, s(Blocks.AIR));

		// Bejárat: ajtó, lépcső, előtető gerendákon, lámpás
		f.set(0, 1, hz, s(Blocks.AIR));
		f.set(0, 2, hz, s(Blocks.AIR));
		BlockState door = Build.facing(Blocks.DARK_OAK_DOOR, front.getOpposite()).setValue(DoorBlock.OPEN, twisted);
		f.set(0, 1, hz, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		f.set(0, 2, hz, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		f.set(0, 0, hz, s(Blocks.SPRUCE_PLANKS));
		f.set(0, 0, hz + 1, f.stair(Blocks.COBBLESTONE_STAIRS, L.BACK, false));
		for (int x = -1; x <= 1; x++) f.set(x, 3, hz + 1, f.stair(roof, L.BACK, true));
		f.set(-1, 3, hz + 1, f.stair(roof, L.BACK, true));
		Build.hangingLantern(level, f.at(1, 2, hz + 1), 0, twisted);

		// Berendezés
		f.fill(-hx + 1, 1, -hz + 1, hx - 1, 3, hz - 1, s(Blocks.AIR));
		Build.bed(level, f.at(hx - 1, 1, -hz + 2), f.dir(L.BACK), twisted ? "white" : random.nextBoolean() ? "red" : "brown");
		f.set(-hx + 1, 1, 1, s(Blocks.OAK_FENCE));
		f.set(-hx + 1, 2, 1, Build.candles(twisted ? "red" : "", 1 + random.nextInt(2), !twisted));
		f.set(-hx + 1, 1, 2, f.stair(Blocks.SPRUCE_STAIRS, L.FRONT, false));
		f.set(-hx + 1, 1, -1, s(Blocks.BARREL));
		f.set(hx - 1, 1, hz - 1, s(Blocks.CRAFTING_TABLE));
		f.set(-hx + 1, 3, -1, f.stair(Blocks.SPRUCE_STAIRS, L.RIGHT, true));
		f.set(-hx + 1, 3, 0, f.stair(Blocks.SPRUCE_STAIRS, L.RIGHT, true));
		f.set(0, 1, 0, Build.id(twisted ? "red_carpet" : "brown_carpet"));
		f.set(0, 1, -1, Build.id(twisted ? "red_carpet" : "brown_carpet"));
		f.set(-1, 1, 0, Build.id(twisted ? "red_carpet" : "brown_carpet"));
		Build.hangingLantern(level, f.at(0, 3, 0), 0, twisted);
		if (twisted) Build.webs(level, f.at(-hx + 1, 3, -hz + 1), f.at(hx - 1, 3, hz - 1), random, 0.15F);
		boolean chest = loot != null && random.nextFloat() < chestChance;
		if (chest) HeroFeature.placeChest(level, f.at(hx - 1, 1, 0), f.dir(L.LEFT), loot, random, 0.4F);
		// Virágláda és kerítés a ház előtt
		if (!twisted) {
			f.set(-2, 0, hz + 1, s(Blocks.COMPOSTER));
			f.set(2, 0, hz + 1, s(Blocks.POTTED_DEAD_BUSH));
		} else {
			f.set(-2, 0, hz + 1, s(Blocks.POTTED_WITHER_ROSE));
		}
		return chest;
	}

	private Cottages() {
	}
}
